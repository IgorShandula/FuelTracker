#!/bin/bash

echo "======================================"
echo "Starting Spring Boot API + React Frontend"
echo "======================================"

# Get the absolute path to the project root
PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"

echo "Project root: $PROJECT_ROOT"

# Navigate to project root
cd "$PROJECT_ROOT"

# Check if frontend exists
if [ ! -d "frontend" ]; then
    echo "❌ Frontend directory not found!"
    echo "Please create the frontend first."
    exit 1
fi

# Check if frontend dependencies are installed
if [ ! -d "frontend/node_modules" ]; then
    echo ""
    echo "📦 Installing frontend dependencies..."
    cd "$PROJECT_ROOT/frontend"
    npm install
    if [ $? -ne 0 ]; then
        echo "❌ Failed to install frontend dependencies!"
        exit 1
    fi
    cd "$PROJECT_ROOT"
fi

# Build the backend application
echo ""
echo "Step 1: Building the backend application..."
"$PROJECT_ROOT/gradlew" clean build -x test

if [ $? -ne 0 ]; then
    echo "❌ Backend build failed!"
    exit 1
fi

echo "✅ Backend build successful!"

# Navigate to docker-compose directory
cd "$PROJECT_ROOT/deploy/docker-compose"

# Start docker compose
echo ""
echo "Step 2: Starting Docker Compose services..."
docker-compose up -d --build

if [ $? -ne 0 ]; then
    echo "❌ Docker Compose failed to start!"
    exit 1
fi

echo ""
echo "✅ Docker Compose started successfully!"
echo ""
echo "======================================"
echo "Services:"
echo "  - PostgreSQL: localhost:5432"
echo "  - Spring Boot API: http://localhost:8080"
echo "  - React Frontend: http://localhost:3000"
echo "======================================"
echo ""
echo "Waiting for services to be healthy..."

# Wait for services to be healthy
sleep 15

# Check service health
echo ""
echo "Checking service status..."
docker-compose ps

echo ""
echo "======================================"
echo "✅ All services are running!"
echo "======================================"
echo ""
echo "🌐 Open your browser and visit:"
echo "   Frontend: http://localhost:3000"
echo "   Backend API: http://localhost:8080/api/v1/users"
echo ""
echo "📋 Useful commands:"
echo "   View logs: ./logs.sh"
echo "   Test API: ./test.sh"
echo "   Stop services: ./stop.sh"
echo ""