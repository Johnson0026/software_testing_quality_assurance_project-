#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PLANS_DIR="$SCRIPT_DIR/plans"
RESULTS_DIR="$SCRIPT_DIR/results"
HTML_DIR="$RESULTS_DIR/html-reports"

HOST="${HOST:-127.0.0.1}"
PORT="${PORT:-9400}"
PROTOCOL="${PROTOCOL:-http}"
SERVER_PID=""

cleanup() {
  if [[ -n "$SERVER_PID" ]] && kill -0 "$SERVER_PID" 2>/dev/null; then
    echo "=== Stopping temporary local WordPress Playground server (PID: $SERVER_PID) ==="
    kill "$SERVER_PID" 2>/dev/null || true
    wait "$SERVER_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT

mkdir -p "$RESULTS_DIR" "$HTML_DIR"

# Auto-start local WordPress Playground server if targeting localhost and port is not listening
if [[ "$HOST" == "127.0.0.1" || "$HOST" == "localhost" ]]; then
  if [[ "$(curl -sL -o /dev/null -w "%{http_code}" "${PROTOCOL}://${HOST}:${PORT}/wp-login.php" || true)" != "200" ]]; then
    echo "=== Local WordPress Playground not running on ${HOST}:${PORT}. Starting @wp-playground/cli... ==="
    npx --yes @wp-playground/cli@3.1.68 server --port="$PORT" > "$RESULTS_DIR/playground_server.log" 2>&1 &
    SERVER_PID=$!

    echo -n "Waiting for WordPress Playground server on ${HOST}:${PORT}"
    for i in $(seq 1 60); do
      if [[ "$(curl -sL -o /dev/null -w "%{http_code}" "${PROTOCOL}://${HOST}:${PORT}/wp-login.php" || true)" == "200" ]]; then
        echo " -> Ready!"
        break
      fi
      if ! kill -0 "$SERVER_PID" 2>/dev/null; then
        echo ""
        echo "ERROR: Local WordPress Playground server exited unexpectedly. Check $RESULTS_DIR/playground_server.log"
        exit 1
      fi
      echo -n "."
      sleep 2
    done

    if [[ "$(curl -sL -o /dev/null -w "%{http_code}" "${PROTOCOL}://${HOST}:${PORT}/wp-login.php" || true)" != "200" ]]; then
      echo ""
      echo "ERROR: Timed out waiting for ${PROTOCOL}://${HOST}:${PORT}/wp-login.php to return HTTP 200"
      exit 1
    fi
  else
    echo "=== Detected running server at ${PROTOCOL}://${HOST}:${PORT}/ ==="
  fi
fi

run_plan() {
  local name="$1"
  local jmx="$2"
  local jtl="$RESULTS_DIR/${name}_results.jtl"
  local report_out="$HTML_DIR/${name}"

  rm -rf "$jtl" "$report_out"
  echo "=== Running JMeter Scenario: $name ($PROTOCOL://$HOST:$PORT) ==="
  jmeter -n \
    -t "$PLANS_DIR/$jmx" \
    -JPROTOCOL="$PROTOCOL" \
    -JHOST="$HOST" \
    -JPORT="$PORT" \
    -l "$jtl" \
    -e -o "$report_out"
  echo "=== Completed $name -> JTL: $jtl | HTML Dashboard: $report_out/index.html ==="
}

run_plan "normal_load" "01_normal_load_test.jmx"
run_plan "stress_test" "02_stress_test.jmx"
run_plan "spike_test"  "03_spike_test.jmx"
