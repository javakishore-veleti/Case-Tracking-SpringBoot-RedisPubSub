#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export PORTAL_NAME="case_tracking_admin"
export PORTAL_PORT="4200"
exec "$DIR/../../scripts/portal.sh" status "$DIR"
