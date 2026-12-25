#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f .env ]]; then
  (umask 077; printf 'INTERNAL_KEY=%s\n' "$(openssl rand -hex 32)" > .env)
fi
docker compose up -d --build
echo 'Open http://localhost:8080 after services start.'
