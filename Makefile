.PHONY: up down build run logs ps restart clean help rundb

COMPOSE = docker compose -f docker/docker-compose.yml

help:
	@echo "Available commands:"
	@echo "  make run      — build image and start all services (first time)"
	@echo "  make up       — start all services (uses cached image)"
	@echo "  make down     — stop all services"
	@echo "  make build    — rebuild the application image"
	@echo "  make logs     — follow logs from all services"
	@echo "  make ps       — show running containers status"
	@echo "  make restart  — restart all services"
	@echo "  make clean    — stop all services and remove volumes"
	@echo "  make rundb    — run only db"

run:
	$(COMPOSE) up -d --build

up:
	$(COMPOSE) up -d

down:
	$(COMPOSE) down

build:
	$(COMPOSE) build --no-cache

logs:
	$(COMPOSE) logs -f

ps:
	$(COMPOSE) ps

restart:
	$(COMPOSE) restart

clean:
	$(COMPOSE) down -v --remove-orphans
rundb:
	$(COMPOSE) up -d postgres
