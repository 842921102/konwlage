#!/usr/bin/env bash
# 本地打包更新包，上传到服务器后执行:
#   ./baota-update.sh --package /path/to/knowlage-update-xxx.zip
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
STAMP="$(date +%Y%m%d_%H%M%S)"
OUT_DIR="${ROOT_DIR}/deploy/dist"
PKG="${OUT_DIR}/knowlage-update-${STAMP}.zip"

echo ">> 打包后端..."
(cd "$ROOT_DIR" && mvn -pl ruoyi-admin -am package -DskipTests -q)

echo ">> 打包前端..."
(cd "${ROOT_DIR}/ruoyi-ui" && npm run build:prod)

mkdir -p "$OUT_DIR"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

mkdir -p "$TMP/dist"
cp "${ROOT_DIR}/ruoyi-admin/target/ruoyi-admin.jar" "$TMP/"
cp -a "${ROOT_DIR}/ruoyi-ui/dist/." "$TMP/dist/"

(cd "$TMP" && zip -rq "$PKG" ruoyi-admin.jar dist)
echo ">> 更新包已生成: $PKG"
echo ">> 上传到服务器后执行:"
echo "   ./baota-update.sh --package $(basename "$PKG")"
