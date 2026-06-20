#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
BACKUP_DIR="${ROOT_DIR}/data/backup"
mkdir -p "${BACKUP_DIR}"
STAMP=$(date +%Y%m%d_%H%M%S)
echo "[backup] reserved backup job ${STAMP}"
echo "[backup] TODO: mysqldump knowl_db > ${BACKUP_DIR}/db_${STAMP}.sql"
echo "[backup] TODO: tar upload directory into ${BACKUP_DIR}/files_${STAMP}.tar.gz"
