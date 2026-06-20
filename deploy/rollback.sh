#!/usr/bin/env bash
set -euo pipefail
BACKUP=${1:-}
if [ -z "$BACKUP" ]; then
  echo "Usage: ./rollback.sh <backup-id-or-path>"
  exit 1
fi
echo "[rollback] reserved rollback from: $BACKUP"
