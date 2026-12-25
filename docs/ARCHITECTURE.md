# Architecture and design rationale

```mermaid
flowchart LR
  U[Team browser / synthetic wearable] --> G[NGINX dashboard gateway]
  G --> P[Patient service]
  G --> T[Telemetry service]
  G --> H[History read API]
  G --> A[Alert read API]
  G --> N[Notification read API]
  T --> P
  T -->|durable outbox HTTP| A
  T -->|durable outbox HTTP| H
  A -->|durable outbox HTTP| N
  P --> PD[(Patient DB)]
  T --> TD[(Telemetry DB)]
  H --> HD[(History DB)]
  A --> AD[(Alert DB)]
  N --> ND[(Notification DB)]
  H --> X[Explicit archive script]
  X --> S[S3 / Glacier lifecycle]
```

## Infrastructure diagram (demo deployment)
```mermaid
flowchart LR
  GH[Private GitHub repo] --> CI[Actions: tests OWASP Trivy]
  CI -->|OIDC assumed role| ECR[Six private ECR repositories]
  CI -->|SSM Run Command| EC[EC2 Docker Compose host]
  ECR -->|instance IAM pull| EC
  U[Authorized team] -->|SSM port forwarding| EC
  EC --> S3[Private archive bucket]
  EC --> EBS[(Encrypted EBS persistent volumes)]
```
The network boundary is a VPC security group with no inbound dashboard port. SSM and ECR require outbound connectivity. All service-to-service requests carry a shared key. No public patient API. For production: separate ECS services across AZs, private RDS PostgreSQL, IAM per service, authenticated HTTPS gateway, SQS queues and DLQs, KMS and Secrets Manager, CloudWatch logs and metrics. These are proposed enhancements, not implemented infrastructure.

## Design targets and evaluation
Wearable simulator emits every 3s while dashboard tab is open. Telemetry validates fields, checks patient existence, stores the event then dispatches separately to history and alerts. A stable event ID prevents duplicate inserts. Alert-to-notification delivery has its own durable retry flag. A failed HTTP call is retried on future scheduler runs; there is no DLQ or bounded exponential backoff yet. Measure alert-visible latency from ingest request start to alert observation; run repeated samples and record p50/p95/p99, compare p95 against a 1s educational goal. A single smoke-test reading cannot establish SLA. No clinical interpretation is implied.
Hot data stays in service database. History export supports bounded closed time windows; successful export retains original rows. S3 lifecycle transitions eligible objects at 30 days and expires at 2557 days from upload (approx. 7 years; not a legal retention guarantee). Small objects may not transition by default; use the explicit CLI transition option in AWS guide. No automatic hot deletion, no legal hold or immutable retention. Proposed RPO 24h, RTO 60m for demonstration with daily EBS snapshots and restore rehearsal; single host is a failure domain. Do not report targets as measured results.
Observability: actuator health/metrics in each container, Docker logs, CI logs, SSM command status, optional CloudWatch agent for CPU/disk/log collection. Capture latency and failed delivery backlog as future metrics. FinOps: use a single appropriately sized temporary instance, ECR lifecycle retention, budgets, stop when not needed; storage and other resources may still incur costs. Confirm actual costs in AWS.
