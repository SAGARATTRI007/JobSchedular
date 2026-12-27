#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo "Starting Distributed Job Scheduler stack (PostgreSQL, Redis, Kafka, Scheduler)..."
docker compose -f "$PROJECT_ROOT/docker/docker-compose.yml" up -d --build

echo "Waiting for scheduler API to become available on http://localhost:8080..."
echo "Dashboard can be started with: cd dashboard && npm install && npm run dev"
