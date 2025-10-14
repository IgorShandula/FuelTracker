Docker Compose Setup for Spring Boot API

This directory contains the Docker Compose configuration to run the Spring Boot User Management API with PostgreSQL database.

PREREQUISITES

- Docker Engine 20.10+
- Docker Compose 2.0+

QUICK START

1. Navigate to this directory:

   cd deploy/docker-compose

2. Start the application:

   docker-compose up -d

3. Check the logs:

   docker-compose logs -f

4. Access the API:
    - API Base URL: http://localhost:8080
    - Health Check: http://localhost:8080/actuator/health (if actuator is enabled)
    - Users API: http://localhost:8080/api/v1/users

CONFIGURATION

Edit the .env file to customize the database credentials and other settings:

POSTGRES_DB=userdb
POSTGRES_USER=admin
POSTGRES_PASSWORD=admin123

AVAILABLE COMMANDS

Start services:
docker-compose up -d

Stop services:
docker-compose down

Stop and remove volumes (WARNING: deletes all data):
docker-compose down -v

View logs:
All services:
docker-compose logs -f

Specific service:
docker-compose logs -f app
docker-compose logs -f postgres

Rebuild and restart:
docker-compose up -d --build

Check service status:
docker-compose ps

DATABASE ACCESS

Using psql CLI:
docker-compose exec postgres psql -U admin -d userdb

Using external client:
- Host: localhost
- Port: 5432
- Database: userdb
- Username: admin
- Password: admin123

API TESTING

Create a user:
curl -X POST http://localhost:8080/api/v1/users \
-H "Content-Type: application/json" \
-d '{
"firstName": "John",
"lastName": "Doe",
"email": "john.doe@example.com",
"department": "Engineering"
}'

Get all users:
curl http://localhost:8080/api/v1/users

Get user by ID:
curl http://localhost:8080/api/v1/users/1

Update user:
curl -X PUT http://localhost:8080/api/v1/users/1 \
-H "Content-Type: application/json" \
-d '{
"firstName": "John",
"lastName": "Smith",
"email": "john.smith@example.com",
"department": "Engineering"
}'

Delete user:
curl -X DELETE http://localhost:8080/api/v1/users/1

Filter by department:
curl http://localhost:8080/api/v1/users?department=Engineering

TROUBLESHOOTING

Application won't start:
1. Check if PostgreSQL is ready:
   docker-compose logs postgres

2. Check application logs:
   docker-compose logs app

Port already in use:
If port 8080 or 5432 is already in use, modify the ports in docker-compose.yml:

ports:
- "8081:8080"  # Change external port

Reset everything:
docker-compose down -v
docker-compose up -d --build

DEVELOPMENT MODE

For development with live reload, you can mount the source code:

volumes:
- ../../src:/app/src

Note: This requires additional configuration for hot reload.

PRODUCTION CONSIDERATIONS

For production deployment:
1. Use strong passwords (change .env file)
2. Use Docker secrets instead of environment variables
3. Configure proper logging
4. Set up monitoring and health checks
5. Use external volume backups for PostgreSQL data
6. Configure resource limits:

deploy:
resources:
limits:
cpus: '2'
memory: 2G
reservations:
cpus: '1'
memory: 1G