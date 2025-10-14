#!/bin/bash

echo "======================================"
echo "Stopping Spring Boot API + React Frontend"
echo "======================================"

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_ROOT/deploy/docker-compose"

echo "Stopping Docker Compose services..."
docker-compose down -v

echo ""
echo "✅ All services stopped!"
echo ""
echo "📋 To remove volumes (database data), run:"
echo "   cd deploy/docker-compose && docker-compose down -v"