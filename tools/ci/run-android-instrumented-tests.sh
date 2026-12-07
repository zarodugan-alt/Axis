#!/usr/bin/env bash
set -uo pipefail

log_file="${RUNNER_TEMP:-/tmp}/cloudvault-instrumented-tests.log"
./gradlew connectedDebugAndroidTest --stacktrace --console=plain 2>&1 | tee "$log_file"
gradle_status=${PIPESTATUS[0]}

if (( gradle_status != 0 )); then
  echo "::group::Emulator crash buffer"
  adb logcat -b crash -d -v threadtime 2>&1 | tail -n 300 || true
  echo "::endgroup::"

  {
    echo "## Instrumented Android test failure"
    echo
    echo '```text'
    grep -E 'FATAL EXCEPTION|Caused by:|Exception|FAILED|FAILURE:|Unable to start|Process: ' "$log_file" | tail -n 100 || tail -n 100 "$log_file"
    echo '```'
  } >> "${GITHUB_STEP_SUMMARY:-/dev/null}"

  grep -E 'FATAL EXCEPTION|Caused by:|FAILED|FAILURE:|Unable to start|Process: ' "$log_file" | tail -n 100 | while IFS= read -r line; do
    echo "::error::$line"
  done
fi

exit "$gradle_status"
