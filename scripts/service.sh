#!/usr/bin/env bash
# Shared build/run/stop/status for one Spring Boot module.
# Each module wraps this with app_build.sh, app_run.sh, app_start.sh, app_stop.sh, and app_status.sh.
set -euo pipefail

ACTION="${1:?action required: build, run, start, stop, or status}"
MODULE_DIR="${2:?module directory required}"
APP_NAME="${APP_NAME:?APP_NAME is required}"
APP_PORT="${APP_PORT:?APP_PORT is required}"

PID_FILE="$MODULE_DIR/.app.pid"
LOG_DIR="$MODULE_DIR/logs"
LOG_FILE="$LOG_DIR/app.log"

ensure_java() {
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
    export PATH="${JAVA_HOME}/bin:${PATH}"
    return
  fi
  local candidate
  for candidate in \
    /Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home \
    /Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
  do
    if [[ -x "${candidate}/bin/java" ]]; then
      export JAVA_HOME="$candidate"
      export PATH="${JAVA_HOME}/bin:${PATH}"
      return
    fi
  done
  echo "Java 21 was not found. Set JAVA_HOME to a JDK 21 home." >&2
  exit 1
}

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
  pids="$(lsof -ti tcp:"$APP_PORT" || true)"
  if [[ -n "$pids" ]]; then
    # shellcheck disable=SC2086
    kill $pids 2>/dev/null || true
    sleep 1
    pids="$(lsof -ti tcp:"$APP_PORT" || true)"
    if [[ -n "$pids" ]]; then
      # shellcheck disable=SC2086
      kill -9 $pids 2>/dev/null || true
    fi
  fi
}

launch_app() {
  mkdir -p "$LOG_DIR"
  if is_running; then
    echo "$APP_NAME already running (pid $(cat "$PID_FILE")) on port $APP_PORT"
    exit 0
  fi
  local profile="${APP_PROFILE:-local-postgres}"
  cd "$MODULE_DIR"
  nohup mvn spring-boot:run -Dspring-boot.run.profiles="$profile" >>"$LOG_FILE" 2>&1 &
  echo $! >"$PID_FILE"
  echo "$APP_NAME starting (pid $(cat "$PID_FILE")) profile=$profile port=$APP_PORT log=$LOG_FILE"
}

case "$ACTION" in
  build)
    ensure_java
    cd "$MODULE_DIR"
    mvn clean install
    ;;
  run|start)
    ensure_java
    cd "$MODULE_DIR"
    mvn clean install -DskipTests
    launch_app
    ;;
  stop)
    if is_running; then
      pid="$(cat "$PID_FILE")"
      kill "$pid" 2>/dev/null || true
      sleep 1
      if kill -0 "$pid" 2>/dev/null; then
        kill -9 "$pid" 2>/dev/null || true
      fi
    fi
    stop_port_listeners
    rm -f "$PID_FILE"
    echo "$APP_NAME stopped"
    ;;
  status)
    if is_running; then
      echo "$APP_NAME running (pid $(cat "$PID_FILE")) port $APP_PORT"
    else
      echo "$APP_NAME stopped"
    fi
    if command -v curl >/dev/null 2>&1; then
      if curl -fsS "http://localhost:${APP_PORT}/actuator/health"; then
        echo
      else
        echo "health: down"
      fi
    fi
    ;;
  *)
    echo "Unknown action: $ACTION" >&2
    exit 1
    ;;
esac
