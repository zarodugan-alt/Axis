#!/usr/bin/env bash
set -uo pipefail

log_file="${RUNNER_TEMP:-/tmp}/cloudvault-instrumented-tests.log"
crash_file="${RUNNER_TEMP:-/tmp}/cloudvault-logcat-crash.txt"
details_file="${RUNNER_TEMP:-/tmp}/cloudvault-failure-details.txt"

./gradlew :app:connectedDebugAndroidTest --stacktrace --console=plain 2>&1 | tee "$log_file"
gradle_status=${PIPESTATUS[0]}

if (( gradle_status != 0 )); then
  adb logcat -b crash -d -v threadtime > "$crash_file" 2>&1 || true
  {
    echo "Gradle failure excerpt:"
    grep -E 'FATAL EXCEPTION|Caused by:|Exception|AssertionError|FAILED|FAILURE:|Unable to start|Process: ' "$log_file" | tail -n 50 || true
    echo
    echo "Instrumentation test failures:"
    python3 - <<'PY'
import glob
import xml.etree.ElementTree as ET

for path in glob.glob("app/build/outputs/androidTest-results/connected/debug/TEST-*.xml"):
    try:
        root = ET.parse(path).getroot()
    except (OSError, ET.ParseError):
        continue
    for case in root.iter("testcase"):
        failure = case.find("failure")
        if failure is None:
            failure = case.find("error")
        if failure is None:
            continue
        print(f"{case.get('classname', '')}#{case.get('name', '')}: {failure.get('message', '')}")
        if failure.text:
            print("\n".join(failure.text.splitlines()[:25]))
PY
    echo
    echo "Crash buffer excerpt:"
    grep -E -A 12 -B 4 'FATAL EXCEPTION|AndroidRuntime|Caused by:|Process:' "$crash_file" | tail -n 100 || true
  } > "$details_file"

  echo "::group::Android instrumentation failure details"
  cat "$details_file"
  echo "::endgroup::"
  {
    echo "## Android instrumentation failure details"
    echo
    echo '```text'
    tail -n 120 "$details_file"
    echo '```'
  } >> "${GITHUB_STEP_SUMMARY:-/dev/null}"

  grep -E 'FATAL EXCEPTION|Caused by:|AssertionError|ClassNotFoundException|NoClassDefFoundError|FAILED|Process: ' "$details_file" | tail -n 50 | while IFS= read -r line; do
    echo "::error::$line"
  done
fi

exit "$gradle_status"
