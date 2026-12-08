#!/bin/bash
set -euo pipefail

ACCION="${1:-base}"
cd /opt/cotizaviaje

case "$ACCION" in
  base)
    docker compose up -d --build --no-deps cotizaviaje-db
    docker compose up -d --build --no-deps cotizaviaje-proxy
    ;;
  test)
    docker compose up -d --build --no-deps cotizaviaje-back-test cotizaviaje-front-test
    ;;
  prod)
    docker compose up -d --build --no-deps cotizaviaje-back-prod cotizaviaje-front-prod
    ;;
  *)
    echo "Uso: deploy.sh base|test|prod"
    exit 1
    ;;
esac
