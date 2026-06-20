#!/usr/bin/env bash
set -euo pipefail
PKG=${1:-}
if [ -z "$PKG" ]; then
  echo "Usage: ./upgrade.sh <upgrade-package.zip>"
  exit 1
fi
echo "[upgrade] reserved upgrade with package: $PKG"
echo "[upgrade] TODO: stop service, backup, apply package, run SQL migrations, restart"
