#!/usr/bin/env bash
# Stop hook: if src/main changed but DEV_LOG.md didn't, block (exit 2) so Claude
# has to go back and log the module/description/pattern before it's allowed to
# consider the turn finished.

input="$(cat)"
cwd="$(printf '%s' "$input" | grep -o '"cwd"[[:space:]]*:[[:space:]]*"[^"]*"' | head -1 \
  | sed -E 's/.*:[[:space:]]*"(.*)"/\1/')"

norm() {
  local s="${1//\\\\//}"
  printf '%s' "${s//\\//}"
}
cwd_norm="$(norm "$cwd")"

[[ -n "$cwd_norm" ]] || exit 0
cd "$cwd_norm" 2>/dev/null || exit 0
[[ -d .git ]] || exit 0

src_changed="$(git status --porcelain -- src/main 2>/dev/null)"
log_changed="$(git status --porcelain -- DEV_LOG.md 2>/dev/null)"

if [[ -n "$src_changed" && -z "$log_changed" ]]; then
  echo "src/main 변경이 있는데 DEV_LOG.md에 기록이 없습니다. 모듈/한줄설명/패턴/주변과의 차이를 DEV_LOG.md에 추가한 뒤 다시 멈추세요." >&2
  exit 2
fi

exit 0
