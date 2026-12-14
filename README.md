# BloodLink – Microservices (Running Project, Phase 2)

Advanced Software Engineering (ICTS 6302), Islamic University of Gaza
Student: Khalil Abdelfattah Kak (120260269), Instructor: Dr. Abdelkareem Alashqar

BloodLink is a blood bank platform for blood-component inventory and hospital blood requests.
This repository implements part of it as Spring Boot microservices, deployed with Docker Desktop.

## Architecture

```
Client ──► API Gateway :8080 ──► inventory-service :8081 ──► inventory-db (PostgreSQL)
                │          └──► request-service   :8082 ──► request-db   (PostgreSQL)
                │                        │
                │                        └── REST (http://inventory-service) ──► inventory-service
                ▼
   Discovery Server (Eureka) :8761      Config Server :8888 (config for every service)
```

| Module | Port | Role |
|---|---|---|
| `config-server` | 8888 | Spring Cloud Config Server (native profile, files in `src/main/resources/config-repo`) |
| `discovery-server` | 8761 | Eureka service registry |
| `api-gateway` | 8080 | Spring Cloud Gateway, routes `/api/inventory/**` and `/api/requests/**` |
| `inventory-service` | 8081 | Blood units and their status (owns `inventory_db`) |
| `request-service` | 8082 | Hospital blood requests (owns `request_db`), reads stock from inventory-service |

Each business service has its own PostgreSQL database (database-per-service).
Request Service never reads the inventory database; it calls Inventory Service over REST,
using a `@LoadBalanced` `RestTemplate` that resolves `http://inventory-service` through Eureka.

Stack: Java 21, Spring Boot 3.4.5, Spring Cloud 2024.0.1, PostgreSQL 16, Docker Compose.

## Run with Docker Desktop

Docker Desktop runs Maven and the JDK inside the build containers.
All published ports bind to `127.0.0.1` on the host. The database credentials in Compose
are local demo defaults. Use fictional data only. This coursework build has no authentication.

```bash
docker compose up -d --build
docker compose ps
```

Allow about a minute for the Eureka registry and the local service caches to refresh.
Open the dashboard and check that API-GATEWAY, INVENTORY-SERVICE and REQUEST-SERVICE are UP.
The two gateway links below should then return JSON.

- Eureka dashboard: http://localhost:8761
- Inventory via the gateway: http://localhost:8080/api/inventory/units
- Requests via the gateway: http://localhost:8080/api/requests

On Windows, run this read-only check from PowerShell after starting Compose.
It waits for service registration, checks the configuration and gateway routes,
and verifies the live inventory lookup if a hospital request exists.

```powershell
.\scripts\check-demo.ps1
```

All seven containers use `restart: unless-stopped`. To pause the project, run
`docker compose stop`. Resume with `docker compose up -d`. To remove containers
while keeping both named database volumes, run `docker compose down`.

If image downloads time out on a slow connection, build one service at a time:

```bash
docker compose build config-server
docker compose build discovery-server
docker compose build inventory-service
docker compose build request-service
docker compose build api-gateway
docker compose up -d
```

## API (all through the gateway, http://localhost:8080)

### Inventory Service

F05 covers unit registration and a single screening result. F06 supports the
filters below and a stock count. Location filters, unit movement history and
low-stock alerts are planned. A unit code is trimmed before validation and the
uniqueness check. Reusing a registered code returns HTTP 409.

| Method | Path | Description |
|---|---|---|
| GET | `/api/inventory/units?bloodGroup=&component=&status=` | Read: list units (filters optional), soonest expiry first |
| GET | `/api/inventory/units/{id}` | Read: one unit |
| POST | `/api/inventory/units` | Create: register a unit (starts as `AWAITING_SCREENING`) |
| POST | `/api/inventory/units/{id}/screening` | Record screening result (`AVAILABLE` or `DISCARDED`) |
| GET | `/api/inventory/availability?bloodGroup=&component=` | Read: allocatable stock count |

### Request Service

F07 covers submission and the stock snapshot. F08 covers listing and filtering
the queue, reading the current status and checking live stock. Requests start as
`SUBMITTED`. Status transitions, allocations and clarification messages are planned.
Both create endpoints return a relative `Location` path that works through the gateway.

| Method | Path | Description |
|---|---|---|
| GET | `/api/requests?status=` | Read: request queue, newest first |
| GET | `/api/requests/{id}` | Read: one request |
| POST | `/api/requests` | Create: submit a request; stock is checked in Inventory Service |
| GET | `/api/requests/{id}/availability` | Read: live stock for a request, fetched from Inventory Service |

Values: blood groups `A_POS A_NEG B_POS B_NEG AB_POS AB_NEG O_POS O_NEG`;
components `WHOLE_BLOOD RED_CELLS PLASMA PLATELETS`; urgency `ROUTINE URGENT EMERGENCY`.

### Examples

```bash
# Read units
curl "http://localhost:8080/api/inventory/units?bloodGroup=O_NEG"

# Create a unit
curl -X POST http://localhost:8080/api/inventory/units -H "Content-Type: application/json" \
  -d '{"unitCode":"BU-0100","bloodGroup":"A_NEG","component":"RED_CELLS","volumeMl":280,
       "collectionDate":"2026-11-21","expiryDate":"2027-01-02","storageLocation":"Fridge-R"}'

# Create a hospital request (Request Service calls Inventory Service)
curl -X POST http://localhost:8080/api/requests -H "Content-Type: application/json" \
  -d '{"hospitalName":"Al-Shifa Hospital","requestedBy":"Sara Mansour","bloodGroup":"O_NEG",
       "component":"RED_CELLS","unitsRequested":2,"urgency":"URGENT"}'

# Live stock check for request 1 (service-to-service REST call)
curl http://localhost:8080/api/requests/1/availability
```

Inventory Service seeds 10 sample units on first start.
