#!/usr/bin/env bash
set -uo pipefail

log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT

set +e
./gradlew "$@" --stacktrace 2>&1 | tee "$log_file"
status=${PIPESTATUS[0]}
set -e

if (( status != 0 )); then
  echo "Gradle failed (exit $status). Relevant compiler and task diagnostics follow:" >&2
  count=0
  while IFS= read -r line; do
    # Emit compiler diagnostics as GitHub annotations as well as ordinary log
    # lines, so source paths and messages remain visible in the Checks API.
    if [[ "$line" =~ ^e:\  ]] || [[ "$line" =~ error: ]] || [[ "$line" =~ ^\*\ What\ went\ wrong: ]] || [[ "$line" =~ ^Execution\ failed\ for\ task ]]; then
      escaped=${line//'%'/'%25'}
      escaped=${escaped//$'\r'/'%0D'}
      printf '::error::%s\n' "$escaped"
      ((count += 1))
      if (( count >= 100 )); then
        break
      fi
    fi
  done < "$log_file"
  if (( count == 0 )); then
    tail -n 100 "$log_file" >&2
  fi
  python3 - <<'PY'
import glob
import xml.etree.ElementTree as ET

emitted = 0
for path in glob.glob("app/build/test-results/**/TEST-*.xml", recursive=True):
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
        message = failure.get("message", "")
        detail = (failure.text or "").strip().splitlines()
        summary = f"{case.get('classname', '')}#{case.get('name', '')}: {message}"
        if detail:
            summary += " | " + " | ".join(detail[:12])
        summary = summary[:5000].replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        print(f"::error title=Unit test failure::{summary}")
        emitted += 1
if emitted == 0:
    print("::notice::Gradle failed without a JUnit XML failure report; see the step diagnostics.")
PY
fi

exit "$status"
