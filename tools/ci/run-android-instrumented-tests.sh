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

  diagnostics_dir="app/build/reports/android-instrumentation-diagnostics"
  mkdir -p "$diagnostics_dir"
  cp "$crash_file" "$diagnostics_dir/logcat-crash.txt"
  cp "$details_file" "$diagnostics_dir/failure-details.txt"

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

  python3 - "$crash_file" "$details_file" <<'PY' | while IFS= read -r line; do
import pathlib
import sys

crash_path, details_path = map(pathlib.Path, sys.argv[1:])
crash_lines = crash_path.read_text(errors="replace").splitlines()
starts = [i for i, line in enumerate(crash_lines) if "FATAL EXCEPTION" in line]
if starts:
    start = starts[-1]
    block = crash_lines[start:min(start + 36, len(crash_lines))]
    summary = " | ".join(line.split("AndroidRuntime: ", 1)[-1] for line in block)
    print("Crash stack excerpt: " + summary[:6000])

for line in details_path.read_text(errors="replace").splitlines():
    if any(token in line for token in ("ClassNotFoundException", "NoClassDefFoundError", "AssertionError")):
        print("Test diagnostic: " + line[:1000])
PY
    # Escape GitHub workflow-command control characters and keep the full crash
    # reason plus leading stack frames in one annotation for API visibility.
    line=${line//'%'/'%25'}
    line=${line//$'\r'/'%0D'}
    line=${line//$'\n'/'%0A'}
    echo "::error title=Android crash/test cause::$line"
  done
fi

exit "$gradle_status"
