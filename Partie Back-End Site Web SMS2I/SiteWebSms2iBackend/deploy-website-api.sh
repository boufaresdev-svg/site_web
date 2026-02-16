#!/bin/bash
set -e

APP_DIR="$HOME/website-sms2i"

echo "==> Deploying SMS2I Website Backend..."

cd $APP_DIR

echo "==> Reset repo..."
git reset --hard

echo "==> Pull latest..."
git pull

echo "==> Build JAR..."
# Check if mvnw exists, otherwise use mvn
if [ -f "./mvnw" ]; then
    chmod +x ./mvnw
    ./mvnw clean package -DskipTests
else
    echo "Maven wrapper not found, using system mvn..."
    mvn clean package -DskipTests
fi

echo "==> Stop and remove old containers..."
docker compose down

echo "==> Build and start with docker compose..."
docker compose up --build -d

echo "==> Wait for application to start..."
sleep 15

echo "==> Check container status..."
docker compose ps

echo "==> Check application logs..."
docker compose logs --tail 20

echo "==> Deployment complete!"
echo "==> Application should be available at http://your-server:8081"