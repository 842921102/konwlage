#!/usr/bin/env bash
# ============================================================
# 从本地 SSH 到线上服务器，执行 KnowLage 环境检查
#
# 用法:
#   cp ssh-check.env.example ssh-check.env
#   vi ssh-check.env          # 填 SSH_HOST、SSH_USER、SSH_KEY 等
#   ./ssh-check.sh            # 完整检查
#   ./ssh-check.sh --quick    # 快速检查
#   ./ssh-check.sh --sync     # 先同步最新检查脚本再检查
#   ./ssh-check.sh --shell    # 仅 SSH 登录，不跑检查
#
# 依赖: ssh；密码模式用 sshpass 或 macOS 自带 expect
# ============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/ssh-check.env"
MODE="full"
SYNC_SCRIPTS=0

usage() {
  sed -n '2,16p' "$0"
}

while [ $# -gt 0 ]; do
  case "$1" in
    --quick)  MODE="quick"; shift ;;
    --api)    MODE="api"; shift ;;
    --pending) MODE="pending"; shift ;;
    --sync)   SYNC_SCRIPTS=1; shift ;;
    --shell)  MODE="shell"; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "未知参数: $1"; usage; exit 1 ;;
  esac
done

if [ ! -f "$ENV_FILE" ]; then
  echo "错误: 未找到 $ENV_FILE"
  echo "请执行: cp ssh-check.env.example ssh-check.env && vi ssh-check.env"
  exit 1
fi

# shellcheck disable=SC1090
source "$ENV_FILE"

: "${SSH_HOST:?请在 ssh-check.env 设置 SSH_HOST}"
: "${SSH_USER:?请在 ssh-check.env 设置 SSH_USER}"
SSH_PORT="${SSH_PORT:-22}"
REMOTE_DEPLOY_DIR="${REMOTE_DEPLOY_DIR:-/www/wwwroot/konwlage/deploy}"

SSH_BASE=(ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=15 -p "$SSH_PORT")
SCP_BASE=(scp -o StrictHostKeyChecking=accept-new -o ConnectTimeout=15 -P "$SSH_PORT")
if [ -n "${SSH_KEY:-}" ] && [ -f "$SSH_KEY" ]; then
  SSH_BASE+=(-i "$SSH_KEY")
  SCP_BASE+=(-i "$SSH_KEY")
fi

SSH_AUTH="key"
if [ -n "${SSH_PASS:-}" ]; then
  if command -v sshpass >/dev/null 2>&1; then
    SSH_AUTH="sshpass"
    SSH_CMD=(sshpass -p "$SSH_PASS" "${SSH_BASE[@]}")
    SCP_CMD=(sshpass -p "$SSH_PASS" "${SCP_BASE[@]}")
  elif command -v expect >/dev/null 2>&1; then
    SSH_AUTH="expect"
    export SSH_CHECK_PASS="$SSH_PASS"
    export SSH_CHECK_HOST="$SSH_HOST"
    export SSH_CHECK_USER="$SSH_USER"
    export SSH_CHECK_PORT="$SSH_PORT"
    [ -n "${SSH_KEY:-}" ] && export SSH_CHECK_KEY="$SSH_KEY" || unset SSH_CHECK_KEY
  else
    echo "错误: 密码登录需要 sshpass 或 expect"
    exit 1
  fi
else
  SSH_AUTH="key"
  SSH_CMD=("${SSH_BASE[@]}")
  SCP_CMD=("${SCP_BASE[@]}")
fi

run_scp() {
  local src="$1" dest="$2"
  if [ "$SSH_AUTH" = "expect" ]; then
    expect <<EOF
set timeout 120
log_user 1
set args [list scp -o StrictHostKeyChecking=accept-new -o ConnectTimeout=15 -P \$env(SSH_CHECK_PORT)]
if {[info exists env(SSH_CHECK_KEY)] && \$env(SSH_CHECK_KEY) ne ""} { lappend args -i \$env(SSH_CHECK_KEY) }
lappend args {$src} {$dest}
eval spawn \$args
expect {
  -re "(?i)password:" { send "\$env(SSH_CHECK_PASS)\r"; exp_continue }
  eof
}
EOF
  else
    "${SCP_CMD[@]}" "$src" "$dest"
  fi
}

run_ssh() {
  local cmd="$1"
  if [ "$SSH_AUTH" = "expect" ]; then
    export SSH_RUN_B64="$(printf '%s' "$cmd" | base64 | tr -d '\n')"
    expect <<'EOF'
set timeout 120
log_user 1
set args [list ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=15 -p $env(SSH_CHECK_PORT)]
if {[info exists env(SSH_CHECK_KEY)] && $env(SSH_CHECK_KEY) ne ""} { lappend args -i $env(SSH_CHECK_KEY) }
lappend args $env(SSH_CHECK_USER)@$env(SSH_CHECK_HOST) bash -s
eval spawn $args
expect {
  -re "(?i)password:" { send "$env(SSH_CHECK_PASS)\r"; exp_continue }
  -re "\\\$ " { }
}
send "echo $env(SSH_RUN_B64) | base64 -d | bash\r"
expect {
  -re "\\\$ " { send "exit\r" }
  eof
}
expect eof
EOF
  else
    printf '%s\n' "$cmd" | "${SSH_CMD[@]}" "${SSH_USER}@${SSH_HOST}" bash -s
  fi
}

run_ssh_tty() {
  local cmd="$1"
  if [ "$SSH_AUTH" = "expect" ]; then
    export SSH_RUN_B64="$(printf '%s' "$cmd" | base64 | tr -d '\n')"
    expect <<'EOF'
set timeout 300
log_user 1
set args [list ssh -t -o StrictHostKeyChecking=accept-new -o ConnectTimeout=15 -p $env(SSH_CHECK_PORT)]
if {[info exists env(SSH_CHECK_KEY)] && $env(SSH_CHECK_KEY) ne ""} { lappend args -i $env(SSH_CHECK_KEY) }
lappend args $env(SSH_CHECK_USER)@$env(SSH_CHECK_HOST) bash -s
eval spawn $args
expect {
  -re "(?i)password:" { send "$env(SSH_CHECK_PASS)\r"; exp_continue }
}
send "echo $env(SSH_RUN_B64) | base64 -d | bash\r"
expect {
  -re "\\\$ " { send "exit\r" }
  timeout { }
  eof
}
expect eof
EOF
  else
    printf '%s\n' "$cmd" | "${SSH_CMD[@]}" -t "${SSH_USER}@${SSH_HOST}" bash -s
  fi
}

REMOTE="${SSH_USER}@${SSH_HOST}"

echo "=========================================="
echo "  KnowLage 远程检查"
echo "  目标: $REMOTE (auth: $SSH_AUTH)"
echo "  时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "=========================================="

if ! run_ssh "echo ok" 2>/dev/null | grep -q ok; then
  echo "错误: SSH 连接失败"
  exit 1
fi
echo "[OK] SSH 连接成功"

if [ "$MODE" = "shell" ]; then
  echo "进入远程 shell: $REMOTE"
  run_ssh_tty "cd ${REMOTE_DEPLOY_DIR} 2>/dev/null || cd ~; exec bash -l"
  exit 0
fi

sync_scripts() {
  echo ">> 同步检查脚本到 ${REMOTE}:${REMOTE_DEPLOY_DIR}/"
  run_ssh "mkdir -p '${REMOTE_DEPLOY_DIR}' '${REMOTE_PROJECT_DIR:-/www/wwwroot/konwlage}/scripts'"
  run_scp "${SCRIPT_DIR}/baota-check.sh" "${REMOTE}:${REMOTE_DEPLOY_DIR}/"
  run_scp "${SCRIPT_DIR}/baota.env.example" "${REMOTE}:${REMOTE_DEPLOY_DIR}/"
  [ -f "${SCRIPT_DIR}/../scripts/migrate.order" ] && \
    run_scp "${SCRIPT_DIR}/../scripts/migrate.order" "${REMOTE}:${REMOTE_PROJECT_DIR:-/www/wwwroot/konwlage}/scripts/"
  [ -f "${SCRIPT_DIR}/../scripts/kb_online_missing_tables.sql" ] && \
    run_scp "${SCRIPT_DIR}/../scripts/kb_online_missing_tables.sql" "${REMOTE}:${REMOTE_PROJECT_DIR:-/www/wwwroot/konwlage}/scripts/"
  run_ssh "chmod +x '${REMOTE_DEPLOY_DIR}/baota-check.sh'"
  echo "[OK] 脚本已同步"
}

if [ "$SYNC_SCRIPTS" -eq 1 ] || ! run_ssh "test -x '${REMOTE_DEPLOY_DIR}/baota-check.sh'" 2>/dev/null; then
  sync_scripts
fi

write_remote_env() {
  local f="${REMOTE_DEPLOY_DIR}/baota.env"
  run_ssh "mkdir -p '${REMOTE_DEPLOY_DIR}' && touch '${f}'"
  local kv key val
  while IFS= read -r kv; do
    [ -z "$kv" ] && continue
    key="${kv%%=*}"
    val="${kv#*=}"
    run_ssh "grep -q '^${key}=' '${f}' 2>/dev/null || echo '${key}=${val}' >> '${f}'"
  done <<EOF
BACKEND_PORT=${REMOTE_BACKEND_PORT:-8110}
BACKEND_JAR=${REMOTE_BACKEND_JAR}
WEB_ROOT=${REMOTE_WEB_ROOT}
PROJECT_DIR=${REMOTE_PROJECT_DIR}
DB_USER=${REMOTE_DB_USER}
DB_NAME=${REMOTE_DB_NAME}
DB_PASS=${REMOTE_DB_PASS}
ADMIN_USER=${REMOTE_ADMIN_USER:-admin}
ADMIN_PASS=${REMOTE_ADMIN_PASS}
EOF
  echo "[OK] baota.env 已补全"
}

write_remote_env

CHECK_ARGS=""
[ "$MODE" = "quick" ] && CHECK_ARGS="--quick"
[ "$MODE" = "api" ] && CHECK_ARGS="--api"
[ "$MODE" = "pending" ] && CHECK_ARGS="--pending"

echo ""
echo ">> 在远程执行: baota-check.sh ${CHECK_ARGS:-}"
echo "------------------------------------------"

set +e
run_ssh_tty "cd '${REMOTE_DEPLOY_DIR}' && ./baota-check.sh ${CHECK_ARGS}"
EXIT_CODE=$?
set -e

echo "------------------------------------------"
if [ "$EXIT_CODE" -eq 0 ]; then
  echo "[完成] 远程检查通过"
else
  echo "[完成] 远程检查发现问题 (exit=$EXIT_CODE)，详见上方输出"
fi
exit "$EXIT_CODE"
