#!/usr/bin/env bash
# Shared start/stop/status for one Angular portal.
set -euo pipefail

ACTION="${1:?action required: start, stop, or status}"
PORTAL_DIR="${2:?portal directory required}"
PORTAL_NAME="${PORTAL_NAME:?PORTAL_NAME is required}"
PORTAL_PORT="${PORTAL_PORT:?PORTAL_PORT is required}"

PID_FILE="$PORTAL_DIR/.portal.pid"
LOG_DIR="$PORTAL_DIR/logs"
LOG_FILE="$LOG_DIR/portal.log"

is_running() {
  [[ -f "$PID_FILE" ]] || return 1
  local pid
  pid="$(cat "$PID_FILE")"
  [[ -n "$pid" ]] && kill -0 "$pid" 2>/dev/null
}

stop_port_listeners() {
  if ! command -v lsof >/dev/null 2>&1; then
    return
  fi
  local pids
  pids="$(lsof -ti tcp:"$PORTAL_PORT" || true)"
  if [[ -n "$pids" ]]; then
    # shellcheck disable=SC2086
    kill $pids 2>/dev/null || true
    sleep 1
    pids="$(lsof -ti tcp:"$PORTAL_PORT" || true)"
    if [[ -n "$pids" ]]; then
      # shellcheck disable=SC2086
      kill -9 $pids 2>/dev/null || true
    fi
  fi
}

case "$ACTION" in
  start)
    if is_running; then
      echo "$PORTAL_NAME already running (pid $(cat "$PID_FILE")) on port $PORTAL_PORT"
      exit 0
    fi
    if [[ ! -d "$PORTAL_DIR/node_modules" ]]; then
      npm install --prefix "$PORTAL_DIR"
    fi
    mkdir -p "$LOG_DIR"
    cd "$PORTAL_DIR"
    nohup npm start -- --host 127.0.0.1 --port "$PORTAL_PORT" >>"$LOG_FILE" 2>&1 &
    echo $! >"$PID_FILE"
    echo "$PORTAL_NAME starting (pid $(cat "$PID_FILE")) port=$PORTAL_PORT log=$LOG_FILE"
    ;;
  stop)
    if is_running; then
      pid="$(cat "$PID_FILE")"
      pkill -P "$pid" 2>/dev/null || true
      kill "$pid" 2>/dev/null || true
      sleep 1
      if kill -0 "$pid" 2>/dev/null; then
        kill -9 "$pid" 2>/dev/null || true
      fi
    fi
    stop_port_listeners
    rm -f "$PID_FILE"
    echo "$PORTAL_NAME stopped"
    ;;
  status)
    if is_running; then
      echo "$PORTAL_NAME running (pid $(cat "$PID_FILE")) port $PORTAL_PORT"
    else
      echo "$PORTAL_NAME stopped"
    fi
    if command -v curl >/dev/null 2>&1; then
      if curl -fsS -o /dev/null "http://127.0.0.1:${PORTAL_PORT}/"; then
        echo "http: up"
      else
        echo "http: down"
      fi
    fi
    ;;
  *)
    echo "Unknown action: $ACTION" >&2
    exit 1
    ;;
esac
