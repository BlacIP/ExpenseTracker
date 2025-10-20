#!/bin/bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ ! -f "$ROOT_DIR/.env" ]; then
  echo ".env file not found at $ROOT_DIR/.env" >&2
  exit 1
fi

echo "Loading environment from .env"
set -a
source "$ROOT_DIR/.env"
set +a

cd "$ROOT_DIR"
echo "Starting Spring Boot application..."
mvn spring-boot:run "$@"
