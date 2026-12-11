#!/usr/bin/env bash
# Runs app_build.sh, app_start.sh, app_stop.sh, or app_status.sh in every API module.
set -euo pipefail

ACTION="${1:?usage: apis-all.sh build|start|stop|status}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

case "$ACTION" in
  build|start|stop|status) ;;
  *)
    echo "usage: apis-all.sh build|start|stop|status" >&2
    exit 1
    ;;
esac

services=(
  case-quals-api
  case-orders-api
  case-orders-fulfillment-api
)

for name in "${services[@]}"; do
  echo "== ${name} =="
  bash "$ROOT/$name/app_${ACTION}.sh"
  echo
done
