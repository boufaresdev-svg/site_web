# Docker Compose Commands Cheat Sheet

## Build and start the application
docker-compose up --build

## Start in background (detached mode)
docker-compose up -d

## Stop the application
docker-compose down

## View logs
docker-compose logs -f sms2i-backend

## Rebuild and restart
docker-compose down && docker-compose up --build

## Check status
docker-compose ps

## Remove everything (containers, networks, volumes)
docker-compose down -v

## Build only (without starting)
docker-compose build

## Access container shell
docker-compose exec sms2i-backend /bin/bash