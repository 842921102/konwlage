#!/usr/bin/env bash
# ============================================================
# KnowLage 宝塔面板一键更新脚本
#
# 用法:
#   ./baota-update.sh              按 baota.env 配置更新（git pull + 构建 + 部署）
#   ./baota-update.sh --package zip  从更新包部署（zip 内含 ruoyi-admin.jar 与 dist/）
#   ./baota-update.sh --rollback     回滚到上一次备份
#   ./baota-update.sh --status       查看运行状态
#
# 首次部署:
#   1. cp baota.env.example baota.env && vi baota.env
#   2. 将 application-prod.yml 放到 BACKEND_DIR
#   3. chmod +x baota-update.sh && ./baota-update.sh
#
# 宝塔建议:
#   - 网站: 纯静态，根目录指向 WEB_ROOT，反代 /prod-api -> 127.0.0.1:8080
#   - 计划任务: 可只用于备份；更新建议手动或 WebHook 触发本脚本
# ============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/baota.env"
MIGRATE_LOG=""
BACKUP_TAG=""
ROLLBACK_DIR=""

log()  { echo "[$(date '+%Y-%m-%d %H:%M:%S')] $*"; }
die()  { log "ERROR: $*"; exit 1; }

load_env() {
  [ -f "$ENV_FILE" ] || die "未找到配置文件: $ENV_FILE（请先 cp baota.env.example baota.env）"
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  : "${PROJECT_DIR:?请在 baota.env 设置 PROJECT_DIR}"
  : "${WEB_ROOT:?请在 baota.env 设置 WEB_ROOT}"
  : "${BACKEND_DIR:?请在 baota.env 设置 BACKEND_DIR}"
  : "${BACKUP_DIR:?请在 baota.env 设置 BACKUP_DIR}"
  BACKEND_PORT="${BACKEND_PORT:-8080}"
  BUILD_ON_SERVER="${BUILD_ON_SERVER:-yes}"
  AUTO_MIGRATE_SQL="${AUTO_MIGRATE_SQL:-yes}"
  RESTART_CMD="${RESTART_CMD:-auto}"
  GIT_BRANCH="${GIT_BRANCH:-master}"
  GIT_REMOTE="${GIT_REMOTE:-origin}"
  UPLOAD_DIR="${UPLOAD_DIR:-/www/wwwroot/knowlage-upload}"
  APP_CONFIG="${APP_CONFIG:-${BACKEND_DIR}/application-prod.yml}"
  JVM_OPTS="${JVM_OPTS:--Duser.timezone=Asia/Shanghai -Xms512m -Xmx1024m -Dspring.profiles.active=prod}"
  MIGRATE_LOG="${BACKUP_DIR}/.migrations-applied"
  mkdir -p "$BACKEND_DIR" "$WEB_ROOT" "$BACKUP_DIR" "$UPLOAD_DIR"
}

backup_current() {
  BACKUP_TAG="$(date +%Y%m%d_%H%M%S)"
  ROLLBACK_DIR="${BACKUP_DIR}/${BACKUP_TAG}"
  mkdir -p "$ROLLBACK_DIR"
  log "备份到 ${ROLLBACK_DIR}"

  [ -f "${BACKEND_DIR}/ruoyi-admin.jar" ] && cp -a "${BACKEND_DIR}/ruoyi-admin.jar" "$ROLLBACK_DIR/"
  [ -f "$APP_CONFIG" ] && cp -a "$APP_CONFIG" "$ROLLBACK_DIR/"
  if [ -d "$WEB_ROOT" ] && [ "$(ls -A "$WEB_ROOT" 2>/dev/null)" ]; then
    tar -czf "${ROLLBACK_DIR}/webroot.tar.gz" -C "$WEB_ROOT" . 2>/dev/null || true
  fi

  if command -v mysqldump >/dev/null 2>&1 && [ -n "${DB_PASS:-}" ]; then
    mysqldump -h"${DB_HOST:-127.0.0.1}" -P"${DB_PORT:-3306}" -u"${DB_USER:-root}" -p"${DB_PASS}" \
      --single-transaction --routines --triggers "${DB_NAME:-knowl_db}" \
      > "${ROLLBACK_DIR}/database.sql" 2>/dev/null \
      && log "数据库已备份" \
      || log "WARN: 数据库备份跳过（检查 DB 配置或 mysqldump）"
  fi

  echo "$BACKUP_TAG" > "${BACKUP_DIR}/.last-backup"
  log "备份完成: $BACKUP_TAG"
}

rollback() {
  load_env
  local tag="${1:-}"
  if [ -z "$tag" ]; then
    [ -f "${BACKUP_DIR}/.last-backup" ] || die "无可用备份"
    tag="$(cat "${BACKUP_DIR}/.last-backup")"
  fi
  ROLLBACK_DIR="${BACKUP_DIR}/${tag}"
  [ -d "$ROLLBACK_DIR" ] || die "备份不存在: $ROLLBACK_DIR"

  log "回滚到 $tag"
  stop_backend || true

  [ -f "${ROLLBACK_DIR}/ruoyi-admin.jar" ] && cp -a "${ROLLBACK_DIR}/ruoyi-admin.jar" "${BACKEND_DIR}/"
  [ -f "${ROLLBACK_DIR}/application-prod.yml" ] && cp -a "${ROLLBACK_DIR}/application-prod.yml" "$APP_CONFIG"
  if [ -f "${ROLLBACK_DIR}/webroot.tar.gz" ]; then
    rm -rf "${WEB_ROOT:?}"/*
    tar -xzf "${ROLLBACK_DIR}/webroot.tar.gz" -C "$WEB_ROOT"
  fi

  start_backend
  health_check && log "回滚成功" || die "回滚后健康检查失败"
}

stop_backend() {
  log "停止后端..."
  if [[ "${RESTART_CMD:-auto}" == systemctl* ]]; then
    systemctl stop knowlage 2>/dev/null || true
    sleep 2
    return 0
  fi
  if [ "${RESTART_CMD:-auto}" != "auto" ] && [ -x "${RESTART_CMD}" ] 2>/dev/null; then
    # 自定义脚本路径，尝试同目录 stop.sh
    local stop_sh
    stop_sh="$(dirname "$RESTART_CMD")/stop.sh"
    [ -x "$stop_sh" ] && "$stop_sh" && return 0
  fi
  pkill -f "${BACKEND_DIR}/ruoyi-admin.jar" 2>/dev/null || true
  sleep 2
  pkill -9 -f "${BACKEND_DIR}/ruoyi-admin.jar" 2>/dev/null || true
}

write_start_script() {
  cat > "${BACKEND_DIR}/start.sh" <<EOF
#!/bin/bash
cd "${BACKEND_DIR}"
nohup java ${JVM_OPTS} \\
  -jar "${BACKEND_DIR}/ruoyi-admin.jar" \\
  --spring.config.additional-location=file:${APP_CONFIG} \\
  >> "${BACKEND_DIR}/app.log" 2>&1 &
echo \$! > "${BACKEND_DIR}/app.pid"
EOF
  chmod +x "${BACKEND_DIR}/start.sh"
}

start_backend() {
  log "启动后端..."
  if [[ "${RESTART_CMD:-auto}" == systemctl* ]]; then
    systemctl start knowlage 2>/dev/null || eval "$RESTART_CMD"
    return 0
  fi
  if [ "${RESTART_CMD:-auto}" != "auto" ] && [ -x "${RESTART_CMD}" ] 2>/dev/null; then
    eval "$RESTART_CMD"
    return 0
  fi
  write_start_script
  "${BACKEND_DIR}/start.sh"
}

health_check() {
  local url="http://127.0.0.1:${BACKEND_PORT}/"
  local i=1
  log "健康检查 ${url}"
  while [ "$i" -le 30 ]; do
    local code
    code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 3 "$url" 2>/dev/null || echo 000)"
    if [[ "$code" =~ ^(200|404)$ ]]; then
      log "后端就绪 (HTTP $code)"
      return 0
    fi
    sleep 2
    i=$((i + 1))
  done
  log "WARN: 健康检查超时，请查看 ${BACKEND_DIR}/app.log"
  return 1
}

pull_source() {
  log "拉取代码: ${GIT_REMOTE}/${GIT_BRANCH}"
  cd "$PROJECT_DIR"
  git fetch "$GIT_REMOTE"
  git checkout "$GIT_BRANCH"
  git pull "$GIT_REMOTE" "$GIT_BRANCH"
}

build_on_server() {
  [ "$BUILD_ON_SERVER" = "yes" ] || { log "跳过服务器构建 (BUILD_ON_SERVER=no)"; return 0; }
  log "编译后端..."
  cd "$PROJECT_DIR"
  mvn -pl ruoyi-admin -am package -DskipTests -q
  [ -f "${PROJECT_DIR}/ruoyi-admin/target/ruoyi-admin.jar" ] || die "后端打包失败"

  log "编译前端..."
  cd "${PROJECT_DIR}/ruoyi-ui"
  npm ci --prefer-offline --no-audit 2>/dev/null || npm install
  npm run build:prod
  [ -d "${PROJECT_DIR}/ruoyi-ui/dist" ] || die "前端打包失败"
}

deploy_artifacts() {
  local jar_src="${1:-${PROJECT_DIR}/ruoyi-admin/target/ruoyi-admin.jar}"
  local dist_src="${2:-${PROJECT_DIR}/ruoyi-ui/dist}"

  [ -f "$jar_src" ] || die "找不到 JAR: $jar_src"
  [ -d "$dist_src" ] || die "找不到前端 dist: $dist_src"

  log "部署 JAR -> ${BACKEND_DIR}/ruoyi-admin.jar"
  cp -a "$jar_src" "${BACKEND_DIR}/ruoyi-admin.jar"

  log "部署前端 -> ${WEB_ROOT}"
  rsync -a --delete "${dist_src}/" "${WEB_ROOT}/" 2>/dev/null \
    || { rm -rf "${WEB_ROOT:?}"/*; cp -a "${dist_src}/." "$WEB_ROOT/"; }

  if [ ! -f "$APP_CONFIG" ] && [ -f "${PROJECT_DIR}/deploy/application-prod.yml.example" ]; then
    log "首次部署: 复制 application-prod.yml 模板，请修改数据库等配置"
    cp "${PROJECT_DIR}/deploy/application-prod.yml.example" "$APP_CONFIG"
  fi
}

deploy_from_package() {
  local pkg="$1"
  local tmp
  [ -f "$pkg" ] || die "更新包不存在: $pkg"
  tmp="$(mktemp -d)"
  trap 'rm -rf "$tmp"' EXIT

  log "解压更新包: $pkg"
  unzip -q -o "$pkg" -d "$tmp"

  local jar_path dist_path
  jar_path="$(find "$tmp" -name 'ruoyi-admin.jar' | head -1)"
  dist_path="$(find "$tmp" -type d -name dist | head -1)"

  [ -n "$jar_path" ] || die "更新包内未找到 ruoyi-admin.jar"
  [ -n "$dist_path" ] || die "更新包内未找到 dist/ 目录"

  deploy_artifacts "$jar_path" "$dist_path"
}

run_sql_migrations() {
  [ "$AUTO_MIGRATE_SQL" = "yes" ] || { log "跳过 SQL 迁移"; return 0; }
  [ -n "${DB_PASS:-}" ] || { log "WARN: 未配置 DB_PASS，跳过 SQL 迁移"; return 0; }

  local order_file="${PROJECT_DIR}/scripts/migrate.order"
  local scripts_dir="${PROJECT_DIR}/scripts"
  touch "$MIGRATE_LOG"

  log "检查 SQL 迁移..."
  if [ -f "$order_file" ]; then
    while IFS= read -r base || [ -n "$base" ]; do
      base="$(echo "$base" | sed 's/#.*//' | xargs)"
      [ -z "$base" ] && continue
      local sql="${scripts_dir}/${base}"
      [ -f "$sql" ] || { log "WARN: 迁移文件不存在，跳过: $base"; continue; }
      grep -qxF "$base" "$MIGRATE_LOG" 2>/dev/null && continue
      log "执行迁移: $base"
      mysql -h"${DB_HOST:-127.0.0.1}" -P"${DB_PORT:-3306}" -u"${DB_USER:-root}" -p"${DB_PASS}" \
        --default-character-set=utf8mb4 "${DB_NAME:-knowl_db}" < "$sql" \
        && echo "$base" >> "$MIGRATE_LOG" \
        || die "SQL 迁移失败: $base"
    done < "$order_file"
  else
    log "WARN: 未找到 scripts/migrate.order，跳过 SQL 迁移"
  fi
}

reload_nginx() {
  if command -v nginx >/dev/null 2>&1; then
    nginx -t 2>/dev/null && nginx -s reload 2>/dev/null && log "Nginx 已重载" || true
  fi
  # 宝塔
  [ -f /etc/init.d/nginx ] && /etc/init.d/nginx reload 2>/dev/null && log "宝塔 Nginx 已重载" || true
}

print_status() {
  load_env
  echo "========================================"
  echo "  KnowLage 运行状态"
  echo "========================================"
  echo "项目目录: $PROJECT_DIR"
  echo "前端目录: $WEB_ROOT"
  echo "后端目录: $BACKEND_DIR"
  echo "后端端口: $BACKEND_PORT"
  if pgrep -f "${BACKEND_DIR}/ruoyi-admin.jar" >/dev/null 2>&1; then
    echo "后端进程: 运行中 (pid $(pgrep -f "${BACKEND_DIR}/ruoyi-admin.jar" | tr '\n' ' '))"
  else
    echo "后端进程: 未运行"
  fi
  health_check && echo "健康检查: 通过" || echo "健康检查: 失败"
  [ -f "${BACKUP_DIR}/.last-backup" ] && echo "最近备份: $(cat "${BACKUP_DIR}/.last-backup")"
  echo "========================================"
}

do_update() {
  load_env
  log "========== 开始更新 =========="

  backup_current
  stop_backend

  if [ -n "${PACKAGE_PATH:-}" ]; then
    deploy_from_package "$PACKAGE_PATH"
  else
    pull_source
    build_on_server
    deploy_artifacts
  fi

  run_sql_migrations
  start_backend
  reload_nginx

  if health_check; then
    log "========== 更新成功 =========="
    log "前端: $WEB_ROOT"
    log "后端: http://127.0.0.1:${BACKEND_PORT}"
    log "日志: ${BACKEND_DIR}/app.log"
  else
    log "========== 更新完成但健康检查失败，可执行回滚 =========="
    log "  ./baota-update.sh --rollback"
    exit 1
  fi
}

# ---------- main ----------
ACTION="${1:-update}"
PACKAGE_PATH=""

case "$ACTION" in
  update|--update|"")
    do_update
    ;;
  --package)
    PACKAGE_PATH="${2:-}"
    [ -n "$PACKAGE_PATH" ] || die "用法: $0 --package /path/to/update.zip"
    do_update
    ;;
  --rollback)
    rollback "${2:-}"
    ;;
  --status)
    print_status
    ;;
  -h|--help)
    sed -n '2,20p' "$0"
    ;;
  *)
    die "未知参数: $ACTION（使用 --help 查看用法）"
    ;;
esac
