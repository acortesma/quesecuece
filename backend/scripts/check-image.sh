#!/usr/bin/env bash
# Starts the given image against a disposable PostgreSQL and checks that it becomes healthy.
# AOTMode=on makes the JVM fail when it cannot use the AOT cache. In production it would
# start anyway, only slower, and nobody would notice.
set -euo pipefail

image=${1:?Usage: check-image.sh <image>}
name=check-image-$$
port=9090

cleanup() {
  docker rm --force --volumes "$name-app" "$name-db" > /dev/null 2>&1 || true
  docker network rm "$name" > /dev/null 2>&1 || true
}
trap cleanup EXIT

docker network create "$name" > /dev/null
docker run --detach --name "$name-db" --network "$name" \
  --env POSTGRES_PASSWORD=check postgres:18-alpine > /dev/null

for _ in {1..60}; do
  docker exec "$name-db" pg_isready --host 127.0.0.1 --quiet && break
  sleep 0.5
done

# A port other than the default one proves that PORT, set by Cloud Run, is honored.
docker run --detach --name "$name-app" --network "$name" --memory 1g \
  --publish "127.0.0.1::$port" \
  --env PORT=$port \
  --env JDK_JAVA_OPTIONS=-XX:AOTMode=on \
  --env SPRING_DATASOURCE_URL="jdbc:postgresql://$name-db:5432/postgres" \
  --env SPRING_DATASOURCE_USERNAME=postgres \
  --env SPRING_DATASOURCE_PASSWORD=check \
  "$image" > /dev/null

for _ in {1..120}; do
  [ "$(docker inspect --format '{{.State.Running}}' "$name-app")" = true ] || break
  address=$(docker port "$name-app" "$port" 2> /dev/null | head -n 1) || break
  if curl --silent --fail --max-time 2 --output /dev/null "http://$address/actuator/health"; then
    docker logs "$name-app" 2>&1 | grep 'Started ' || true
    echo "OK: $image is healthy and uses the AOT cache"
    exit 0
  fi
  sleep 0.5
done

docker logs "$name-app" 2>&1 | tail -n 50
echo "FAILED: $image did not become healthy" >&2
exit 1
