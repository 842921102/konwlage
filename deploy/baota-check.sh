#!/usr/bin/env bash
# ============================================================
# KnowLage 线上问题排查脚本
#
# 用法:
#   ./baota-check.sh              完整检查（需 baota.env）
#   ./baota-check.sh --quick      快速检查（进程+接口+菜单）
#   ./baota-check.sh --api        仅 API 冒烟测试
#   ./baota-check.sh --pending    列出未执行的 SQL 迁移
#   ./baota-check.sh --help
#
# 配置: cp baota.env.example baota.env && vi baota.env
# ============================================================

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/baota.env"
MODE="full"
ISSUES=0
WARNS=0

# ---------- 颜色 ----------
if [ -t 1 ] && command -v tput >/dev/null 2>&1; then
  C_OK=$(tput setaf 2) C_WARN=$(tput setaf 3) C_FAIL=$(tput setaf 1) C_DIM=$(tput setaf 8) C_RST=$(tput sgr0)
else
  C_OK="" C_WARN="" C_FAIL="" C_DIM="" C_RST=""
fi

ok()   { echo "  ${C_OK}[OK]${C_RST}   $*"; }
warn() { echo "  ${C_WARN}[WARN]${C_RST} $*"; WARNS=$((WARNS + 1)); }
fail() { echo "  ${C_FAIL}[FAIL]${C_RST} $*"; ISSUES=$((ISSUES + 1)); }
info() { echo "  ${C_DIM}$*${C_RST}"; }
title(){ echo ""; echo "━━ $* ━━"; }

load_env() {
  if [ -f "$ENV_FILE" ]; then
    # shellcheck disable=SC1090
    source "$ENV_FILE"
  else
    warn "未找到 $ENV_FILE，使用默认路径（建议 cp baota.env.example baota.env）"
  fi
  PROJECT_DIR="${PROJECT_DIR:-/www/wwwroot/konwlage}"
  WEB_ROOT="${WEB_ROOT:-/www/wwwroot/konwlage-web}"
  BACKEND_DIR="${BACKEND_DIR:-/www/server/knowl/backend}"
  BACKEND_JAR="${BACKEND_JAR:-${BACKEND_DIR}/ruoyi-admin.jar}"
  BACKUP_DIR="${BACKUP_DIR:-/www/backup/knowlage}"
  BACKEND_PORT="${BACKEND_PORT:-8110}"
  DB_HOST="${DB_HOST:-127.0.0.1}"
  DB_PORT="${DB_PORT:-3306}"
  DB_NAME="${DB_NAME:-knowl_db}"
  DB_USER="${DB_USER:-root}"
  SITE_URL="${SITE_URL:-}"
  ADMIN_USER="${ADMIN_USER:-admin}"
  ADMIN_PASS="${ADMIN_PASS:-admin123}"
  MIGRATE_LOG="${BACKUP_DIR}/.migrations-applied"
  # 若端口不通，尝试从 Java 进程命令行自动识别
  if ! http_code "http://127.0.0.1:${BACKEND_PORT}/" 3 | grep -qE '200|404'; then
    local detected
    detected="$(pgrep -af 'ruoyi-admin\.jar' 2>/dev/null | grep -oE ':[0-9]{4}' | tr -d ':' | head -1 || true)"
    if [ -z "$detected" ]; then
      detected="$(ss -lntp 2>/dev/null | grep java | grep -oE ':8110|:8080' | tr -d ':' | head -1 || true)"
    fi
    if [ -n "$detected" ] && [ "$detected" != "$BACKEND_PORT" ]; then
      warn "BACKEND_PORT=$BACKEND_PORT 无响应，自动改用检测端口 $detected"
      BACKEND_PORT="$detected"
    fi
  fi
}

mysql_q() {
  mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"${DB_PASS}" \
    --default-character-set=utf8mb4 -N -e "$1" "$DB_NAME" 2>/dev/null
}

http_code() {
  curl -s -o /dev/null -w '%{http_code}' --max-time "${2:-5}" "$1" 2>/dev/null || echo "000"
}

check_deploy_files() {
  title "1. 部署文件"
  if [ -f "$BACKEND_JAR" ]; then
    ok "后端 JAR  $(ls -lh "$BACKEND_JAR" | awk '{print $5, $6, $7, $8}')"
  else
    fail "后端 JAR 不存在: $BACKEND_JAR"
  fi

  if [ -f "${WEB_ROOT}/index.html" ]; then
    ok "前端 index  $(ls -lh "${WEB_ROOT}/index.html" | awk '{print $5, $6, $7, $8}')"
  else
    fail "前端不存在: ${WEB_ROOT}/index.html"
  fi

  if [ -f "${WEB_ROOT}/favicon.svg" ] || [ -f "${WEB_ROOT}/favicon.ico" ]; then
    ok "favicon 已部署"
  else
    warn "favicon 缺失（可能是旧版前端）"
  fi

  if [ -d "$PROJECT_DIR/.git" ]; then
    info "Git: $(cd "$PROJECT_DIR" && git log -1 --oneline 2>/dev/null)"
  else
    warn "未检测到 Git 仓库: $PROJECT_DIR"
  fi

  local js_count
  js_count="$(find "$WEB_ROOT" \( -name 'app.*.js' -o -name 'chunk-vendors*.js' -o -path '*/static/js/*.js' \) 2>/dev/null | head -5 | wc -l | tr -d ' ')"
  if [ "$js_count" -gt 0 ]; then
    ok "前端 JS 静态资源存在"
  else
    warn "未找到常见 JS 包 → 确认 dist 是否完整上传到 $WEB_ROOT"
  fi
}

check_backend_process() {
  title "2. 后端进程"
  local pid jar_pattern
  jar_pattern="$(basename "$BACKEND_JAR")"
  pid="$(pgrep -f "$jar_pattern" 2>/dev/null | head -1 || true)"
  if [ -n "$pid" ]; then
    ok "进程运行中 pid=$pid"
    info "启动命令: $(ps -p "$pid" -o args= 2>/dev/null | head -c 120)"
  else
    pid="$(lsof -ti ":${BACKEND_PORT}" 2>/dev/null | head -1 || true)"
    if [ -n "$pid" ]; then
      fail "端口 ${BACKEND_PORT} 被占用 (pid=$pid)，但不是 $jar_pattern"
    else
      fail "后端未运行"
    fi
  fi

  local code
  code="$(http_code "http://127.0.0.1:${BACKEND_PORT}/")"
  if [[ "$code" =~ ^(200|404)$ ]]; then
    ok "本机 HTTP 响应: $code (端口 $BACKEND_PORT)"
  else
    fail "本机 HTTP 无响应 (code=$code, 端口=$BACKEND_PORT) → 检查 baota.env BACKEND_PORT"
  fi

  local log_file="${BACKEND_DIR}/app.log"
  [ -f "$log_file" ] || log_file="${BACKEND_DIR}/../logs/sys-info.log"
  if [ -f "$log_file" ]; then
    local err_count
    err_count="$(grep -c ' ERROR ' "$log_file" 2>/dev/null || echo 0)"
    info "日志 ERROR 条数: $err_count ($log_file)"
    if [ "$err_count" -gt 0 ]; then
      grep ' ERROR ' "$log_file" 2>/dev/null | tail -2 | sed 's/^/    /'
    fi
  fi
}

check_nginx_proxy() {
  title "3. Nginx / 外网访问"
  local base="${SITE_URL}"
  if [ -z "$base" ]; then
    warn "未配置 SITE_URL，跳过外网检查（在 baota.env 加 SITE_URL=https://你的域名）"
    return
  fi
  base="${base%/}"
  local front_code api_code
  front_code="$(http_code "$base/")"
  api_code="$(http_code "$base/prod-api/")"

  if [[ "$front_code" =~ ^(200|304)$ ]]; then
    ok "外网首页 HTTP $front_code"
  else
    fail "外网首页不可访问 HTTP $front_code → 检查宝塔网站/Nginx"
  fi

  if [[ "$api_code" =~ ^(200|404|401|405)$ ]]; then
    ok "外网 /prod-api/ 可达 HTTP $api_code"
  else
    fail "外网 /prod-api/ 不可达 HTTP $api_code → 检查 Nginx 反代配置"
  fi
}

check_database() {
  title "4. 数据库"
  if [ -z "${DB_PASS:-}" ]; then
    warn "未配置 DB_PASS，跳过数据库检查"
    return
  fi

  if mysql_q "SELECT 1;" >/dev/null 2>&1; then
    ok "MySQL 连接正常 ($DB_HOST:$DB_PORT/$DB_NAME)"
  else
    fail "MySQL 连接失败"
    return
  fi

  local kb_menus admin_menus admin_role_id
  kb_menus="$(mysql_q "SELECT COUNT(*) FROM sys_menu WHERE menu_id >= 2000 AND menu_id < 3090;" || echo 0)"
  admin_role_id="$(mysql_q "SELECT ur.role_id FROM sys_user u JOIN sys_user_role ur ON u.user_id=ur.user_id WHERE u.user_name='${ADMIN_USER}' AND u.del_flag='0' LIMIT 1;" || echo '')"
  if [ -n "$admin_role_id" ]; then
    admin_menus="$(mysql_q "SELECT COUNT(*) FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id=m.menu_id WHERE rm.role_id=${admin_role_id} AND m.menu_id >= 2000;" || echo 0)"
    info "用户 ${ADMIN_USER} 绑定 role_id=${admin_role_id}"
  else
    admin_menus="0"
    warn "未找到用户 ${ADMIN_USER} 的角色绑定"
  fi

  if [ "$kb_menus" -ge 80 ] 2>/dev/null; then
    ok "知识库菜单 $kb_menus 个（正常）"
  elif [ "$kb_menus" -ge 20 ] 2>/dev/null; then
    warn "知识库菜单仅 $kb_menus 个（完整应 >= 80）→ 需执行 kb_menus.sql"
  else
    fail "知识库菜单仅 $kb_menus 个 → 数据库迁移严重缺失"
  fi

  if [ "$admin_menus" -ge 80 ] 2>/dev/null; then
    ok "${ADMIN_USER} 角色授权 $admin_menus 个菜单"
  elif [ "$admin_menus" -gt 0 ] 2>/dev/null; then
    warn "${ADMIN_USER} 角色仅授权 $admin_menus 个菜单（完整应 >= 80）"
  else
    warn "${ADMIN_USER} 角色授权为 0 → 若登录后菜单正常则为脚本账号不对；若菜单少则需补 sys_role_menu"
  fi

  # 关键菜单：按名称 + 路由组件双查
  check_menu_item() {
    local name="$1" path="$2"
    local cnt
    cnt="$(mysql_q "SELECT COUNT(*) FROM sys_menu WHERE status='0' AND (menu_name='$name' OR path='$path' OR component LIKE '%$path%');" || echo 0)"
    if [ "$cnt" -gt 0 ]; then ok "菜单: $name ($path)"; else warn "菜单缺失: $name ($path)"; fi
  }
  check_menu_item "AI 问答" "chat"
  check_menu_item "文档管理" "document"
  check_menu_item "AI 引擎配置" "dify"
  check_menu_item "文件存储" "storage"
}

check_schema() {
  title "5. 表结构 / 字段"
  if [ -z "${DB_PASS:-}" ]; then return; fi

  check_table() {
    local t="$1" label="$2"
    local e
    e="$(mysql_q "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='${DB_NAME}' AND TABLE_NAME='${t}';" || echo 0)"
    if [ "$e" = "1" ]; then ok "$label ($t)"; else fail "缺失 $label ($t)"; fi
  }

  check_table "kb_dify_config" "AI 引擎配置表"
  check_table "kb_chat_session" "AI 问答会话表"
  check_table "kb_chat_message" "AI 问答消息表"
  check_table "kb_document" "文档表"
  check_table "kb_space" "知识空间表"
  check_table "kb_issue_handle_record" "反馈处理记录表"
  check_table "kb_storage_config" "文件存储配置表"

  local col
  col="$(mysql_q "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='${DB_NAME}' AND TABLE_NAME='kb_document' AND COLUMN_NAME='dify_document_id';" || echo 0)"
  [ "$col" = "1" ] && ok "kb_document.dify_document_id" || warn "缺少 dify_document_id 字段"

  col="$(mysql_q "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='${DB_NAME}' AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='login_footer_tip';" || echo 0)"
  [ "$col" = "1" ] && ok "kb_enterprise.login_footer_tip" || warn "缺少 login_footer_tip → 执行 kb_enterprise_login_footer.sql"
}

check_migrations() {
  title "6. SQL 迁移"
  local order_file="${PROJECT_DIR}/scripts/migrate.order"
  if [ ! -f "$order_file" ]; then
    warn "未找到 scripts/migrate.order"
    return
  fi

  local applied=0 pending=0
  touch "$MIGRATE_LOG" 2>/dev/null || true

  while IFS= read -r base || [ -n "$base" ]; do
    base="$(echo "$base" | sed 's/#.*//' | xargs)"
    [ -z "$base" ] && continue
    if [ -f "$MIGRATE_LOG" ] && grep -qxF "$base" "$MIGRATE_LOG" 2>/dev/null; then
      applied=$((applied + 1))
    else
      pending=$((pending + 1))
      if [ "$MODE" = "pending" ] || [ "$MODE" = "full" ]; then
        warn "未执行: $base"
      fi
    fi
  done < "$order_file"

  info "已执行 $applied 个，待执行 $pending 个"
  if [ "$pending" -gt 0 ]; then
    warn "运行 ./baota-update.sh 可自动补跑迁移"
  else
    ok "所有迁移脚本已执行"
  fi
}

check_redis() {
  title "7. Redis"
  if command -v redis-cli >/dev/null 2>&1; then
    if redis-cli ping 2>/dev/null | grep -q PONG; then
      ok "Redis 正常"
    else
      warn "Redis 无响应 → 登录/菜单缓存可能异常"
    fi
  else
    info "未安装 redis-cli，跳过"
  fi
}

check_dify_config() {
  title "8. AI 引擎配置"
  if [ -z "${DB_PASS:-}" ]; then return; fi

  local cnt url
  cnt="$(mysql_q "SELECT COUNT(*) FROM kb_dify_config WHERE status='0';" || echo 0)"
  if [ "$cnt" -gt 0 ]; then
    url="$(mysql_q "SELECT dify_base_url FROM kb_dify_config WHERE status='0' ORDER BY id DESC LIMIT 1;" || echo '')"
    ok "已配置 AI 引擎 (active=$cnt) url=$url"
  else
    warn "未配置 AI 引擎 → 更多 / AI 引擎配置 中填写"
  fi

  local spaces synced
  synced="$(mysql_q "SELECT COUNT(*) FROM kb_space WHERE sync_status='success' AND del_flag='0';" || echo 0)"
  info "已同步知识空间: $synced 个"
}

check_api() {
  title "9. API 冒烟测试"
  local base="http://127.0.0.1:${BACKEND_PORT}"
  local resp token code

  resp="$(curl -s --max-time 10 -X POST "$base/login" \
    -H 'Content-Type: application/json' \
    -d "{\"username\":\"${ADMIN_USER}\",\"password\":\"${ADMIN_PASS}\"}" 2>/dev/null || echo '')"

  if echo "$resp" | grep -q '"token"'; then
    ok "登录成功 ($ADMIN_USER)"
    token="$(echo "$resp" | python3 -c "import sys,json; print(json.load(sys.stdin).get('token',''))" 2>/dev/null || echo '')"
  else
    fail "登录失败 → 检查账号密码或后端日志"
    info "响应: $(echo "$resp" | head -c 200)"
    return
  fi

  code="$(http_code "$base/kb/portal/home" 10)"
  # need auth header
  local home_code
  home_code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 \
    -H "Authorization: Bearer $token" "$base/kb/portal/home" 2>/dev/null || echo 000)"
  if [ "$home_code" = "200" ]; then
    ok "首页接口 /kb/portal/home"
  else
    fail "首页接口异常 HTTP $home_code"
  fi

  local chat_resp ready
  chat_resp="$(curl -s --max-time 10 -H "Authorization: Bearer $token" "$base/kb/chat/status" 2>/dev/null || echo '')"
  if echo "$chat_resp" | grep -q 'difyReady'; then
    ready="$(echo "$chat_resp" | python3 -c "import sys,json; d=json.load(sys.stdin).get('data') or {}; print(d.get('difyReady', d.get('aiEngineReady','?')))" 2>/dev/null || echo '?')"
    if [ "$ready" = "True" ] || [ "$ready" = "true" ]; then
      ok "AI 问答就绪 (difyReady=true)"
    else
      warn "AI 问答未就绪 (difyReady=$ready) → 检查 Dify 服务与配置"
    fi
  else
    fail "聊天状态接口异常"
  fi

  local doc_code
  doc_code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 \
    -H "Authorization: Bearer $token" "$base/kb/document/document/list?pageNum=1&pageSize=1" 2>/dev/null || echo 000)"
  if [ "$doc_code" = "200" ]; then
    ok "文档列表接口"
  else
    fail "文档列表接口 HTTP $doc_code"
  fi

  local menu_code
  menu_code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 \
    -H "Authorization: Bearer $token" "$base/getRouters" 2>/dev/null || echo 000)"
  if [ "$menu_code" = "200" ]; then
    ok "动态菜单接口 /getRouters"
  else
    fail "菜单接口 HTTP $menu_code → 前端菜单可能为空"
  fi
}

check_disk() {
  title "10. 磁盘空间"
  local usage
  usage="$(df -h "$WEB_ROOT" 2>/dev/null | tail -1 | awk '{print $5}' | tr -d '%' || echo 0)"
  if [ "$usage" -lt 90 ] 2>/dev/null; then
    ok "磁盘使用率 ${usage}%"
  else
    warn "磁盘使用率 ${usage}% → 可能影响上传/备份"
  fi
}

print_summary() {
  title "汇总"
  if [ "$ISSUES" -eq 0 ] && [ "$WARNS" -eq 0 ]; then
    echo "  ${C_OK}全部检查通过${C_RST}"
  elif [ "$ISSUES" -eq 0 ]; then
    echo "  ${C_WARN}${WARNS} 个警告，无严重问题${C_RST}"
  else
    echo "  ${C_FAIL}${ISSUES} 个严重问题，${WARNS} 个警告${C_RST}"
  fi
  echo ""
  echo "  常见修复:"
  echo "    全量更新:  ./baota-update.sh"
  echo "    更新包:    ./baota-update.sh --package xxx.zip"
  echo "    查看日志:  tail -50 ${BACKEND_DIR}/app.log"
  echo "    重启后端:  ./baota-update.sh  (或 systemctl restart knowlage)"
  echo "=========================================="
}

usage() {
  sed -n '2,14p' "$0"
}

# ---------- main ----------
while [ $# -gt 0 ]; do
  case "$1" in
    --quick)  MODE="quick"; shift ;;
    --api)    MODE="api"; shift ;;
    --pending) MODE="pending"; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "未知参数: $1"; usage; exit 1 ;;
  esac
done

load_env

echo "=========================================="
echo "  KnowLage 线上问题排查"
echo "  $(date '+%Y-%m-%d %H:%M:%S')"
echo "=========================================="

case "$MODE" in
  quick)
    check_backend_process
    check_database
    check_api
    ;;
  api)
    check_api
    ;;
  pending)
    check_migrations
    ;;
  full)
    check_deploy_files
    check_backend_process
    check_nginx_proxy
    check_database
    check_schema
    check_migrations
    check_redis
    check_dify_config
    check_api
    check_disk
    ;;
esac

print_summary
[ "$ISSUES" -eq 0 ] && exit 0 || exit 1
