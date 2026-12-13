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

const totals = {
  LINE: [0, 0],
  BRANCH: [0, 0],
  INSTRUCTION: [0, 0],
};

for (const moduleName of modules) {
  const reportPath = path.join(root, moduleName, "target", "site", "jacoco", "jacoco.xml");
  if (!fs.existsSync(reportPath)) {
    console.log(`${moduleName}: report missing`);
    continue;
  }
  const xml = fs.readFileSync(reportPath, "utf8");
  const packageEnd = xml.lastIndexOf("</package>");
  const reportCountersText = packageEnd >= 0 ? xml.slice(packageEnd + "</package>".length) : xml;
  const counterPattern = /<counter type="([^"]+)" missed="(\d+)" covered="(\d+)"/g;
  for (const match of reportCountersText.matchAll(counterPattern)) {
    if (!totals[match[1]]) {
      continue;
    }
    totals[match[1]][0] += Number(match[2]);
    totals[match[1]][1] += Number(match[3]);
  }
  const moduleCounters = {};
  for (const match of reportCountersText.matchAll(counterPattern)) {
    moduleCounters[match[1]] = [
      Number(match[2]),
      Number(match[3]),
    ];
  }
  for (const key of ["LINE", "BRANCH", "INSTRUCTION"]) {
    const values = moduleCounters[key];
    if (values) {
      const [missed, covered] = values;
      const percent = ((covered / (covered + missed)) * 100).toFixed(2);
      console.log(`${moduleName} ${key.toLowerCase()}=${percent}% covered=${covered} missed=${missed}`);
    }
  }
}

for (const key of ["LINE", "BRANCH", "INSTRUCTION"]) {
  const [missed, covered] = totals[key];
  const total = missed + covered;
  const percent = total === 0 ? 0 : ((covered / total) * 100).toFixed(2);
  console.log(`${key} covered=${covered} missed=${missed} total=${total} percent=${percent}%`);
}
