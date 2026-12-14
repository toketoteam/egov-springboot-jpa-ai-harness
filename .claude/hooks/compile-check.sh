#!/usr/bin/env bash
# PostToolUse hook (Edit|Write): fast compile-check feedback loop.
# Only fires for .java files under src/main; non-blocking on success, blocks with
# the compiler output on failure so Claude can self-correct immediately.

input="$(cat)"

extract() {
  printf '%s' "$input" | grep -o "\"$1\"[[:space:]]*:[[:space:]]*\"[^\"]*\"" | head -1 \
    | sed -E 's/.*:[[:space:]]*"(.*)"/\1/'
}

file_path="$(extract file_path)"
cwd="$(extract cwd)"

# normalize Windows backslashes to forward slashes.
# grep/sed above work on the raw JSON text, so a real path separator still
# appears as a JSON-escaped double backslash ("\\") here — collapse that first,
# then mop up any lone backslash that slips through.
norm() {
  local s="${1//\\\\//}"
  printf '%s' "${s//\\//}"
}
file_norm="$(norm "$file_path")"
cwd_norm="$(norm "$cwd")"

[[ "$file_norm" == *src/main/java/*.java ]] || exit 0
[[ -n "$cwd_norm" ]] || exit 0

cd "$cwd_norm" 2>/dev/null || exit 0
[[ -x ./mvnw ]] || exit 0

out="$(./mvnw -q -DskipTests compile 2>&1)"
status=$?

if [[ $status -ne 0 ]]; then
  echo "컴파일 실패 — 방금 수정한 파일을 확인하세요 ($file_norm):" >&2
  echo "$out" | tail -40 >&2
  exit 2
fi

echo "compile OK: $file_norm"
exit 0
