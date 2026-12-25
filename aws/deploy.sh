#!/usr/bin/env bash
set -euo pipefail
cd /opt/pulsehealth
REGISTRY="$1"; TAG="$2"
[[ "$REGISTRY" =~ ^[0-9]{12}\.dkr\.ecr\.[a-z0-9-]+\.amazonaws\.com$ && "$TAG" =~ ^[0-9a-f]{40}$ ]]
REGION=$(echo "$REGISTRY" | cut -d. -f4)
export REGISTRY TAG
aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REGISTRY"
docker compose -f compose.aws.yml pull
docker compose -f compose.aws.yml up -d --remove-orphans
for i in $(seq 1 60); do
  if curl -fsS http://127.0.0.1:8080/api/patients >/dev/null; then exit 0; fi
  sleep 3
done
exit 1
