#!/usr/bin/env bash
# UserPromptSubmit hook: detects a leading [검토]/[일임]/[설명] tag on the prompt
# and injects the matching work-mode instructions as extra context, so the same
# kind of feedback always comes back for the same kind of instruction instead of
# having to spell it out every time.

input="$(cat)"
prompt="$(printf '%s' "$input" | grep -o '"prompt"[[:space:]]*:[[:space:]]*"[^"]*"' | head -1 \
  | sed -E 's/.*:[[:space:]]*"(.*)"/\1/')"

case "$prompt" in
  '[검토]'*)
    cat <<'EOF'
[작업 모드: 검토]
구현을 한 번에 끝내지 마라. 먼저 건드릴 파일 목록과 어떤 쿼리 티어/패턴을 쓸지 3~5줄로 요약해서 제시하고
승인을 기다려라. 승인 전에는 Write/Edit로 실제 파일을 고치지 마라.
EOF
    ;;
  '[일임]'*)
    cat <<'EOF'
[작업 모드: 일임]
중간에 묻지 말고 CLAUDE.md 컨벤션에 따라 끝까지 구현해라. 판단이 필요한 지점은 네가 정하고 이유를 DEV_LOG에
남겨라. 완료 후 DEV_LOG.md에 항목을 반드시 추가해라.
EOF
    ;;
  *)
    cat <<'EOF'
[작업 모드: 설명 (기본값 — [검토] 또는 [일임] 태그가 없을 때)]
구현 후 DEV_LOG.md에 다음을 기록해라: (1) 건드린 모듈/파일, (2) 한줄 설명, (3) 사용한 패턴 티어,
(4) notice 등 근처 유사 기능과 다른 점이 있으면 이유와 함께 명시, 없으면 "기존 패턴과 동일"이라고 명시.
답변 끝에도 같은 내용을 3~5줄로 요약해서 보여줘라.
EOF
    ;;
esac
exit 0
