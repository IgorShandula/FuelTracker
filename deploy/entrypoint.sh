#!/usr/bin/env sh
set -euo pipefail

APP_AUTH_JWTSECRET=$(openssl rand -hex 32)

echo "Starting application..."
echo "Java opts: ${JAVA_OPTS:-}"
echo "Args: $*"

# Default JAR path
JAR_FILE="app.jar"

if [ ! -f "$JAR_FILE" ]; then
  echo "Error: $JAR_FILE not found" >&2
  exit 1
fi

# Allow passing extra runtime args (e.g. container CMD)
exec java ${JAVA_OPTS:-} -jar "$JAR_FILE" "$@"
