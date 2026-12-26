#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

echo "[KOMA CLIENT 4.0] Checking JDK 8..."
if ! java -version 2>&1 | grep -q '1.8.'; then
  echo "ERROR: Java 8 (JDK 1.8) is required to compile Forge 1.8.9."
  exit 1
fi

./gradlew setupDecompWorkspace build
echo "BUILD COMPLETE: build/libs/koma-client-1.8.9-4.0.0.jar"
