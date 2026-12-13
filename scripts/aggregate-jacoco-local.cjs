const fs = require("fs");
const path = require("path");

const root = path.resolve(__dirname, "..");
const modules = [
  "eureka-server",
  "api-gateway",
  "identity-service",
  "configuration-service",
  "ingestion-service",
  "calculation-service",
  "reconciliation-service",
  "reporting-service",
  "notification-service",
];

const metricNames = ["LINE", "BRANCH", "INSTRUCTION"];
const scopes = {
  main: createCounters(),
  test: createCounters(),
  overall: createCounters(),
};

function createCounters() {
  return Object.fromEntries(metricNames.map(name => [name, [0, 0]]));
}

function addCounters(target, source) {
  for (const name of metricNames) {
    target[name][0] += source[name][0];
    target[name][1] += source[name][1];
  }
}

function loadSourceCounters(moduleName, sourceType, reportPath) {
  if (!fs.existsSync(reportPath)) {
    return null;
  }
  const xml = fs.readFileSync(reportPath, "utf8");
  const sourceRoot = path.join(root, moduleName, "src", sourceType, "java");
  const counters = {
    LINE: [0, 0],
    BRANCH: [0, 0],
    INSTRUCTION: [0, 0],
  };
  const packagePattern = /<package name="([^"]+)">([\s\S]*?)<\/package>/g;
  let matchedSourceFiles = 0;
  for (const packageMatch of xml.matchAll(packagePattern)) {
    const packagePath = packageMatch[1].split("/").join(path.sep);
    const sourceFilePattern = /<sourcefile name="([^"]+)">([\s\S]*?)<\/sourcefile>/g;
    for (const sourceMatch of packageMatch[2].matchAll(sourceFilePattern)) {
      const sourcePath = path.join(sourceRoot, packagePath, sourceMatch[1]);
      if (!fs.existsSync(sourcePath)) {
        continue;
      }
      matchedSourceFiles += 1;
      const counterPattern = /<counter type="([^"]+)" missed="(\d+)" covered="(\d+)"/g;
      for (const match of sourceMatch[2].matchAll(counterPattern)) {
        if (!counters[match[1]]) {
          continue;
        }
        counters[match[1]][0] += Number(match[2]);
        counters[match[1]][1] += Number(match[3]);
      }
    }
  }
  if (matchedSourceFiles === 0) {
    throw new Error(`${moduleName}: no JaCoCo source files matched src/${sourceType}/java`);
  }
  return counters;
}

function printCounters(label, counters) {
  for (const key of ["LINE", "BRANCH", "INSTRUCTION"]) {
    const [missed, covered] = counters[key];
    const total = missed + covered;
    const percent = total === 0 ? 0 : ((covered / total) * 100).toFixed(2);
    console.log(`${label} ${key.toLowerCase()}=${percent}% covered=${covered} missed=${missed}`);
  }
}

let testReportsComplete = true;
for (const moduleName of modules) {
  const target = path.join(root, moduleName, "target");
  const mainCounters = loadSourceCounters(
    moduleName,
    "main",
    path.join(target, "site", "jacoco", "jacoco.xml"),
  );
  if (!mainCounters) {
    testReportsComplete = false;
    console.log(`${moduleName}: main source report missing`);
    continue;
  }
  addCounters(scopes.main, mainCounters);
  printCounters(`${moduleName} src/main/java`, mainCounters);

  const testCounters = loadSourceCounters(
    moduleName,
    "test",
    path.join(target, "jacoco-test-classes", "jacoco.xml"),
  );
  if (!testCounters) {
    testReportsComplete = false;
    console.log(`${moduleName}: src/test/java report missing; generate it with JaCoCo CLI`);
    continue;
  }
  addCounters(scopes.test, testCounters);
  addCounters(scopes.overall, mainCounters);
  addCounters(scopes.overall, testCounters);
  printCounters(`${moduleName} src/test/java`, testCounters);
}

for (const scope of ["main", "test"]) {
  for (const key of metricNames) {
    const [missed, covered] = scopes[scope][key];
    const total = missed + covered;
    const percent = total === 0 ? 0 : ((covered / total) * 100).toFixed(2);
    console.log(`src/${scope}/java ${key} covered=${covered} missed=${missed} total=${total} percent=${percent}%`);
  }
}

if (testReportsComplete) {
  for (const key of metricNames) {
    const [missed, covered] = scopes.overall[key];
    const total = missed + covered;
    const percent = total === 0 ? 0 : ((covered / total) * 100).toFixed(2);
    console.log(`combined source ${key} covered=${covered} missed=${missed} total=${total} percent=${percent}%`);
  }
}
