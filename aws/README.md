# AWS deployment runbook (team account, not previous lab)

This deployment requires authorized AWS access and may incur charges. Confirm the budget before provisioning; never reuse the previous lab instance or IAM roles without approval. Example region ap-southeast-2. This is an EC2 demonstration, not a highly available production deployment.

1. Create a new private group repository and configure GitHub Actions secret NVD_API_KEY. Create six private ECR repositories (enable scan on push):
```bash
export AWS_DEFAULT_REGION=ap-southeast-2
for svc in patient-service telemetry-service alert-service history-service notification-service gateway; do
 aws ecr create-repository --repository-name pulsehealth-$svc --image-scanning-configuration scanOnPush=true
done
```
2. Establish GitHub OIDC provider token.actions.githubusercontent.com with sts.amazonaws.com audience. Create a new role restricted to the exact repository and main subject (verify actual GitHub OIDC subject including repository IDs if applicable). Grant ECR GetAuthorizationToken on *, ECR layer upload and PutImage on six repositories only, and SSM SendCommand restricted to the chosen instance and AWS-RunShellScript document, plus GetCommandInvocation. Do not store AWS access keys in GitHub. Pin all workflow action refs to verified full SHAs before final security gate.
3. Launch a new Linux EC2 instance with encrypted EBS, preferably at least 4–8 GB memory for five JVMs plus Docker. Cost varies. Attach instance profile granting AmazonSSMManagedInstanceCore and ECR read-only limited to six repositories (authorization token requires *). Use no inbound security-group rules; outbound HTTPS access for SSM/ECR. Ensure SSM agent connected; install Docker Engine, Compose v2 and AWS CLI, enable Docker. Confirm `docker compose version`.
4. Copy aws/deploy.sh and aws/compose.aws.yml into /opt/pulsehealth using an authorized route, chmod deploy.sh executable, and create a root-owned .env file:
```bash
sudo install -d -m 700 /opt/pulsehealth
sudo sh -c 'umask 077; printf "INTERNAL_KEY=%s\n" "$(openssl rand -hex 32)" > /opt/pulsehealth/.env'
```
Use Secrets Manager to store the generated key and retrieve it into this file where policy requires managed secrets. This baseline uses a protected host file, not automated Secrets Manager retrieval.
5. GitHub repository Settings > Secrets and variables > Actions > Variables: AWS_ROLE_ARN, AWS_REGION, ECR_REGISTRY (account.dkr.ecr.region.amazonaws.com with no path), EC2_INSTANCE_ID. Run Actions > PulseHealth DevSecOps > Run workflow on main with publish=true. The workflow runs dependency gate before packaging, scans images, pushes only scanned images and runs SSM deploy after all image jobs succeed. SSM waiter may time out during a slow pull; check command status before rerun.
6. Install AWS Session Manager plugin on your workstation, configure AWS CLI, then tunnel:
```bash
aws ssm start-session --target YOUR_INSTANCE_ID --document-name AWS-StartPortForwardingSession --parameters '{"portNumber":["8080"],"localPortNumber":["8080"]}'
```
Open http://localhost:8080 and run scripts/smoke.py. No public exposure. This demo uses persistent H2 on EBS. To switch to RDS PostgreSQL, create isolated databases/users, require TLS, allow port 5432 only from app SG, configure DB_URL/DB_USER/DB_PASSWORD individually in compose via secure injection; do not share one schema between services.
7. For archive, create a dedicated private S3 bucket with public access blocked, default encryption, and budget approval. Set lifecycle:
```bash
aws s3api put-bucket-lifecycle-configuration --bucket YOUR_BUCKET --lifecycle-configuration file://aws/s3-lifecycle.json --transition-default-minimum-object-size varies_by_storage_class
python scripts/archive.py --patient YOUR_SYNTHETIC_UUID --from 2026-01-01T00:00:00Z --until 2027-01-01T00:00:00Z --bucket YOUR_BUCKET
```
Grant archive writer only s3:PutObject for the history prefix. Verify upload and lifecycle separately. The archive script runs manually via the tunnel; recurring export, restore and retention enforcement are stretch tasks.
8. Capture actual evidence, monitor costs, stop unused resources after assessor requirements are met. Do not delete shared infrastructure or evidence without group approval.

Official references:
- https://docs.spring.io/spring-boot/4.0/system-requirements.html
- https://docs.aws.amazon.com/systems-manager/latest/userguide/session-manager-working-with-sessions-start.html
- https://docs.aws.amazon.com/AmazonS3/latest/userguide/lifecycle-transition-general-considerations.html
- https://docs.aws.amazon.com/AmazonECR/latest/userguide/security-iam.html
