#!/bin/bash

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_ROOT/deploy/docker-compose"

if [ "$1" == "app" ] || [ "$1" == "backend" ]; then
    echo "Showing backend logs..."
    docker-compose logs -f app
elif [ "$1" == "frontend" ] || [ "$1" == "ui" ]; then
    echo "Showing frontend logs..."
    docker-compose logs -f frontend
elif [ "$1" == "db" ] || [ "$1" == "postgres" ]; then
    echo "Showing PostgreSQL logs..."
    docker-compose logs -f postgres
else
    echo "Showing all logs..."
    echo "Tip: Use './logs.sh [app|frontend|db]' to view specific logs"
    docker-compose logs -f
fi