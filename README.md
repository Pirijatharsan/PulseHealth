# PulseHealth — OUSL EEI6369 group mini-project
Healthcare & Life Sciences educational demonstration. Five independent Java 17 / Spring Boot services, plus a lightweight gateway/dashboard. Synthetic data only; no clinical decision support, diagnosis, real patient records or emergency notification.

## Team ownership
| Member | Service directory | Port | Responsibility |
|---|---|---:|---|
| 1 | patient-service | 8081 | Registration and device association |
| 2 | telemetry-service | 8082 | Ingestion, 3-second simulation, durable dispatch |
| 3 | alert-service | 8083 | Synthetic anomaly detection and alert outbox |
| 4 (suggested Dexter) | history-service | 8084 | History, time-range queries, S3 archive |
| 5 | notification-service | 8085 | Notification inbox and dashboard/gateway |
Confirm allocation with the group. Everyone must understand, test, improve and document their own service and honestly record contributions. No fabricated commit history.

## Local run (Windows)
Install Docker Desktop with Linux containers and Python 3. Start Docker Desktop, extract the ZIP, open PowerShell in this directory:
```powershell
powershell -ExecutionPolicy Bypass -File scripts/start.ps1
python scripts/smoke.py
```
Browse http://localhost:8080, register a synthetic patient, send ordinary/anomaly samples, then try the 3-second stream. Stop it after demonstrating. If readiness is delayed, run `docker compose ps` and `docker compose logs --tail=100`. Linux/macOS: `bash scripts/start.sh`. Stop: `docker compose down` (preserves volumes). Do not use `down -v` unless intentionally deleting all demo records.
The service endpoints are not bound to public ports. The gateway is bound only to loopback. The shared internal key is generated locally; do not commit .env. This is not a multi-user identity or real healthcare security system.

## Build a single service
From that service directory, with JDK 17 / Maven installed and INTERNAL_KEY set to a random 32+ character value: `mvn clean test`. To build with security gate: `mvn clean test org.owasp:dependency-check-maven:check package`. Use NVD_API_KEY as an environment variable for the dependency scan. CI also scans all container images with Trivy and fails on critical findings. Do not disable gates to make results appear green. Upgrade affected dependencies and retest instead.

## Group workflow
Create one new private GitHub repository (not the previous lab), add teammates as collaborators, upload this project as the initial baseline, then each member uses their own feature branch, tests and PRs for real contributions. Configure NVD_API_KEY repository secret and review CI outcomes. Keep all secrets out of screenshots. See docs/ARCHITECTURE.md, docs/TEAM_AND_SUBMISSION.md and aws/README.md.

## Verification status
Source and configuration baseline provided; Docker/Maven execution and AWS provisioning must be verified by the team. The smoke script reports observed single-event latency, not a load-test percentile or guarantee. The code implements a persistent HTTP outbox, not a managed message broker. Current implementation uses local persistent H2 databases; PostgreSQL support exists through datasource environment variables. AWS deployment path is EC2 + ECR + SSM, with S3 archive an explicit export step. Production-scale managed architecture is a proposal, not a deployed result.
