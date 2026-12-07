# FlashMart

A high-concurrency ticketing platform built with **Spring Boot, Redis, and Kafka** — designed to sell 100,000 tickets in seconds with **zero oversell**.

## Status
✅ Phase 0 complete — project setup, Postgres + Redis via Docker Compose, health checks

## Tech stack
- Java 21, Spring Boot 4
- PostgreSQL 17, Redis 8
- Docker Compose

## Run locally
**Prerequisites:** Java 21, Docker Desktop

```bash
# 1. Start Postgres and Redis
docker compose up -d

# 2. Run the app
./mvnw spring-boot:run
```

Then open:
- http://localhost:8080/actuator/health — Postgres and Redis status
- http://localhost:8080/api/ping — test endpoint (writes to Postgres, increments a Redis counter)

## Roadmap
- [x] Phase 0 — Setup
- [ ] Phase 1 — Flash sale that never oversells (Redis Lua, locking, load testing)
- [ ] Phase 2 — Virtual waiting room and seat holds
- [ ] Phase 3 — Microservices with Kafka and the saga pattern
- [ ] Phase 4 — Observability (Prometheus, Grafana, tracing)
- [ ] Phase 5 — AI incident copilot
- [ ] Phase 6 — Deploy to AWS with Terraform and CI/CD
