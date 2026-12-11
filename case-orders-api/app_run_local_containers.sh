#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export APP_NAME="case-orders-api"
export APP_PORT="8082"
export APP_PROFILE="local-postgres"
exec "$DIR/../scripts/service.sh" run "$DIR"
