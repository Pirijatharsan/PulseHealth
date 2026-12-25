# Team handover and submission checklist

Each member should take their allocated folder, run its tests, inspect controller, database schema, security filter and Dockerfile, explain the endpoints and implement a meaningful improvement or additional tests. Work in one group repo, one branch per member. Suggested tasks: patient duplicate-device rules; telemetry retry/validation tests; alert rule boundary and latency tests; history archive automation/range testing; notification delivery tests and dashboard usability. Member 4 ownership is only a suggestion.

## API contract
| Method | Path | Body / response |
|---|---|---|
| POST | /api/patients | name, deviceId; returns id |
| GET | /api/patients | array |
| GET | /api/patients/{id} | patient |
| POST | /api/telemetry | eventId, patientId, recordedAt ISO UTC, heartRate, oxygenSaturation, temperatureC, systolic, diastolic |
| GET | /api/telemetry/{patientId} | events |
| GET | /api/history/patients/{id} | events; from, until, limit, offset |
| GET | /api/alerts/{id} | flagged events |
| GET | /api/notifications/{id} | notification inbox |
Internal POST /api/history/events, /api/alerts/events and /api/notifications/events are blocked at gateway.

## Demo sequence
1. Show repository and genuine member commits/PRs.
2. Start local stack or AWS SSM tunnel.
3. Register a synthetic patient and send ordinary sample.
4. Show history then anomaly notification; enable 3-second stream.
5. Show smoke test output and measured latency, including misses.
6. Show successful CI checks, ECR tags, AWS instance and S3 archive after execution.
7. Demonstrate one failure/restart and recovery, measure actual RTO/RPO if possible.
8. Show cost dashboard and explain security/limitations.

## Suggested submission package (confirm LMS mini-project brief)
- Technical PDF report: title, registration numbers, case study, requirements, diagrams, service descriptions, API design, data storage, AWS deployment, IAM, DevSecOps, test results, resilience, FinOps, limitations, references, member contributions.
- Group GitHub repository URL, access granted to assessor as required.
- Source ZIP if LMS asks; omit secrets, build output, .env, patient data.
- Architecture diagrams (Mermaid source in ARCHITECTURE.md; render into PDF).
- Evidence: screenshots of each service, tests, OWASP and Trivy, CI, ECR, running AWS deployment, S3 lifecycle/export, cost and measured demo results.
- Presentation/video only if requested in official brief.
No fabricated evidence. Exact marking rubric/deadline must be checked with coordinator. The previous lab instructions do not automatically apply to this mini-project.
