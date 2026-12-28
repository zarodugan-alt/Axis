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
fi

exit "$status"
