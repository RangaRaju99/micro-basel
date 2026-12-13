# BaselTrack Universe

Frontend-only interactive simulation of the BaselTrack microservices architecture.

## Start

```powershell
cd baseltrack-simulator
npm install
npm run dev
```

Open the Vite URL printed in the terminal, normally `http://localhost:5173`.

## Build

```powershell
npm run build
```

## Test

```powershell
npm test
```

## Simulation modes

- **Current implementation**: reflects verified and fail-closed backend behavior.
- **Learning mode**: uses clearly marked fictional data and hypothetical provider success.

The simulator stores all state in browser memory. It does not connect to PostgreSQL, Eureka,
Swagger, the real backend, or any external provider.

The Database Initialization lab reflects the current remote JDBC bootstrap workflow: it shows
the five `.env` connection settings, derived JDBC URL, internal proposal check, dry-run, and
interactive apply safeguards. Current Implementation mode explicitly blocks remote provisioning
because the reviewed proposal is local-only. Learning mode's target and approval are fictional;
no `.env` file is read and no database operation is performed.
