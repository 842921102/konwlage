#!/usr/bin/env bash
# Deploy Dify alongside KnowLage (same machine / Docker network)
set -euo pipefail

DIFY_DIR="${DIFY_DIR:-/Users/admin/Desktop/dify}"
MIRROR="${DOCKER_MIRROR:-docker.m.daocloud.io}"

echo "[1/4] Ensure Docker is running..."
docker info >/dev/null

echo "[2/4] Clone Dify source if missing..."
if [ ! -d "$DIFY_DIR/docker" ]; then
  git clone --depth 1 https://gitee.com/mirrors/dify.git "$DIFY_DIR"
fi

echo "[3/4] Pull images (mirror: $MIRROR)..."
IMAGES=(
  "library/busybox:latest"
  "library/postgres:15-alpine"
  "library/redis:6-alpine"
  "library/nginx:latest"
  "langgenius/dify-api:1.14.2"
  "langgenius/dify-web:1.14.2"
  "langgenius/dify-sandbox:0.2.15"
  "langgenius/dify-plugin-daemon:0.6.1-local"
  "semitechnologies/weaviate:1.27.0"
  "ubuntu/squid:latest"
)
for spec in "${IMAGES[@]}"; do
  echo "  pull $spec"
  docker pull "$MIRROR/$spec"
  docker tag "$MIRROR/$spec" "$spec"
done

echo "[4/4] Start Dify stack..."
cd "$DIFY_DIR/docker"
cp -n .env.example .env
docker compose up -d

echo ""
echo "Dify started. Open http://localhost/install to finish setup."
echo "Then configure KnowLage AI engine address: http://127.0.0.1/v1"
