#!/usr/bin/env bash
# Starts the pinned Appium server, runs the test suite and stops the server again.
# Extra arguments go to Gradle, for example: ./scripts/run-tests.sh --tests '*LoginTest'
#
# Environment (all optional):
#   APPIUM_URL  use an Appium server that is already running instead of starting one
#   plus everything read by Config.kt: APP_PATH, DEVICE_UDID, AVD_NAME, WAIT_TIMEOUT_SECONDS, FAILURE_DIR
set -euo pipefail

cd "$(dirname "$0")/.."

fail() {
  echo "ERROR: $*" >&2
  exit 1
}

app="${APP_PATH:-apps/my-demo-app.apk}"
[[ -f "${app}" ]] || fail "APK not found at ${app}. Run ./scripts/download-app.sh first."

if [[ -n "${APPIUM_URL:-}" ]]; then
  echo "Using the Appium server at ${APPIUM_URL}"
  exec ./gradlew test "$@"
fi

appium="node_modules/.bin/appium"
[[ -x "${appium}" ]] || fail "Appium is not installed. Run 'npm ci' first."
[[ -n "${ANDROID_HOME:-}" ]] || fail "ANDROID_HOME is not set. Appium needs it to find adb and the build tools."

port=4723
status_url="http://127.0.0.1:${port}/status"
is_up() {
  curl --silent --fail --output /dev/null "${status_url}"
}

is_up && fail "An Appium server already answers on port ${port}. Stop it, or set APPIUM_URL to use it."

# A global APPIUM_HOME would make Appium look for drivers there and miss the one in node_modules.
unset APPIUM_HOME

mkdir -p build
log="build/appium.log"
"${appium}" --port "${port}" --log "${log}" --log-level info >/dev/null 2>&1 &
appium_pid=$!
trap 'kill "${appium_pid}" 2>/dev/null || true; wait "${appium_pid}" 2>/dev/null || true' EXIT

# Wait until the server answers, for at most 60 seconds; stop at once when it has exited.
for _ in $(seq 60); do
  is_up && break
  kill -0 "${appium_pid}" 2>/dev/null || fail "Appium exited during startup. See ${log}."
  sleep 1
done
is_up || fail "Appium did not answer within 60 seconds. See ${log}."
echo "Appium is up (log: ${log})"

./gradlew test "$@"
