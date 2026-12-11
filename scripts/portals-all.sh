#!/usr/bin/env bash
# Runs portal_start.sh, portal_stop.sh, or portal_status.sh for every portal.
set -euo pipefail

ACTION="${1:?usage: portals-all.sh start|stop|status}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

case "$ACTION" in
  start|stop|status) ;;
  *)
    echo "usage: portals-all.sh start|stop|status" >&2
    exit 1
    ;;
esac

portals=(
  case_tracking_admin
)

for name in "${portals[@]}"; do
  echo "== ${name} =="
  bash "$ROOT/Portals/$name/portal_${ACTION}.sh"
  echo
done
