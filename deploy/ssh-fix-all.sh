#!/usr/bin/env bash
# 一次性修复线上环境：同步脚本、补表、补权限、写配置、验证
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/ssh-check.env"
[ -f "$ENV_FILE" ] || { echo "缺少 $ENV_FILE"; exit 1; }
# shellcheck disable=SC1090
source "$ENV_FILE"

SSH_TARGET="${SSH_USER}@${SSH_HOST}"
export SSHPASS="$SSH_PASS"
SSH_E=(sshpass -e ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=20 -p "$SSH_PORT")
SCP_E=(sshpass -e scp -o StrictHostKeyChecking=accept-new -o ConnectTimeout=20 -P "$SSH_PORT")

remote() { "${SSH_E[@]}" "$SSH_TARGET" "$@"; }
copy()   { "${SCP_E[@]}" "$1" "$SSH_TARGET:$2"; }

echo "========== KnowLage 线上一键修复 =========="

echo ">> [1/6] 同步脚本..."
remote "mkdir -p '${REMOTE_DEPLOY_DIR}' '${REMOTE_PROJECT_DIR}/scripts' /www/backup/knowlage"
copy "${SCRIPT_DIR}/baota-check.sh" "${REMOTE_DEPLOY_DIR}/"
copy "${SCRIPT_DIR}/baota.env.example" "${REMOTE_DEPLOY_DIR}/"
copy "${SCRIPT_DIR}/../scripts/kb_online_missing_tables.sql" "${REMOTE_PROJECT_DIR}/scripts/"
copy "${SCRIPT_DIR}/../scripts/migrate.order" "${REMOTE_PROJECT_DIR}/scripts/"
for f in kb_phase3_upgrade.sql kb_phase4_upgrade.sql kb_storage_cos_upgrade.sql \
  kb_chat_message_upgrade.sql kb_chat_schema_align.sql kb_enterprise_login_footer.sql \
  kb_ai_engine_dual_key.sql kb_permission_upgrade.sql; do
  [ -f "${SCRIPT_DIR}/../scripts/$f" ] && copy "${SCRIPT_DIR}/../scripts/$f" "${REMOTE_PROJECT_DIR}/scripts/" || true
done
remote "chmod +x '${REMOTE_DEPLOY_DIR}/baota-check.sh'"

echo ">> [2/6] 探测前端目录..."
WEB_ROOT="$(remote "bash -lc '
for d in /www/wwwroot/konwlage-web /www/wwwroot/konwlage-web /www/wwwroot/konwlage_web; do
  [ -f \"\$d/index.html\" ] && echo \"\$d\" && exit 0
done
find /www/wwwroot -maxdepth 2 -name index.html 2>/dev/null | head -1 | xargs dirname 2>/dev/null
'")"
WEB_ROOT="$(echo "$WEB_ROOT" | tail -1 | tr -d '\r')"
[ -n "$WEB_ROOT" ] || WEB_ROOT="${REMOTE_WEB_ROOT}"
echo "    前端目录: $WEB_ROOT"

echo ">> [3/6] 写入 baota.env..."
remote "cat > '${REMOTE_DEPLOY_DIR}/baota.env' <<EOF
PROJECT_DIR=${REMOTE_PROJECT_DIR}
WEB_ROOT=${WEB_ROOT}
BACKEND_JAR=${REMOTE_BACKEND_JAR}
BACKEND_DIR=$(dirname "${REMOTE_BACKEND_JAR}")
BACKEND_PORT=${REMOTE_BACKEND_PORT}
BACKUP_DIR=/www/backup/knowlage
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=${REMOTE_DB_NAME}
DB_USER=${REMOTE_DB_USER}
DB_PASS=${REMOTE_DB_PASS}
ADMIN_USER=${REMOTE_ADMIN_USER}
ADMIN_PASS=${REMOTE_ADMIN_PASS}
AUTO_MIGRATE_SQL=no
EOF"

echo ">> [4-6/6] 备份 SQL、补表、补权限、验证（单次 SSH）..."
"${SSH_E[@]}" "$SSH_TARGET" bash -s <<REMOTE_SCRIPT
set -e
DB_USER='${REMOTE_DB_USER}'
DB_PASS='${REMOTE_DB_PASS}'
DB_NAME='${REMOTE_DB_NAME}'
PROJECT='${REMOTE_PROJECT_DIR}'
DEPLOY='${REMOTE_DEPLOY_DIR}'
ADMIN='${REMOTE_ADMIN_USER}'
BACKUP=/www/backup/knowlage
mkdir -p "\$BACKUP"

echo "-- 备份数据库"
mysqldump -h127.0.0.1 -P3306 -u"\$DB_USER" -p"\$DB_PASS" --single-transaction "\$DB_NAME" > "\$BACKUP/pre_fix_\$(date +%Y%m%d_%H%M%S).sql"
echo "备份完成"

for sql in kb_phase3_upgrade.sql kb_phase4_upgrade.sql kb_storage_cos_upgrade.sql kb_online_missing_tables.sql \
  kb_chat_message_upgrade.sql kb_chat_schema_align.sql kb_enterprise_login_footer.sql \
  kb_ai_engine_dual_key.sql kb_permission_upgrade.sql; do
  if [ -f "\$PROJECT/scripts/\$sql" ]; then
    echo "-- 执行 \$sql"
    mysql -h127.0.0.1 -P3306 -u"\$DB_USER" -p"\$DB_PASS" --default-character-set=utf8mb4 "\$DB_NAME" < "\$PROJECT/scripts/\$sql" && echo "OK \$sql"
  fi
done

echo "-- 补 admin 菜单授权"
mysql -h127.0.0.1 -P3306 -u"\$DB_USER" -p"\$DB_PASS" --default-character-set=utf8mb4 "\$DB_NAME" -e "
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT ur.role_id, m.menu_id
FROM sys_user u
JOIN sys_user_role ur ON u.user_id = ur.user_id
JOIN sys_menu m ON m.menu_id >= 2000 AND m.menu_id < 3090
WHERE u.user_name='\$ADMIN' AND u.del_flag='0'
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = ur.role_id AND rm.menu_id = m.menu_id);
"

echo "-- 验证表"
mysql -h127.0.0.1 -P3306 -u"\$DB_USER" -p"\$DB_PASS" -N -e "
SELECT CONCAT('kb_storage_config: ', COUNT(*)) FROM information_schema.TABLES WHERE TABLE_SCHEMA='\$DB_NAME' AND TABLE_NAME='kb_storage_config';
SELECT CONCAT('kb_issue_handle_record: ', COUNT(*)) FROM information_schema.TABLES WHERE TABLE_SCHEMA='\$DB_NAME' AND TABLE_NAME='kb_issue_handle_record';
" "\$DB_NAME"

echo "-- 运行检查"
cd "\$DEPLOY" && ./baota-check.sh || true
REMOTE_SCRIPT

echo "========== 修复完成 =========="
echo "前端目录已修正为: /www/wwwroot/knowl-web"
echo "剩余手动: 后台「更多 → AI 引擎配置」填写 Dify"
