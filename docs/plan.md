# Einkaufli – Project Plan (Modul 321)

> Based on `Auftrag.md`. Deadline: **Tue 05.01.2027, 23:59** (last push to `main` + tag `abgabe`).
> Code talks: Fridays 08.01. / 15.01. / 22.01. / 29.01.2027 (offline, no AI, ~15 min, 70 % of the grade).

## 1. Idea

**Einkaufli** is a small supermarket webshop. The customer browses groceries, puts them in the cart, picks a delivery slot and orders. The order reserves stock in the warehouse via Kafka.

## 2. Services

| Service | Job | DB | Talks to |
|---|---|---|---|
| `gateway` | Single entry point, routing, auth (week 15) | – | all via Eureka (`lb://...`) |
| `discovery` | Eureka server | – | – |
| `product-service` | Groceries: name, category, price, unit | PostgreSQL | – |
| `cart-service` | Add/remove items, total | PostgreSQL (or Redis, if you want to justify "temporary data") | Feign → product (price) |
| `order-service` | Create order, status | PostgreSQL | Feign → cart, Feign → delivery (**Circuit Breaker**), Kafka producer `order-created` |
| `inventory-service` | Stock + reservations | PostgreSQL | Kafka consumer `order-created`, producer `stock-reserved` |
| `delivery-service` | Delivery slots (e.g. "Mo 18–20 Uhr") | PostgreSQL | – |
| `frontend` | Product list, cart, checkout, order status | – | Gateway only |
| `e2e-tests` | REST Assured + Awaitility, order flow through gateway | – | Gateway only |

**Order flow:** Frontend → Gateway → order-service → (Feign) cart-service reads the cart → (Feign + CB) delivery-service books a slot → order saved → Kafka `order-created` → inventory-service reserves stock → Kafka `stock-reserved` → order status = `CONFIRMED`.

**Fallback:** if delivery-service is down or slow, the order is still created with status `SLOT_PENDING` ("Lieferfenster wird später bestätigt"). This is exactly what station 2 of the code talk will test.

## 3. Tech stack

The assignment only requires Java 17+, Spring Boot, Docker/Docker Compose and Git. Suggested:

- **Backend:** Java 21, Spring Boot 3, Maven multi-module (`./mvnw verify` runs everything)
- **Spring Cloud:** Gateway, Netflix Eureka, OpenFeign, Resilience4j (Circuit Breaker)
- **Messaging:** Kafka (in KRaft mode, no Zookeeper)
- **DB:** PostgreSQL, one container per service (or one container with separate databases)
- **API docs:** springdoc-openapi (Swagger UI)
- **Auth (week 15):** Spring Security at the gateway, e.g. JWT or Basic Auth
- **Monitoring (week 16):** Actuator + Prometheus + Grafana
- **Frontend:** React + Vite (keep it simple)
- **Tests:** JUnit 5, AssertJ, Mockito, MockMvc, Testcontainers, WireMock, REST Assured, Awaitility, JaCoCo

## 4. Who does what

Each person **owns** services and writes their code and tests, then reviews the other person's PRs. In the code talk you can be asked about *any* part of the code, so read every PR carefully.

| Ali | Fabian |
|---|---|
| `discovery` + `gateway` (incl. auth) | `product-service` |
| `cart-service` | `inventory-service` (Kafka consumer) |
| `order-service` (Feign, CB, Kafka producer) | `delivery-service` + CB fallback test (WireMock) |
| `e2e-tests` | `frontend` |
| `docs/testing.md` | `docker-compose.yml`, monitoring (Prometheus/Grafana) |
| Shared: `README.md`, `docs/architektur.md`, `docs/arbeitsweise.md` | |

Swap parts if you like, but keep it roughly 50/50 in **code and tests**, because the teacher checks the Git history.

## 5. Schedule

### Fr 11.12 – So 13.12: Teil 1
- [ ] Invite the teacher to the repo (read access)
- [ ] Commit `docs/architektur.md` and `docs/arbeitsweise.md`
- [ ] Set up the Maven multi-module skeleton for all services
- [ ] `docker compose up` starts Postgres, Kafka, Eureka and the Gateway

### Mo 14.12 – Do 17.12: Core services
- [ ] product-service: CRUD, Swagger, unit tests, integration test (Fabian)
- [ ] cart-service: CRUD, Swagger, unit tests, integration test (Ali)
- [ ] inventory-service: CRUD, Swagger, unit tests, integration test (Fabian)
- [ ] delivery-service: CRUD, Swagger, unit tests, integration test (Fabian)

### Fr 18.12: Order flow (week 16 class)
- [ ] order-service with Feign to cart and delivery (Ali)
- [ ] Kafka: `order-created` and `stock-reserved` between order and inventory
- [ ] Auth at the gateway, plus tests for protected endpoints (Ali)

### Sa 19.12 – Mi 23.12: Resilience and UI
- [ ] Circuit Breaker and fallback, plus a WireMock fallback test
- [ ] Frontend shows the whole order flow (Fabian)
- [ ] Actuator, Prometheus and Grafana (Fabian)

### Do 24.12 – So 27.12: Holidays (light)
- [ ] Edge-case tests: empty cart, missing product, quantity ≤ 0, not enough stock

### Mo 28.12 – Mi 30.12: E2E
- [ ] `e2e-tests` green against `docker compose up` (Ali)
- [ ] JaCoCo report for each service

### Do 31.12 – Sa 02.01: Polish
- [ ] Deliberate-bug check: at least one test turns red
- [ ] Docs and README up to date
- [ ] Offline test: WiFi off, `docker compose up`, all tests green

### So 03.01 – Di 05.01: Buffer and submit
- [ ] Last push to `main`
- [ ] Set and push the `abgabe` tag **before 23:59 on 05.01**

### After 05.01: Code-talk prep
- [ ] Run `docker compose pull` and `./mvnw verify` once more
- [ ] Practise drawing the order flow from memory
- [ ] Explain each other's code to each other

## 6. Git rules (from the assignment)

- Each of you commits under your **own name and email**. For pair programming, add `Co-authored-by: Name <email>`.
- Work on `feature/<service-or-topic>` branches, open a PR, and the **other** person reviews and merges it. **No squash merges.**
- Commit small and often, all the way to the deadline. Don't dump one big commit at the end.
- Only merge to `main` when all tests are green.
- Never force-push, rebase `main` or move the `abgabe` tag. Keep the teacher's access until the final grade.

## 7. Deliverables checklist

- [ ] `README.md`: start guide (`docker compose up`), command for all tests and the E2E test, names of both authors
- [ ] `docs/architektur.md`: definition, services, sketch, DB choice and reasons
- [ ] `docs/testing.md`: strategy, order flow as a test case, which parts were made with AI and how they were tested, JaCoCo
- [ ] `docs/arbeitsweise.md`: task split, Git workflow, AI-agent workflow, review
- [ ] Gateway, Eureka, Kafka, Circuit Breaker + fallback, frontend, cart + 3–4 more services
- [ ] Unit and integration tests in every service, plus a CB fallback test and an E2E test
- [ ] Swagger for every service
- [ ] Deliberate-bug check done
- [ ] Offline test done
- [ ] Tag `abgabe` pushed
