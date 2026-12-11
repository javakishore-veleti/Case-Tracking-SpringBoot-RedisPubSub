#!/usr/bin/env bash
# Starts middleware APIs, waits until each health check is up, then starts portals.
# Stop shuts portals down first, then the APIs. Status reports both.
set -euo pipefail

ACTION="${1:?usage: middleware-portals-all.sh start|stop|status}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

case "$ACTION" in
  start|stop|status) ;;
  *)
    echo "usage: middleware-portals-all.sh start|stop|status" >&2
    exit 1
    ;;
esac

wait_for_url() {
  local url="$1"
  local label="$2"
  local attempt
  for attempt in $(seq 1 60); do
    if curl -fsS -o /dev/null "$url"; then
      echo "$label is up"
      return 0
    fi
    sleep 2
  done
  echo "$label did not become ready: $url" >&2
  return 1
}

wait_for_apis() {
  local name port
  local services=(
    case-quals-api
    case-orders-api
    case-orders-fulfillment-api
  )
  for name in "${services[@]}"; do
    port="$(sed -n 's/^export APP_PORT="\(.*\)"/\1/p' "$ROOT/$name/app_run.sh")"
    if [[ -z "$port" ]]; then
      echo "APP_PORT was not found for $name" >&2
      return 1
    fi
    wait_for_url "http://127.0.0.1:${port}/actuator/health" "$name"
  done
}

wait_for_portals() {
  local name port
  local portals=(
    case_tracking_admin
  )
  for name in "${portals[@]}"; do
    port="$(sed -n 's/^export PORTAL_PORT="\(.*\)"/\1/p' "$ROOT/Portals/$name/portal_start.sh")"
    if [[ -z "$port" ]]; then
      echo "PORTAL_PORT was not found for $name" >&2
      return 1
    fi
    wait_for_url "http://127.0.0.1:${port}/" "$name"
  done
}

case "$ACTION" in
  start)
    echo "== middleware apis =="
    bash "$ROOT/scripts/apis-all.sh" start
    echo
    echo "== waiting for middleware apis =="
    wait_for_apis
    echo
    echo "== portals =="
    bash "$ROOT/scripts/portals-all.sh" start
    echo
    echo "== waiting for portals =="
    wait_for_portals
    ;;
  stop)
    echo "== portals =="
    bash "$ROOT/scripts/portals-all.sh" stop
    echo
    echo "== middleware apis =="
    bash "$ROOT/scripts/apis-all.sh" stop
    ;;
  status)
    echo "== middleware apis =="
    bash "$ROOT/scripts/apis-all.sh" status
    echo "== portals =="
    bash "$ROOT/scripts/portals-all.sh" status
    ;;
esac
