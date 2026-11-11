#!/usr/bin/env sh
set -eu

# If a Docker secret is mounted, use it to set SPRING_DATASOURCE_PASSWORD.
# This keeps secrets out of compose env vars.
if [ -f "/run/secrets/db-password" ]; then
  export SPRING_DATASOURCE_PASSWORD="$(cat /run/secrets/db-password)"
fi

exec java ${JAVA_OPTS:-} -jar /app/app.jar

