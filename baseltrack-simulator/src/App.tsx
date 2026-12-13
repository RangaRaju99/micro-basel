import React, { useMemo, useState } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import {
  Activity, AlertTriangle, Bell, BookOpen, Box, Building2, CheckCircle2,
  ChevronLeft, ChevronRight, CircleStop, Database, FileText, Gauge, GitBranch,
  Globe2, KeyRound, Layers3, LockKeyhole, Network, Pause, Play,
  RotateCcw, Search, Server, Settings2, ShieldCheck, Table2, TerminalSquare,
  TestTube2, Upload, Users, Workflow, XCircle, Zap, Braces
} from 'lucide-react'

type Mode = 'current' | 'learning'
type Employee = { id:string; role:string; banks:string[]; permissions:string[]; task:string }
type EventItem = { id:number; time:string; category:'login'|'security'|'database'|'network'|'workflow'|'error'; title:string; detail:string }

const employees: Employee[] = [
  {id:'EMP1001',role:'Super Admin',banks:['DEMO001','DEMO002'],permissions:['PROFILE_READ','USER_READ','ROLE_READ','BANK_READ','CODE_MASTER_CREATE','CONFIGURATION_CREATE','REPORT_READ','WORKFLOW_READ','AUDIT_READ'],task:'Infrastructure and identity oversight'},
  {id:'EMP1002',role:'Regulatory Admin',banks:['DEMO001','DEMO002'],permissions:['PROFILE_READ','CONFIGURATION_READ','REPORT_TEMPLATE_READ','REPORT_TEMPLATE_CREATE','REPORT_TEMPLATE_UPDATE','WORKFLOW_READ'],task:'Reporting configuration'},
  {id:'EMP1003',role:'Data Operations Analyst',banks:['DEMO001'],permissions:['SOURCE_SYSTEM_CREATE','SOURCE_SYSTEM_READ','DATA_FEED_CREATE','DATA_FEED_READ','DATA_SUBMISSION_CREATE','DATA_SUBMISSION_READ','INGESTION_READ','INGESTION_SCHEDULE_READ'],task:'Source, feed and upload operations'},
  {id:'EMP1004',role:'Data Quality Analyst',banks:['DEMO001'],permissions:['DQ_UPDATE','DQ_READ','RECONCILIATION_EXECUTE','RECONCILIATION_READ','VARIANCE_ANALYSIS_READ','EXCEPTION_READ','INVESTIGATION_UPDATE'],task:'Data quality and reconciliation'},
  {id:'EMP1005',role:'Regulatory Reporting Analyst',banks:['DEMO001'],permissions:['REPORT_REQUEST_CREATE','REPORT_REQUEST_READ','REPORT_TEMPLATE_READ','REPORT_GENERATE','REPORT_SUBMIT','REPORT_READ','WORKFLOW_READ','DOCUMENT_READ'],task:'Generate and submit reports'},
  {id:'EMP1006',role:'Risk Analyst',banks:['DEMO001'],permissions:['CALCULATION_EXECUTE','CALCULATION_READ','DQ_READ','RECONCILIATION_READ','REPORT_RISK_REVIEW','REPORT_READ','WORKFLOW_READ'],task:'Risk calculations and review'},
  {id:'EMP1007',role:'Finance Approver',banks:['DEMO001'],permissions:['CALCULATION_READ','CALCULATION_APPROVE','REPORT_FINANCE_REVIEW','REPORT_READ','WORKFLOW_READ'],task:'Finance review'},
  {id:'EMP1008',role:'Compliance Officer',banks:['DEMO001'],permissions:['REPORT_COMPLIANCE_APPROVE','REPORT_READ','DOCUMENT_READ','EXCEPTION_READ','WORKFLOW_READ'],task:'Compliance clearance'},
  {id:'EMP1009',role:'Senior Manager',banks:['DEMO001'],permissions:['REPORT_MANAGEMENT_APPROVE','REPORT_READ','WORKFLOW_ASSIGN','WORKFLOW_APPROVE','QUERY_READ','QUERY_UPDATE','WORKFLOW_READ'],task:'Management approval and query coordination'},
  {id:'EMP1010',role:'Auditor',banks:['DEMO001','DEMO002'],permissions:['AUDIT_READ','REPORT_READ','DOCUMENT_READ','CALCULATION_READ','RECONCILIATION_READ','DQ_READ','WORKFLOW_READ','QUERY_READ','INVESTIGATION_READ'],task:'Independent evidence review'},
  {id:'EMP1011',role:'Regulatory Reviewer',banks:['DEMO001'],permissions:['REPORT_REGULATORY_REVIEW','REPORT_READ','QUERY_READ','QUERY_UPDATE','WORKFLOW_READ','DOCUMENT_READ'],task:'Independent post-submission review'},
]

const services = [
  {id:'eureka',name:'Eureka Server',port:8761,icon:Network,color:'#8b5cf6'},
  {id:'gateway',name:'API Gateway',port:8080,icon:ShieldCheck,color:'#06b6d4'},
  {id:'identity',name:'Identity',port:8081,icon:Users,color:'#22c55e'},
  {id:'configuration',name:'Configuration',port:8082,icon:Settings2,color:'#f59e0b'},
  {id:'ingestion',name:'Ingestion',port:8083,icon:Upload,color:'#3b82f6'},
  {id:'calculation',name:'Calculation',port:8084,icon:Gauge,color:'#ef4444'},
  {id:'reconciliation',name:'Reconciliation',port:8085,icon:GitBranch,color:'#ec4899'},
  {id:'reporting',name:'Reporting',port:8086,icon:FileText,color:'#14b8a6'},
  {id:'notification',name:'Notification',port:8087,icon:Bell,color:'#f97316'},
]

const labs = [
  {id:'overview',name:'Project Overview',icon:Building2,group:'Foundation'},
  {id:'architecture',name:'3D Architecture Explorer',icon:Layers3,group:'Foundation'},
  {id:'stack',name:'Technology Stack',icon:Box,group:'Foundation'},
  {id:'startup',name:'Application Startup',icon:TerminalSquare,group:'Foundation'},
  {id:'build',name:'Maven Build Simulator',icon:Braces,group:'Foundation'},
  {id:'eureka',name:'Eureka Discovery',icon:Network,group:'Infrastructure'},
  {id:'gateway',name:'API Gateway',icon:Globe2,group:'Infrastructure'},
  {id:'swagger',name:'Swagger API Playground',icon:Activity,group:'Infrastructure'},
  {id:'identity',name:'Identity and Authentication',icon:Users,group:'Security'},
  {id:'jwt',name:'JWT and Refresh Tokens',icon:KeyRound,group:'Security'},
  {id:'security',name:'Security Filter Chain',icon:ShieldCheck,group:'Security'},
  {id:'hmac',name:'HMAC and Internal Trust',icon:LockKeyhole,group:'Security'},
  {id:'rbac',name:'RBAC and Bank Isolation',icon:CircleStop,group:'Security'},
  {id:'spring',name:'Spring Boot Execution',icon:Server,group:'Code'},
  {id:'dto',name:'DTO and MapStruct',icon:Braces,group:'Code'},
  {id:'database',name:'JPA and PostgreSQL',icon:Database,group:'Database'},
  {id:'initialization',name:'Database Initialization',icon:Table2,group:'Database'},
  {id:'configuration',name:'Configuration Service',icon:Settings2,group:'Business'},
  {id:'ingestion',name:'Ingestion Service',icon:Upload,group:'Business'},
  {id:'dq',name:'Data Quality',icon:TestTube2,group:'Business'},
  {id:'reconciliation',name:'Reconciliation',icon:GitBranch,group:'Business'},
  {id:'calculation',name:'Calculation Service',icon:Gauge,group:'Business'},
  {id:'reporting',name:'Reporting Service',icon:FileText,group:'Business'},
  {id:'workflow',name:'Approval Workflow',icon:Workflow,group:'Business'},
  {id:'queries',name:'Regulatory Query',icon:Search,group:'Business'},
  {id:'notification',name:'Notification Service',icon:Bell,group:'Business'},
  {id:'feign',name:'OpenFeign Communication',icon:Network,group:'Infrastructure'},
  {id:'resilience',name:'Resilience4j',icon:Zap,group:'Infrastructure'},
  {id:'errors',name:'Error and Exception Lab',icon:XCircle,group:'Operations'},
  {id:'logging',name:'Logging and Actuator',icon:Activity,group:'Operations'},
  {id:'testing',name:'Testing and JaCoCo',icon:TestTube2,group:'Operations'},
  {id:'devops',name:'Git, Podman and Jenkins',icon:Box,group:'Operations'},
  {id:'mission',name:'End-to-End Banking Mission',icon:Workflow,group:'Learning'},
  {id:'debug',name:'Architecture Debugging Challenges',icon:AlertTriangle,group:'Learning'},
  {id:'knowledge',name:'Project Knowledge Base',icon:BookOpen,group:'Learning'},
]

const serviceOperations: Record<string,number> = {Identity:35,Configuration:30,Ingestion:35,Reconciliation:38,Calculation:31,Reporting:49,Notification:32}
const addTime = () => new Date().toLocaleTimeString([],{hour12:false})

export default function App() {
  const [mode,setMode] = useState<Mode>('current')
  const [active,setActive] = useState('overview')
  const [employeeId,setEmployeeId] = useState('EMP1001')
  const [loggedIn,setLoggedIn] = useState(true)
  const [tokenExpired,setTokenExpired] = useState(false)
  const [selectedBank,setSelectedBank] = useState('DEMO001')
  const [search,setSearch] = useState('')
  const [sidebar,setSidebar] = useState(true)
  const [running,setRunning] = useState(true)
  const [speed,setSpeed] = useState(1)
  const [sourceId,setSourceId] = useState<number|null>(null)
  const [feedId,setFeedId] = useState<number|null>(null)
  const [scheduleId,setScheduleId] = useState<number|null>(null)
  const [submissionId,setSubmissionId] = useState<number|null>(null)
  const [codeId,setCodeId] = useState<number|null>(null)
  const [configId,setConfigId] = useState<number|null>(null)
  const [workflowStage,setWorkflowStage] = useState(0)
  const [malware,setMalware] = useState<'UNVERIFIED'|'CLEAN'|'INFECTED'>('UNVERIFIED')
  const [events,setEvents] = useState<EventItem[]>([
    {id:1,time:addTime(),category:'login',title:'Simulation initialized',detail:'Current Implementation Mode loaded. No real backend is connected.'},
  ])
  const employee = useMemo(()=>employees.find(e=>e.id===employeeId)!,[employeeId])
  const lab = labs.find(l=>l.id===active)!

  const addEvent=(category:EventItem['category'],title:string,detail:string)=>{
    setEvents(prev=>[{id:Date.now(),time:addTime(),category,title,detail},...prev].slice(0,80))
  }
  const switchEmployee=(id:string)=>{
    setEmployeeId(id); setLoggedIn(false); setTokenExpired(false)
    addEvent('login','Employee switched',`${id} requires a fresh simulation login.`)
  }
  const login=()=>{setLoggedIn(true);setTokenExpired(false);addEvent('login','Login successful',`${employee.id} authenticated; a fictional session and tokens were created.`)}
  const reset=()=>{
    setMode('current');setActive('overview');setEmployeeId('EMP1001');setLoggedIn(true);setTokenExpired(false)
    setSelectedBank('DEMO001');setSourceId(null);setFeedId(null);setScheduleId(null);setSubmissionId(null)
    setCodeId(null);setConfigId(null);setWorkflowStage(0);setMalware('UNVERIFIED')
    setEvents([{id:1,time:addTime(),category:'login',title:'Simulation reset',detail:'Synthetic state restored.'}])
  }
  const createSource=()=>{
    if(!loggedIn||!employee.permissions.includes('SOURCE_SYSTEM_CREATE')){addEvent('error','403 Forbidden','Missing SOURCE_SYSTEM_CREATE permission.');return}
    const id=(sourceId??0)+1;setSourceId(id);addEvent('database','Source system committed',`ingestion_schema.source_systems inserted synthetic source ID ${id}.`)
  }
  const createFeed=()=>{
    if(!sourceId){addEvent('error','Source required','Create a source system first.');return}
    if(!loggedIn||!employee.permissions.includes('DATA_FEED_CREATE')){addEvent('error','403 Forbidden','Missing DATA_FEED_CREATE permission.');return}
    const id=(feedId??0)+1;setFeedId(id);addEvent('database','Data feed committed',`data_feeds inserted sourceSystemId=${sourceId}, feedId=${id}.`)
  }
  const createSchedule=()=>{
    if(!feedId){addEvent('error','Feed required','Create a data feed first.');return}
    if(!employee.permissions.includes('INGESTION_SCHEDULE_READ')){addEvent('error','403 Forbidden','Missing schedule permission.');return}
    const id=(scheduleId??0)+1;setScheduleId(id);addEvent('database','Ingestion schedule committed',`ingestion_schedules inserted feedId=${feedId}, scheduleId=${id}.`)
  }
  const uploadCsv=()=>{
    if(!sourceId||!feedId){addEvent('error','Prerequisite missing','Create source and feed first.');return}
    if(!employee.permissions.includes('DATA_SUBMISSION_CREATE')){addEvent('error','403 Forbidden','Missing DATA_SUBMISSION_CREATE permission.');return}
    const id=(submissionId??0)+1;setSubmissionId(id);setMalware('UNVERIFIED');addEvent('database','CSV submission committed',`data_submissions inserted submissionId=${id}; malwareScanStatus=UNVERIFIED.`)
  }
  const createCode=()=>{if(!employee.permissions.includes('CODE_MASTER_CREATE')){addEvent('error','403 Forbidden','Missing CODE_MASTER_CREATE permission.');return}setCodeId((codeId??0)+1);addEvent('database','Code Master committed','configuration_schema.code_masters inserted SWAGGER_DEMO_001.')}
  const createConfig=()=>{if(!employee.permissions.includes('CONFIGURATION_CREATE')){addEvent('error','403 Forbidden','Missing CONFIGURATION_CREATE permission.');return}setConfigId((configId??0)+1);addEvent('database','Configuration committed','configuration_schema.system_configurations inserted SWAGGER_DEMO_001.')}
  const scanFile=()=>{
    if(mode==='current'){addEvent('error','Malware scanner unavailable','Upload remains UNVERIFIED.');return}
    setMalware('CLEAN');addEvent('security','Hypothetical CLEAN scan','Learning Mode only: fictional scanner marked the file CLEAN.')
  }
  const advanceWorkflow=()=>{
    if(mode==='current'){addEvent('error','Workflow BLOCKED','Approved snapshot, template content and renderer are unavailable.');return}
    if(workflowStage<7){setWorkflowStage(s=>s+1);addEvent('workflow','Workflow stage advanced',`Hypothetical stage ${workflowStage+1} completed.`)}
  }

  const filteredLabs=labs.filter(l=>{const q=search.toLowerCase(); return !q||l.name.toLowerCase().includes(q)||l.group.toLowerCase().includes(q)})

  return (
    <div className="sim-shell">
      <aside className={sidebar?'sidebar':'sidebar collapsed'}>
        <div className="brand"><div className="brand-mark"><Activity size={21}/></div>{sidebar&&<div><strong>BaselTrack</strong><span>Universe</span></div>}</div>
        <button className="collapse" onClick={()=>setSidebar(s=>!s)}>{sidebar?<ChevronLeft size={16}/>:<ChevronRight size={16}/>}</button>
        <div className="nav-scroll">
          {['Foundation','Infrastructure','Security','Code','Database','Business','Operations','Learning'].map(group=>(
            <div className="nav-group" key={group}>
              {sidebar&&<div className="nav-label">{group}</div>}
              {filteredLabs.filter(l=>l.group===group).map(l=><button key={l.id} className={active===l.id?'nav-item active':'nav-item'} onClick={()=>setActive(l.id)} title={l.name}><l.icon size={17}/>{sidebar&&<span>{l.name}</span>}</button>)}
            </div>
          ))}
        </div>
      </aside>
      <main className="workspace">
        <header className="topbar">
          <div><span className="eyebrow">SIMULATION LABORATORY</span><h1>{lab.name}</h1></div>
          <div className="top-actions">
            <input className="lab-search" value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search laboratories"/>
            <div className="mode-switch">
              <button className={mode==='current'?'active':''} onClick={()=>setMode('current')}>Current implementation</button>
              <button className={mode==='learning'?'active learning':''} onClick={()=>setMode('learning')}>Learning mode</button>
            </div>
            <button className="icon-button" onClick={()=>setRunning(r=>!r)}>{running?<Pause size={16}/>:<Play size={16}/>}</button>
            <button className="icon-button" onClick={()=>setSpeed(s=>s===1?2:s===2?.5:1)}>{speed}×</button>
            <button className="icon-button" onClick={reset}><RotateCcw size={16}/></button>
          </div>
        </header>
        <section className="status-strip">
          <div><span className="live-dot"/>9 services represented</div><div>8 Eureka clients</div><div>250 live APIs</div>
          <div className={mode==='current'?'mode-chip current':'mode-chip learning'}>{mode==='current'?'ACTUAL STATE':'EDUCATIONAL SIMULATION'}</div>
        </section>
        <AnimatePresence mode="wait">
          <motion.div key={active} initial={{opacity:0,y:8}} animate={{opacity:1,y:0}} exit={{opacity:0,y:-8}} transition={{duration:.18}}>
            {active==='overview'&&<Overview mode={mode} employee={employee} switchEmployee={switchEmployee}/>}
            {active==='architecture'&&<Architecture/>}
            {active==='identity'&&<IdentityLab employee={employee} loggedIn={loggedIn} login={login} switchEmployee={switchEmployee} addEvent={addEvent}/>}
            {active==='jwt'&&<JwtLab employee={employee} expired={tokenExpired} expire={()=>setTokenExpired(true)} login={loggedIn}/>}
            {active==='gateway'&&<GatewayLab loggedIn={loggedIn} tokenExpired={tokenExpired} addEvent={addEvent}/>}
            {active==='eureka'&&<EurekaLab/>}
            {active==='security'&&<SecurityLab/>}
            {active==='hmac'&&<HmacLab employee={employee}/>}
            {active==='rbac'&&<RbacLab employee={employee} selectedBank={selectedBank} setSelectedBank={setSelectedBank}/>}
            {active==='database'&&<DatabaseLab sourceId={sourceId} feedId={feedId} scheduleId={scheduleId} submissionId={submissionId} malware={malware}/>}
            {active==='initialization'&&<InitializationLab key={mode} mode={mode} addEvent={addEvent}/>}
            {active==='configuration'&&<ConfigurationLab employee={employee} codeId={codeId} configId={configId} createCode={createCode} createConfig={createConfig}/>}
            {active==='ingestion'&&<IngestionLab sourceId={sourceId} feedId={feedId} scheduleId={scheduleId} submissionId={submissionId} malware={malware} createSource={createSource} createFeed={createFeed} createSchedule={createSchedule} uploadCsv={uploadCsv} scanFile={scanFile} mode={mode}/>}
            {active==='dq'&&<DqLab mode={mode}/>}
            {active==='reconciliation'&&<ReconciliationLab mode={mode}/>}
            {active==='calculation'&&<CalculationLab mode={mode}/>}
            {active==='reporting'&&<ReportingLab mode={mode}/>}
            {active==='workflow'&&<WorkflowLab mode={mode} stage={workflowStage} advance={advanceWorkflow}/>}
            {active==='queries'&&<QueryLab mode={mode}/>}
            {active==='notification'&&<NotificationLab mode={mode}/>}
            {active==='feign'&&<FeignLab/>}
            {active==='resilience'&&<ResilienceLab/>}
            {active==='swagger'&&<SwaggerLab loggedIn={loggedIn}/>}
            {active==='testing'&&<TestingLab/>}
            {active==='mission'&&<MissionLab mode={mode} stage={workflowStage} advance={advanceWorkflow}/>}
            {active==='debug'&&<DebugLab/>}
            {['stack','startup','build','spring','dto','logging','errors','devops','knowledge'].includes(active)&&<GenericLab active={active}/>}
          </motion.div>
        </AnimatePresence>
      </main>
      <Timeline events={events}/>
    </div>
  )
}

function Panel({title,children,className='' }:{title:string;children:React.ReactNode;className?:string}) {
  return <section className={`panel ${className}`}><div className="panel-title">{title}</div><div className="panel-body">{children}</div></section>
}

function Metric({value,label}:{value:string|number;label:string}) {
  return <div className="metric"><strong>{value}</strong><span>{label}</span></div>
}

function Overview({mode,employee,switchEmployee}:{mode:Mode;employee:Employee;switchEmployee:(id:string)=>void}) {
  return <div className="overview-grid">
    <Panel title="System status" className="wide"><div className="system-status">{services.map(s=><div className="service-pill" key={s.id}><span style={{background:s.color}}/><b>{s.name}</b><small>{s.port}</small><em>UP</em></div>)}</div></Panel>
    <Panel title="Active employee"><div className="employee-card"><div className="avatar">{employee.id.slice(-2)}</div><div><h3>{employee.id}</h3><p>{employee.role}</p><div className="bank-tags">{employee.banks.map(b=><span key={b}>{b}</span>)}</div></div></div><div className="employee-task">{employee.task}</div></Panel>
    <Panel title="Switch employee"><div className="employee-grid">{employees.map(e=><button key={e.id} className={employee.id===e.id?'employee-button active':'employee-button'} onClick={()=>switchEmployee(e.id)}><b>{e.id}</b><span>{e.role}</span></button>)}</div></Panel>
    <Panel title="Request journey" className="wide"><div className="flow-line">{['Browser','Gateway','Security','Identity','Database','JWT','Service','Response'].map((x,i)=><div className="flow-node" key={x}><span>{i+1}</span><b>{x}</b></div>)}</div></Panel>
    <Panel title="Database snapshot" className="wide"><div className="metric-grid"><Metric value="83" label="Tables"/><Metric value="12" label="Populated"/><Metric value="71" label="Empty"/><Metric value="11" label="Employees"/><Metric value="2" label="Banks"/><Metric value="108" label="Permissions"/></div><div className={mode==='current'?'notice':'notice learning'}>{mode==='current'?<><AlertTriangle size={16}/>Current implementation. Missing providers remain BLOCKED.</>:<><Zap size={16}/>Hypothetical successful workflow enabled.</>}</div></Panel>
  </div>
}

function Architecture() {
  return <div className="architecture-canvas">
    <div className="scene-grid"/>
    <div className="cloud-node external"><Globe2/><b>Browser / Swagger</b></div>
    <div className="packet blue packet-a"/>
    <div className="packet purple packet-b"/>
    <div className="gateway-node"><ShieldCheck/><b>API Gateway</b><small>8080</small></div>
    <div className="eureka-node"><Network/><b>Eureka</b><small>8761</small></div>
    <div className="service-grid">
      {services.slice(2).map(s=><div className="iso-service" key={s.id}><s.icon/><b>{s.name}</b><small>{s.port}</small></div>)}
    </div>
    <div className="db-node"><Database/><b>PostgreSQL</b><small>baseltrack</small></div>
  </div>
}

function IdentityLab({employee,loggedIn,login,switchEmployee,addEvent}:{employee:Employee;loggedIn:boolean;login:()=>void;switchEmployee:(id:string)=>void;addEvent:(c:EventItem['category'],t:string,d:string)=>void}) {
  const [attempt,setAttempt]=useState('')
  return <div className="two-col">
    <Panel title="Employee workstation"><div className="login-card"><div className="avatar large">{employee.id.slice(-2)}</div><h2>{employee.id}</h2><p>{employee.role}</p><div className="bank-tags">{employee.banks.map(b=><span key={b}>{b}</span>)}</div><button className="primary" onClick={login}><KeyRound size={16}/>Simulate login</button></div></Panel>
    <Panel title="Login request"><pre>{`{\n  "username": "${employee.id}",\n  "password": "SIMULATION_PASSWORD"\n}`}</pre><div className={loggedIn?'result success':'result error'}>{loggedIn?<><CheckCircle2/>Session and fictional tokens created</>:<><XCircle/>Login required</>}</div><button className="secondary" onClick={()=>{setAttempt(loggedIn?'':'Invalid credentials');addEvent(loggedIn?'login':'error',loggedIn?'Login request dispatched':'Login rejected',loggedIn?'Request traveled through Gateway and Identity.':'Employee session remains unauthenticated.')}}>{attempt||'Dispatch POST /api/auth/login'}</button></Panel>
    <Panel title="Employee switch" className="wide"><div className="employee-grid">{employees.map(e=><button key={e.id} className={employee.id===e.id?'employee-button active':'employee-button'} onClick={()=>switchEmployee(e.id)}><b>{e.id}</b><span>{e.role}</span></button>)}</div></Panel>
  </div>
}

function JwtLab({employee,expired,expire,login}:{employee:Employee;expired:boolean;expire:()=>void;login:boolean}) {
  return <div className="two-col">
    <Panel title="Fictional JWT"><div className="jwt-parts"><span>HEADER</span><b>.</b><span>PAYLOAD</span><b>.</b><span>HS256</span></div><pre>{JSON.stringify({sub:employee.id,type:'access',roles:[employee.role],bankIds:employee.banks,iss:'baseltrack',aud:'baseltrack-api',exp:expired?'EXPIRED':'VALID_IN_SIMULATION_CLOCK'},null,2)}</pre></Panel>
    <Panel title="Token clock"><div className="token-clock"><div className={expired?'clock-ring expired':'clock-ring'}>{expired?'EXPIRED':'VALID'}</div><button className="danger" onClick={expire}>Advance beyond expiration</button><div className="notice">{login?'Active simulation session':'Login required'}</div></div></Panel>
  </div>
}

function GatewayLab({loggedIn,tokenExpired,addEvent}:{loggedIn:boolean;tokenExpired:boolean;addEvent:(c:EventItem['category'],t:string,d:string)=>void}) {
  const [method,setMethod]=useState('GET')
  const [path,setPath]=useState('/api/profile')
  const execute=()=>{
    if(!loggedIn||tokenExpired){addEvent('error','401 Unauthorized','Missing, expired or revoked simulation JWT.');return}
    addEvent('network','Request routed','Gateway validated JWT, session and bank scope, signed trusted context and forwarded the request.')
  }
  return <div className="two-col">
    <Panel title="Request console"><div className="request-builder"><select value={method} onChange={e=>setMethod(e.target.value)}><option>GET</option><option>POST</option><option>PUT</option><option>PATCH</option><option>DELETE</option></select><input value={path} onChange={e=>setPath(e.target.value)}/><button className="primary" onClick={execute}>Dispatch</button></div><pre>{`${method} ${path}\nAuthorization: Bearer <simulation-token>\nX-Correlation-Id: simulated-correlation-id`}</pre></Panel>
    <Panel title="Gateway pipeline"><Pipeline steps={['Public-route check','JWT signature','Claims','Session verification','Permission mapping','Bank scope','Target HMAC','Downstream']}/></Panel>
  </div>
}

function EurekaLab(){return <div className="two-col"><Panel title="Eureka registry" className="wide"><div className="service-status-grid">{services.map(s=><div className="registry-row" key={s.id}><s.icon/><b>{s.name.toUpperCase()}</b><span>{s.port}</span><em>UP</em></div>)}</div></Panel><Panel title="Discovery trace" className="wide"><div className="flow-line"><div className="flow-node"><span>1</span><b>Register</b></div><div className="flow-node"><span>2</span><b>Heartbeat</b></div><div className="flow-node"><span>3</span><b>Fetch registry</b></div><div className="flow-node"><span>4</span><b>Load balance</b></div></div></Panel></div>}

function SecurityLab(){const steps=['Incoming request','Public-route classification','Untrusted-header removal','JWT extraction','JWT validation','Session verification','Permission and bank authorization','HMAC signing','Downstream security'];return <Panel title="Gateway and downstream filter chain" className="wide"><Pipeline steps={steps}/><div className="notice"><ShieldCheck size={16}/>Downstream services verify HMAC and construct GatewayPrincipal. They do not validate the external JWT again.</div></Panel>}

function Pipeline({steps}:{steps:string[]}) {
  return <div className="pipeline">{steps.map((s,i)=><div className="pipeline-step" key={s}><span>{i+1}</span><b>{s}</b>{i<steps.length-1&&<ChevronRight size={14}/>}</div>)}</div>
}

function HmacLab({employee}:{employee:Employee}) {
  return <div className="two-col"><Panel title="Signed internal context"><pre>{JSON.stringify({caller:'api-gateway',target:'identity-service',userId:employee.id,roles:[employee.role],permissions:employee.permissions.slice(0,5),bankIds:employee.banks,sessionId:'fictional-session-uuid',timestamp:'fictional-unix-time',nonce:'fictional-nonce',signature:'HMAC-SHA256(...)'},null,2)}</pre></Panel><Panel title="Signing boundary"><div className="crypto-diagram"><div><KeyRound/><b>JWT_SECRET</b><span>Identity + Gateway only</span></div><div className="crypto-arrow">≠</div><div><LockKeyhole/><b>Target HMAC keys</b><span>Separate caller/target pairs</span></div></div><div className="notice"><ShieldCheck size={16}/>A modified request, wrong target or replayed timestamp is rejected.</div></Panel></div>
}

function RbacLab({employee,selectedBank,setSelectedBank}:{employee:Employee;selectedBank:string;setSelectedBank:(b:string)=>void}) {
  const [permission,setPermission]=useState('REPORT_READ')
  const authorized=employee.permissions.includes(permission)&&employee.banks.includes(selectedBank)
  return <div className="two-col"><Panel title="Authorization simulator"><label>Employee</label><div className="readonly-value">{employee.id} — {employee.role}</div><label>Bank</label><div className="choice-row">{['DEMO001','DEMO002'].map(b=><button key={b} className={selectedBank===b?'choice active':'choice'} onClick={()=>setSelectedBank(b)}>{b}</button>)}</div><label>Permission</label><select value={permission} onChange={e=>setPermission(e.target.value)}>{['PROFILE_READ','USER_READ','SOURCE_SYSTEM_CREATE','CALCULATION_READ','REPORT_READ','REPORT_RISK_REVIEW','REPORT_COMPLIANCE_APPROVE','REPORT_MANAGEMENT_APPROVE','AUDIT_READ','QUERY_READ'].map(p=><option key={p}>{p}</option>)}</select></Panel><Panel title="Decision"><div className={authorized?'decision authorized':'decision denied'}>{authorized?<CheckCircle2 size={32}/>:<XCircle size={32}/>}<h2>{authorized?'AUTHORIZED':'DENIED'}</h2><p>{authorized?'Permission and bank scope both match.':'The permission or bank scope is missing.'}</p></div></Panel></div>
}

function DatabaseLab({sourceId,feedId,scheduleId,submissionId,malware}:{sourceId:number|null;feedId:number|null;scheduleId:number|null;submissionId:number|null;malware:string}) {
  const schemas=[{name:'identity_schema',tables:12,count:12},{name:'configuration_schema',tables:7,count:7},{name:'ingestion_schema',tables:8,count:8},{name:'reconciliation_schema',tables:16,count:16},{name:'calculation_schema',tables:12,count:12},{name:'reporting_schema',tables:14,count:14},{name:'notification_schema',tables:9,count:9}]
  return <div className="two-col"><Panel title="PostgreSQL baseltrack" className="wide"><div className="schema-grid">{schemas.map(s=><div className="schema-card" key={s.name}><Database/><b>{s.name}</b><span>{s.tables} mapped tables</span></div>)}</div></Panel><Panel title="Current synthetic state"><table className="data-table"><tbody><tr><th>Record</th><th>ID / state</th></tr><tr><td>sourceSystems</td><td>{sourceId??'No record'}</td></tr><tr><td>dataFeeds</td><td>{feedId??'No record'}</td></tr><tr><td>ingestionSchedules</td><td>{scheduleId??'No record'}</td></tr><tr><td>dataSubmissions</td><td>{submissionId??'No record'}</td></tr><tr><td>malwareScanStatus</td><td>{malware}</td></tr></tbody></table></Panel><Panel title="Transaction inspector"><div className="tx-state"><div>PENDING</div><ChevronRight/><div>COMMIT</div></div><p>Rows appear only after simulated commit. A 403 or validation error rolls the transaction back.</p></Panel></div>
}

function InitializationLab({mode,addEvent}:{mode:Mode;addEvent:(c:EventItem['category'],t:string,d:string)=>void}) {
  const target='simulator-db.example:5432/baseltrack_dev'
  const [preflight,setPreflight]=useState(false)
  const [targetConfirmation,setTargetConfirmation]=useState('')
  const [authorizationReference,setAuthorizationReference]=useState('')
  const [result,setResult]=useState<'idle'|'preflight'|'blocked'|'confirmation'|'committed'>('idle')

  const runDryRun=()=>{
    setPreflight(true)
    setResult('preflight')
    addEvent('database','Simulated read-only preflight','The simulator does not read .env or connect to a database.')
  }
  const apply=()=>{
    if(mode==='current'){
      setResult('blocked')
      addEvent('error','Remote apply refused','The reviewed proposal is local-only; no database was contacted or changed.')
      return
    }
    if(!preflight){
      setPreflight(true)
      setResult('confirmation')
      addEvent('database','Hypothetical preflight complete','Learning mode assumes a reviewed target-specific proposal.')
      return
    }
    if(targetConfirmation!==target||!authorizationReference.trim()){
      setResult('confirmation')
      return
    }
    setResult('committed')
    addEvent('database','Hypothetical transaction committed','Learning mode only: synthetic records passed post-write verification.')
  }

  return <div className="two-col">
    <Panel title="Database evolution" className="wide">
      <div className="migration-line"><div><b>Initial state</b><span>80 tables</span><span>103 permissions</span></div><ChevronRight/><div><b>Current schema</b><span>83 tables</span><span>108 permissions</span></div></div>
    </Panel>
    <Panel title="Remote JDBC bootstrap">
      <div className="module-list">
        <div><b>Connection settings</b><span>DB_HOST · DB_PORT · DB_NAME · DB_USERNAME · DB_PASSWORD</span></div>
        <div><b>JDBC URL</b><span>Built from those values; existing query options are retained.</span></div>
        <div><b>Password handling</b><span>DEFAULT_EMPLOYEE_PASSWORD stays private and is hashed with BCrypt strength 12.</span></div>
        <div><b>Reviewed fixture</b><span>{mode==='current'?'Pinned proposal is local-only; remote apply is refused.':'Fictional target-specific approval for this learning scenario.'}</span></div>
      </div>
      <div className="notice"><Database size={16}/>Target shown for this browser-only simulation: <code>{target}</code></div>
    </Panel>
    <Panel title="Commands and safeguards">
      <pre>{'.\\scripts\\initialize-development-access-remote.ps1 -EnvFile .env\n.\\scripts\\initialize-development-access-remote.ps1 -EnvFile .env -ApplyApproved'}</pre>
      <Pipeline steps={['Read .env','Build JDBC URL','Check proposal fingerprint','Verify connected target','Read-only dry-run','Interactive target + approval','BCrypt + transaction']}/>
      <div className="notice">No environment file, database, backend, or external approval service is accessed by this simulator.</div>
    </Panel>
    <Panel title="Dry-run and apply controls" className="wide">
      <div className="choice-row">
        <button className="secondary" onClick={runDryRun}>Run simulated dry-run</button>
        <button className={mode==='current'?'danger':'primary'} onClick={apply}>{mode==='current'?'Attempt remote apply':'Simulate approved apply'}</button>
      </div>
      {mode==='learning'&&<div className="bootstrap-confirmation">
        <label htmlFor="sim-target-confirmation">Exact target confirmation</label>
        <input id="sim-target-confirmation" value={targetConfirmation} onChange={event=>setTargetConfirmation(event.target.value)} placeholder={target}/>
        <label htmlFor="sim-authorization-reference">Fictional authorization reference</label>
        <input id="sim-authorization-reference" value={authorizationReference} onChange={event=>setAuthorizationReference(event.target.value)} placeholder="SIM-APPROVAL-001"/>
      </div>}
      <div className={result==='blocked'?'decision denied':result==='committed'?'decision authorized':'notice'} aria-live="polite">
        {result==='idle'&&'No simulated database work has run.'}
        {result==='preflight'&&'SIMULATED ONLY — read-only preflight represented; no live connection was made.'}
        {result==='blocked'&&'BLOCKED — the current proposal is local-only. No target prompt or database write is allowed.'}
        {result==='confirmation'&&'Confirmation required — use the exact displayed target and a fictional reference in Learning mode.'}
        {result==='committed'&&'HYPOTHETICAL COMMIT — Learning mode only; not a real provisioning result.'}
      </div>
    </Panel>
  </div>
}

function ConfigurationLab({employee,codeId,configId,createCode,createConfig}:{employee:Employee;codeId:number|null;configId:number|null;createCode:()=>void;createConfig:()=>void}) {
  return <div className="two-col"><Panel title="Configuration office"><div className="module-list"><div><b>GET /api/modules</b><span>7 modules</span></div><div><b>GET /api/code-masters</b><span>0 project-approved code values</span></div><div><b>GET /api/configurations</b><span>0 seed configurations</span></div></div></Panel><Panel title="Synthetic demonstration records"><button className="primary" onClick={createCode}>Create SWAGGER_DEMO_001 Code Master</button><button className="primary" onClick={createConfig}>Create SWAGGER_DEMO_001 configuration</button><div className="id-cards"><div>codeId <b>{codeId??'—'}</b></div><div>configId <b>{configId??'—'}</b></div></div><div className="notice">Employee: {employee.id}. Actual records are synthetic and isolated.</div></Panel></div>
}

function IngestionLab({sourceId,feedId,scheduleId,submissionId,malware,createSource,createFeed,createSchedule,uploadCsv,scanFile,mode}:{sourceId:number|null;feedId:number|null;scheduleId:number|null;submissionId:number|null;malware:string;createSource:()=>void;createFeed:()=>void;createSchedule:()=>void;uploadCsv:()=>void;scanFile:()=>void;mode:Mode}) {
  return <div className="two-col"><Panel title="Dependency chain"><div className="ingestion-chain"><button onClick={createSource}><span>1</span><b>Source system</b><em>{sourceId??'Create'}</em></button><button onClick={createFeed}><span>2</span><b>Data feed</b><em>{feedId??'Needs source'}</em></button><button onClick={createSchedule}><span>3</span><b>Schedule</b><em>{scheduleId??'Needs feed'}</em></button><button onClick={uploadCsv}><span>4</span><b>CSV upload</b><em>{submissionId??'Needs both'}</em></button></div></Panel><Panel title="Submission state"><div className="submission-state"><div className="status-row"><span>malwareScanStatus</span><b className="amber">{malware}</b></div><div className="status-row"><span>submissionStatus</span><b>{submissionId?'RECEIVED':'—'}</b></div><div className="status-row"><span>processingStatus</span><b>{submissionId?'PENDING':'—'}</b></div><div className="status-row"><span>validationStatus</span><b>{submissionId?'PENDING':'—'}</b></div></div><button className={mode==='current'?'danger':'primary'} onClick={scanFile}>{mode==='current'?'Run unavailable scanner':'Run hypothetical CLEAN scan'}</button></Panel></div>
}

function DqLab({mode}:{mode:Mode}) {
  return <div className="two-col"><Panel title="Synthetic quality dataset"><table className="data-table"><tbody><tr><th>Record</th><th>Amount A</th><th>Amount B</th><th>Result</th></tr><tr><td>Q-001</td><td>10,000</td><td>10,000</td><td><b className="green">MATCH</b></td></tr><tr><td>Q-002</td><td>10,000</td><td>9,800</td><td><b className="amber">VARIANCE 200</b></td></tr><tr><td>Q-003</td><td>—</td><td>7,500</td><td><b className="red">INVALID</b></td></tr></tbody></table></Panel><Panel title="Validation controls"><div className="notice">{mode==='current'?<><AlertTriangle/>No approved source evidence or matching policy. Execution is BLOCKED.</>:<><Zap/>Learning-only correction and revalidation enabled.</>}</div><Pipeline steps={['Ingested file','Rule evaluation','Issue creation','Investigation','Correction','Revalidation']}/></Panel></div>
}

function ReconciliationLab({mode}:{mode:Mode}) {
  return <div className="two-col"><Panel title="Reconciliation workspace" className="wide"><div className="reconcile-sets"><div><b>Source records</b><div>10,000</div><div>10,000</div><div>—</div></div><div className="match-arrows"><span>≈</span><span>≈</span><span>≠</span></div><div><b>Target records</b><div>10,000</div><div>9,800</div><div>7,500</div></div></div></Panel><Panel title="Current handoff"><div className={mode==='current'?'decision denied':'decision authorized'}>{mode==='current'?<><XCircle/><h2>BLOCKED</h2><p>Approved matching policy and reconciliation evidence unavailable.</p></>:<><CheckCircle2/><h2>EDUCATIONAL ELIGIBLE</h2><p>Synthetic learning dataset only.</p></>}</div></Panel></div>
}

function CalculationLab({mode}:{mode:Mode}) {
  const [eligible,setEligible]=useState(false)
  return <div className="two-col"><Panel title="Calculation dependencies"><Pipeline steps={['Reconciliation API 4.18','Ingestion eligibility','Calculation policy','OpenFeign response']}/><button className="primary" onClick={()=>setEligible(mode==='learning')}>{mode==='learning'?'Run hypothetical eligibility':'Check real-style eligibility'}</button></Panel><Panel title="Calculation result"><div className={eligible?'decision authorized':'decision denied'}>{eligible?<><CheckCircle2 size={30}/><h2>HYPOTHETICAL ELIGIBLE</h2><p>Educational only: provider and policy values would be supplied.</p></>:<><XCircle size={30}/><h2>BLOCKED</h2><p>Approved validated-input and policy evidence unavailable.</p></>}</div></Panel></div>
}

function ReportingLab({mode}:{mode:Mode}) {
  return (
    <div className="two-col">
      <Panel title="Reporting department">
        <div className="module-list">
          <div><b>Report requests</b><span>0 records</span></div>
          <div><b>Report templates</b><span>0 seed templates</span></div>
          <div><b>Reports</b><span>0 generated records</span></div>
          <div><b>Workflows</b><span>0 workflow instances</span></div>
        </div>
      </Panel>
      <Panel title="Generation gate">
        <div className={mode==='current'?'decision denied':'decision authorized'}>
          {mode==='current'?(
            <><XCircle/><h2>BLOCKED</h2><p>Approved snapshot, template content and renderer unavailable.</p></>
          ):(
            <><CheckCircle2/><h2>EDUCATIONAL READY</h2><p>Hypothetical template and renderer only.</p></>
          )}
        </div>
      </Panel>
    </div>
  )
}

function WorkflowLab({mode,stage,advance}:{mode:Mode;stage:number;advance:()=>void}) {
  const stages=['EMP1005 Generation','EMP1006 Risk','EMP1007 Finance','SYSTEM Internal gate','EMP1008 Compliance','EMP1009 Management','EMP1005 Submission','EMP1011 Regulatory review']
  return <div className="two-col"><Panel title="Approved stage sequence" className="wide"><div className="workflow-map">{stages.map((s,i)=><div className={i<stage?'stage done':i===stage?'stage active':'stage'} key={s}><span>{i+1}</span><b>{s}</b></div>)}</div></Panel><Panel title="Stage action" className="wide"><button className="primary" onClick={advance}>{mode==='current'?'Attempt stage progression':'Advance hypothetical workflow'}</button><div className="notice">{mode==='current'?'Current mode is fail-closed until genuine approved report data exists.':'Learning mode: stage roles and maker-checker are simulated.'}</div></Panel></div>
}

function QueryLab({mode}:{mode:Mode}) {
  const [state,setState]=useState('OPEN')
  return (
    <div className="two-col">
      <Panel title="Reporting workflow query">
        <div className="query-card">
          <b>SWAGGER_QUERY_001</b><span>Separate Reporting workflow resource</span>
          <select value={state} onChange={e=>setState(e.target.value)}>
            <option>OPEN</option><option>ASSIGNED</option><option>RESPONDED</option>
            <option>RESOLVED</option><option>ACCEPTED</option><option>REOPENED</option>
          </select>
        </div>
      </Panel>
      <Panel title="Employee eligibility">
        <div className={mode==='current'?'decision denied':'decision authorized'}>
          {mode==='current'?(
            <><XCircle/><h2>NOT VERIFIED</h2><p>Individual identity eligibility contract unavailable.</p></>
          ):(
            <><CheckCircle2/><h2>HYPOTHETICAL ELIGIBLE</h2><p>Coordinator EMP1009 / reviewer EMP1011.</p></>
          )}
        </div>
      </Panel>
    </div>
  )
}

function NotificationLab({mode}:{mode:Mode}) {
  return <div className="two-col"><Panel title="Notification Service"><div className="metric-grid"><Metric value="0" label="Notification records"/><Metric value="0" label="Queries"/><Metric value="0" label="Attachments"/></div></Panel><Panel title="External delivery"><div className="decision denied"><XCircle size={30}/><h2>NOT CONFIGURED</h2><p>POST /api/notifications/send is Gateway default-denied. No email/SMS/push provider exists.</p></div>{mode==='learning'&&<div className="notice learning">Learning mode can display a hypothetical notification queue only.</div>}</Panel></div>
}

function FeignLab() {
  const [step,setStep]=useState(0)
  const comms=[
    {name:'Gateway → Identity',status:'Live profile verification',path:'/internal/auth/sessions/validate'},
    {name:'Identity → Configuration',status:'Implemented; live acknowledgment pending',path:'/internal/audit/events/{eventId}'},
    {name:'Calculation → Reconciliation',status:'Live BLOCKED provider result',path:'/api/dq/validated-risk-inputs'},
  ]
  return <div className="two-col"><Panel title="OpenFeign network"><button className="primary" onClick={()=>setStep(s=>(s+1)%comms.length)}>Run next communication</button><div className="packet-lab"><div className="packet-node">Caller</div><div className="packet-track"><motion.div className="moving-packet" animate={{x:[0,220,440]}} transition={{repeat:Infinity,duration:2.5}}><Network size={14}/></motion.div></div><div className="packet-node">Receiver</div></div></Panel><Panel title="Selected communication"><h2>{comms[step].name}</h2><p><code>{comms[step].path}</code></p><div className="notice"><ShieldCheck size={16}/>{comms[step].status}</div></Panel></div>
}

function ResilienceLab() {
  const [circuit,setCircuit]=useState<'CLOSED'|'OPEN'|'HALF_OPEN'>('CLOSED')
  return <div className="two-col"><Panel title="Calculation → Reconciliation"><div className="retry-grid"><Metric value="3" label="Maximum attempts"/><Metric value="300ms" label="Retry delay"/><Metric value="15s" label="Open circuit"/><Metric value="408/429/5xx" label="Retryable"/></div></Panel><Panel title="Circuit breaker"><div className="choice-row"><button className="choice" onClick={()=>setCircuit('CLOSED')}>CLOSED</button><button className="choice" onClick={()=>setCircuit('OPEN')}>OPEN</button><button className="choice" onClick={()=>setCircuit('HALF_OPEN')}>HALF_OPEN</button></div><div className={circuit==='CLOSED'?'decision authorized':'decision denied'}>{circuit==='CLOSED'?<CheckCircle2/>:<XCircle/>}<h2>{circuit}</h2></div></Panel></div>
}

function SwaggerLab({loggedIn}:{loggedIn:boolean}) {
  const [service,setService]=useState('Identity')
  const [definition,setDefinition]=useState('GET /api/profile')
  const [result,setResult]=useState<{status:number;code:string}|null>(null)
  const execute=()=>{if(!loggedIn){setResult({status:401,code:'AUTHENTICATION_REQUIRED'});return}setResult({status:200,code:'OPERATION_COMPLETED'})}
  return <div className="swagger-layout"><aside className="swagger-nav"><h3>Service definitions</h3>{Object.entries(serviceOperations).map(([name,count])=><button key={name} className={service===name?'swagger-service active':'swagger-service'} onClick={()=>setService(name)}><b>{name}</b><span>{count}</span></button>)}</aside><section className="swagger-main"><div className="swagger-definition"><select value={definition} onChange={e=>setDefinition(e.target.value)}><option>GET /api/profile</option><option>GET /api/banks</option><option>POST /api/source-systems</option><option>GET /api/calculations/dependencies</option><option>POST /api/reports/generate</option><option>POST /api/notifications/send</option></select><button className="primary" onClick={execute}>Execute</button></div><pre>{`Authorization: Bearer <fictional-access-token>\nX-Correlation-Id: simulation-correlation-id`}</pre>{result&&<div className={result.status===200?'swagger-result success':'swagger-result error'}><b>HTTP {result.status}</b><code>{result.code}</code></div>}</section></div>
}

function TestingLab() {
  const modules=[['Eureka',5],['Gateway',24],['Identity',373],['Configuration',284],['Ingestion',338],['Calculation',309],['Reconciliation',373],['Reporting',402],['Notification',306]]
  return <div className="two-col"><Panel title="Latest module test totals" className="wide"><div className="test-bars">{modules.map(([name,count])=><div key={String(name)}><span>{name}</span><div><i style={{width:`${Number(count)/402*100}%`}}/></div><b>{count}</b></div>)}</div></Panel><Panel title="JaCoCo coverage"><div className="coverage-grid"><div><strong>44.31%</strong><span>Lines</span><i style={{width:'44.31%'}}/></div><div><strong>28.00%</strong><span>Branches</span><i style={{width:'28%'}}/></div><div><strong>34.49%</strong><span>Instructions</span><i style={{width:'34.49%'}}/></div></div><div className="notice"><AlertTriangle size={16}/>Required targets are not met: 95% line, 90% branch.</div></Panel><Panel title="Test result" className="wide"><div className="metric-grid"><Metric value="2,414" label="Passed"/><Metric value="0" label="Failures"/><Metric value="0" label="Errors"/><Metric value="0" label="Skipped"/><Metric value="100%" label="Success ratio"/></div></Panel></div>
}

function MissionLab({mode,stage,advance}:{mode:Mode;stage:number;advance:()=>void}) {
  const stages=['Infrastructure','Login','Banks/Roles','Configuration','Source/Feed','CSV upload','DQ','Reconciliation','Calculation','Report','Risk','Finance','Compliance','Management','Submission','Independent review','Audit']
  return <div className="two-col"><Panel title="End-to-end banking mission" className="wide"><div className="mission-map">{stages.map((s,i)=><div className={i<stage?'mission-node done':i===stage?'mission-node active':'mission-node'} key={s}><span>{i+1}</span><b>{s}</b></div>)}</div></Panel><Panel title="Mission control" className="wide"><button className="primary" onClick={advance}>{mode==='current'?'Advance only until next provider blocker':'Advance complete fictional mission'}</button><div className="notice">{mode==='current'?'Current mode stops at UNVERIFIED, BLOCKED or NOT_CONFIGURED.':'Learning mode uses clearly simulated approved providers and synthetic financial records.'}</div></Panel></div>
}

function DebugLab() {
  const missions=[
    ['Swagger JWT missing','Missing SecurityRequirement','Observe corrected bearer header'],
    ['Ingestion path binding','Implicit id parameter mismatch','Use explicit {sourceSystemId}/{feedId}/{scheduleId}'],
    ['Calculation statistics','PostgreSQL nullable JPA parameter','Use Java or typed query filtering'],
    ['Old executable JAR','Running process holds artifact','Gracefully stop, rebuild, restart'],
    ['Provider unavailable','Malware/matching/evidence missing','Preserve fail-closed BLOCKED state'],
  ]
  const [selected,setSelected]=useState(0)
  return <div className="two-col"><Panel title="Debugging missions"><div className="debug-list">{missions.map((m,i)=><button key={m[0]} className={selected===i?'active':''} onClick={()=>setSelected(i)}><b>{m[0]}</b><span>{m[1]}</span></button>)}</div></Panel><Panel title="Diagnosis"><h2>{missions[selected][0]}</h2><div className="notice"><AlertTriangle size={16}/>{missions[selected][1]}</div><h3>Correction</h3><p>{missions[selected][2]}</p></Panel></div>
}

function GenericLab({active}:{active:string}) {
  const copy:{[key:string]:{title:string;items:string[]}}={
    stack:{title:'Technology stack',items:['Java 17 compilation','Spring Boot 4.0.1','Spring Cloud 2025.1.0','Spring Cloud Gateway WebFlux','Eureka','Spring Security','JJWT 0.13.0 / HS256','HMAC-SHA256','Spring Data JPA','Hibernate','PostgreSQL','OpenFeign','Resilience4j','MapStruct','Springdoc / Swagger','JaCoCo','PowerShell']},
    startup:{title:'Startup sequence',items:['Load private environment','Validate required variables','Start Eureka','Start Identity','Start business services','Initialize JDBC/Hikari','Hibernate validate','Register with Eureka','Readiness UP','Start Gateway last']},
    build:{title:'Maven lifecycle',items:['validate','compile','test','package','verify','install','deploy','MapStruct annotation processing','JaCoCo instrumentation','Spring Boot executable JAR repackage']},
    spring:{title:'Spring Boot layers',items:['Filter','Controller','DTO','Jakarta Validation','Service interface','Service implementation','Mapper','Entity','Repository','JPA','JDBC','PostgreSQL']},
    dto:{title:'Object transformation',items:['Request DTO','Canonical constructor','Validation annotation','Entity','MapStruct mapper','Generated implementation','Response DTO','Sensitive-field exclusion']},
    logging:{title:'Logging and Actuator',items:['Correlation ID','Trace ID','SLF4J/Logback','Request completion','Exception category','Health','Readiness','Eureka registration']},
    errors:{title:'HTTP error laboratory',items:['400 Bad Request','401 Authentication required','403 Forbidden','404 Resource not found','409 Conflict','422 Domain validation','500 Unexpected failure','503 Service unavailable','BLOCKED remains a domain outcome']},
    devops:{title:'Deployment learning',items:['Git branch/commit','Containerfile','Podman image','Container network','Jenkins checkout','Maven verify','Image build','Registry push','Deployment','The local runtime does not require containers']},
    knowledge:{title:'Project knowledge base',items:['End-to-end flow','250 API operations','83 tables','Two simulation modes','Eleven employees','Two banks','Seven schemas','Provider blockers','Swagger guide','Source-code references']},
  }
  const data=copy[active]
  return <div className="two-col"><Panel title={data.title} className="wide"><div className="knowledge-grid">{data.items.map((item,i)=><div key={item}><span>{i+1}</span><b>{item}</b></div>)}</div></Panel></div>
}

function Timeline({events}:{events:EventItem[]}) {
  return <aside className="timeline"><div className="timeline-head"><div><b>Event timeline</b><span>{events.length} events</span></div><button><Search size={14}/></button></div><div className="timeline-list">{events.map(e=><div className={`timeline-event ${e.category}`} key={e.id}><span className="event-dot"/><time>{e.time}</time><b>{e.title}</b><p>{e.detail}</p></div>)}</div></aside>
}
