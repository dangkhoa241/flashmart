# 🎟️ FlashMart

**A high-concurrency ticketing platform that survives 100,000 fans hitting "Buy" at the same second — with zero tickets oversold.**

Built with Java 21, Spring Boot 4, Redis, and Kafka. Developed in public, one phase at a time.

> 🚧 **Status:** Phase 0 complete (project setup). This README describes the full design; features are marked ✅ done or 🔜 planned.

---

## 💡 The problem

Every big concert sale has the same story: the site crashes, tickets get sold twice, and bots buy everything in seconds.

The hard part isn't building a "Buy" button. It's what happens when **100,000 requests arrive at once for 1,000 seats**:

- **Overselling** — two requests read "1 seat left" at the same time, and both succeed.
- **Crashes** — the database can't handle the write spike.
- **Bots and scalpers** — scripts grab tickets faster than real fans.
- **Partial failures** — payment dies halfway, and a seat is stuck in limbo.

FlashMart is my attempt to solve each of these the way real ticketing and e-commerce systems do.

---

## ✨ Key features

| Feature | How it works | Status |
|---|---|---|
| **Zero oversell** | Atomic stock deduction with a Redis Lua script — check and subtract in one step | 🔜 Phase 1 |
| **Idempotent purchases** | `Idempotency-Key` header, so a double-click never creates two orders | 🔜 Phase 1 |
| **Rate limiting** | Per-user limits in Redis to slow down bots | 🔜 Phase 1 |
| **Virtual waiting room** | Redis sorted-set queue with live "You are #4,382 in line" updates over WebSockets | 🔜 Phase 2 |
| **Seat holds** | Seats are held with a Redis TTL and released automatically if unpaid after 5 minutes | 🔜 Phase 2 |
| **Event-driven microservices** | Services communicate through Kafka events | 🔜 Phase 3 |
| **Saga pattern** | If payment fails, compensating events release the seat — no stuck orders | 🔜 Phase 3 |
| **Resilience** | Circuit breakers, retries, and dead-letter queues with Resilience4j | 🔜 Phase 3 |
| **Observability** | Metrics, dashboards, and distributed tracing | 🔜 Phase 4 |
| **AI incident copilot** | Summarizes outages in plain English from logs and metrics (Llama API), kept out of the purchase path | 🔜 Phase 5 |

---

## 🏗️ Architecture (target design)

```mermaid
flowchart LR
    U[Fans / Bots] --> GW[API Gateway<br/>JWT · rate limiting]
    GW --> US[User Service]
    GW --> INV[Inventory Service]
    GW --> ORD[Order Service]

    INV <--> R[(Redis<br/>stock · queue · holds)]
    ORD --> PG[(PostgreSQL)]

    INV -- OrderRequested --> K{{Kafka}}
    K --> ORD
    ORD -- PaymentRequested --> K
    K --> PAY[Payment Service]
    PAY -- PaymentSucceeded / Failed --> K
    K --> NOTI[Notification Service]
    K --> AI[AI Ops Service]
```

### What happens when someone clicks "Buy"

1. The **Gateway** checks the user's JWT and rate limit.
2. The **Inventory Service** runs a Redis Lua script that checks stock and subtracts one in a single atomic step.
3. It publishes an `OrderRequested` event to **Kafka** and responds immediately.
4. The **Order Service** saves the order, and the **Payment Service** charges it.
5. If payment fails, a compensating event **puts the seat back** (saga pattern).
6. The **Notification Service** sends the confirmation.

**Design rule:** nothing slow (database writes, AI calls, emails) sits in the hot path of the "Buy" request.

---

## 📊 Benchmarks

Load tested with [k6](https://k6.io/). Results will be filled in as each phase ships.

| Version | Requests | Tickets | Oversold | Throughput |
|---|---|---|---|---|
| Naive (database update) | — | — | TBD | TBD |
| Database locking | — | — | TBD | TBD |
| Redis Lua (atomic) | — | — | TBD | TBD |

---

## 🛠️ Tech stack

| Area | Technology |
|---|---|
| Language & framework | Java 21, Spring Boot 4, Spring Data JPA |
| Database | PostgreSQL 17 |
| Cache, queue, locks | Redis 8 |
| Messaging | Apache Kafka *(Phase 3)* |
| Microservices | Spring Cloud Gateway, Resilience4j *(Phase 3)* |
| Observability | Spring Boot Actuator, Prometheus, Grafana, OpenTelemetry *(Phase 4)* |
| AI | Llama API *(Phase 5)* |
| Testing | JUnit 5, Mockito, Testcontainers, k6 |
| Infrastructure | Docker Compose, AWS EC2, Terraform, GitHub Actions *(Phase 6)* |

---

## 🚀 Run locally

**Prerequisites:** Java 21 and Docker Desktop.

```bash
# 1. Start PostgreSQL and Redis
docker compose up -d

# 2. Run the application
./mvnw spring-boot:run
```

Then open:

- **Health check:** http://localhost:8080/actuator/health — shows PostgreSQL and Redis status
- **Test endpoint:** http://localhost:8080/api/ping — saves a row in PostgreSQL and increments a Redis counter

| Service | Port on your machine |
|---|---|
| Spring Boot app | 8080 |
| PostgreSQL | 5432 |
| Redis | 6380 |

---

## 📁 Project structure

The code is organized **by feature** rather than by layer, which makes it easier to split into microservices later.

```
src/main/java/com/khoa/flashmart/
├── FlashmartApplication.java
└── ping/                     # connectivity test feature
    ├── PingController.java
    ├── PingLog.java
    └── PingLogRepository.java
```

---

## 🗺️ Roadmap

- [x] **Phase 0 — Setup:** Spring Boot 4, PostgreSQL and Redis with Docker Compose, Actuator health checks
- [ ] **Phase 1 — A flash sale that never oversells:** naive version → database locking → Redis Lua, measured with k6; idempotency keys, rate limiting, Testcontainers tests
- [ ] **Phase 2 — Waiting room and seat holds:** Redis sorted-set queue, WebSocket position updates, TTL-based holds
- [ ] **Phase 3 — Microservices:** Gateway, User, Inventory, Order, Payment, and Notification services; Kafka, saga, outbox pattern, Resilience4j
- [ ] **Phase 4 — Observability and chaos testing:** Prometheus, Grafana, tracing; kill the Payment Service mid-sale and watch the system recover
- [ ] **Phase 5 — AI:** an incident copilot that explains outages in plain English
- [ ] **Phase 6 — Ship:** Terraform, AWS EC2, GitHub Actions CI/CD, demo video, and a public "live drop"

---

## 👤 Author

**Khoa Tran** — M.S. Computer Science, University of the Pacific

Questions or feedback? Open an issue or connect with me on [LinkedIn](https://www.linkedin.com/in/dangkhoa241).
