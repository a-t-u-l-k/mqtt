#!/usr/bin/env bash
set -euo pipefail

BROKER_HOST="127.0.0.1"
BROKER_PORT="1883"
SERVICE_NAME="mosquitto"
CONFIG_DIR="${HOME}/.config/mosquitto-local"
CONFIG_FILE="${CONFIG_DIR}/mosquitto.conf"
CONFIG_EXAMPLE="/opt/homebrew/etc/mosquitto/mosquitto.conf.example"
RUNTIME_DIR="${HOME}/.local/share/mosquitto-local"
LOCAL_RUN_PID_FILE="/tmp/mosquitto-local.pid"

usage() {
  cat <<USAGE
Usage: $(basename "$0") [install|start|stop|restart|status|logs]

Commands:
  install   Install mosquitto via Homebrew (if missing)
  config    Ensure user-local mosquitto.conf exists for local non-TLS use
  start     Start mosquitto as a Homebrew service and verify port ${BROKER_PORT}
  run-local Run mosquitto in background without brew services (fallback mode)
  stop-local Stop local background mosquitto started by run-local
  stop      Stop mosquitto Homebrew service
  restart   Restart mosquitto Homebrew service
  status    Show service status + listening port check
  logs      Tail Homebrew service logs (if available)
USAGE
}

require_brew() {
  if ! command -v brew >/dev/null 2>&1; then
    echo "Error: Homebrew is required. Install from https://brew.sh" >&2
    exit 1
  fi
}

install_mqtt() {
  require_brew
  if brew list --formula | grep -qx "${SERVICE_NAME}"; then
    echo "${SERVICE_NAME} already installed."
  else
    echo "Installing ${SERVICE_NAME}..."
    brew install "${SERVICE_NAME}"
  fi
}

ensure_config() {
  mkdir -p "${CONFIG_DIR}" "${RUNTIME_DIR}"

  # Use a minimal local-safe config in user-writable paths.
  cat > "${CONFIG_FILE}" <<EOF_CFG
listener ${BROKER_PORT} ${BROKER_HOST}
socket_domain ipv4
allow_anonymous true
persistence true
persistence_location ${RUNTIME_DIR}/
log_dest stdout
EOF_CFG
}

start_mqtt() {
  require_brew
  install_mqtt
  ensure_config
  echo "Starting ${SERVICE_NAME} service..."
  if ! brew services start "${SERVICE_NAME}" >/dev/null; then
    echo "brew services start failed. Attempting fallback run-local mode..."
    run_local_mqtt
    return 0
  fi

  echo "Waiting for ${BROKER_HOST}:${BROKER_PORT} ..."
  for _ in {1..20}; do
    if nc -z "${BROKER_HOST}" "${BROKER_PORT}" >/dev/null 2>&1; then
      echo "${SERVICE_NAME} is up at tcp://${BROKER_HOST}:${BROKER_PORT}"
      return 0
    fi
    sleep 1
  done

  echo "Service mode did not open port ${BROKER_PORT}. Falling back to run-local mode..."
  run_local_mqtt
}

run_local_mqtt() {
  install_mqtt
  ensure_config

  if nc -z "${BROKER_HOST}" "${BROKER_PORT}" >/dev/null 2>&1; then
    echo "mosquitto already listening at tcp://${BROKER_HOST}:${BROKER_PORT}"
    return 0
  fi

  echo "Starting mosquitto in local background mode..."
  /opt/homebrew/opt/mosquitto/sbin/mosquitto -c "${CONFIG_FILE}" -d

  for _ in {1..20}; do
    if nc -z "${BROKER_HOST}" "${BROKER_PORT}" >/dev/null 2>&1; then
      # best-effort PID capture
      pgrep -x mosquitto | head -n 1 > "${LOCAL_RUN_PID_FILE}" || true
      echo "Local mosquitto is up at tcp://${BROKER_HOST}:${BROKER_PORT}"
      return 0
    fi
    sleep 1
  done

  echo "Failed to start local mosquitto process." >&2
  exit 1
}

stop_local_mqtt() {
  if [[ -f "${LOCAL_RUN_PID_FILE}" ]]; then
    pid="$(cat "${LOCAL_RUN_PID_FILE}" || true)"
    if [[ -n "${pid}" ]] && kill -0 "${pid}" >/dev/null 2>&1; then
      kill "${pid}" || true
    fi
    rm -f "${LOCAL_RUN_PID_FILE}"
  fi
  pkill -x mosquitto >/dev/null 2>&1 || true
  echo "Stopped local mosquitto (if running)."
}

stop_mqtt() {
  require_brew
  echo "Stopping ${SERVICE_NAME} service..."
  brew services stop "${SERVICE_NAME}" >/dev/null || true
  echo "Stopped."
}

status_mqtt() {
  require_brew
  echo "Homebrew service status:"
  brew services list | awk 'NR==1 || $1=="mosquitto" {print}'
  echo
  echo "Port check (${BROKER_HOST}:${BROKER_PORT}):"
  if nc -z "${BROKER_HOST}" "${BROKER_PORT}" >/dev/null 2>&1; then
    echo "OPEN"
  else
    echo "CLOSED"
  fi
}

logs_mqtt() {
  # Typical Homebrew service log locations on macOS
  LOG1="$HOME/Library/Logs/Homebrew/${SERVICE_NAME}.log"
  LOG2="$HOME/Library/Logs/Homebrew/${SERVICE_NAME}.out"

  if [[ -f "$LOG1" ]]; then
    tail -f "$LOG1"
  elif [[ -f "$LOG2" ]]; then
    tail -f "$LOG2"
  else
    echo "No Homebrew log file found for ${SERVICE_NAME}."
    echo "Try: brew services list"
  fi
}

cmd="${1:-start}"
case "$cmd" in
  install) install_mqtt ;;
  config) install_mqtt; ensure_config; echo "Config ready at ${CONFIG_FILE}" ;;
  start) start_mqtt ;;
  run-local) run_local_mqtt ;;
  stop-local) stop_local_mqtt ;;
  stop) stop_mqtt ;;
  restart) stop_mqtt; start_mqtt ;;
  status) status_mqtt ;;
  logs) logs_mqtt ;;
  -h|--help|help) usage ;;
  *)
    echo "Unknown command: $cmd" >&2
    usage
    exit 1
    ;;
esac
