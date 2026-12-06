# SEG 3102 CAR-HMS project: Group 4

## Project overview

The CAR-HMS is a web-based hiking event management system designed to help the Cairn Hiking Club organize hikes and manage hike participation. 

This repository holds the group's work on the Cairn Hiking Event Management System (CAR-HMS).

For more information about the CAR-HMS, please consult the initial requirements document (CAR-Req-01).

## Team members

| Name | GitHub username |
|---|---|
| Savini Welihinda |savini847 |
| Emily Jette |emilyjette |
| Nicole Ao |ncol488 |
| Keno Obuwoma |oobuw041 |
| Tristan Lauter |tristan017 |

## Running the application

### With Docker Compose (recommended)

Requirements: Docker with Compose v2.

```bash
cp .env.example .env        # optional: the defaults work without a .env file
docker compose up --build
```

| Container | What it runs | Reached at |
|---|---|---|
| `frontend` | Angular app served by nginx; forwards `/api/*` to the backend | http://localhost:4200 |
| `backend` | Spring Boot (Kotlin) REST API | http://localhost:8080 (health: `/actuator/health`) |
| `db` | PostgreSQL 17, data kept in the `db-data` volume | internal only (not published to the host) |

Compose starts `db` first, then `backend` once the database is healthy, then `frontend` once the backend is healthy. On first start the backend creates the schema and the test data below with Flyway.

If port 8080 or 4200 is already used on your machine, set `BACKEND_PORT` or `FRONTEND_PORT` in `.env`.

To start again from an empty database (deletes all data, then re-seeds the test accounts):

```bash
docker compose down -v
docker compose up --build
```

### Backend only, without Docker

Requirements: JDK 25 and a PostgreSQL database (default: `jdbc:postgresql://localhost:5432/carhms`, user and password `carhms`; override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

```bash
cd hikingsystem
./gradlew bootRun
```

### Frontend in development mode

Requirements: Node 22 or 24 (the Angular CLI does not support odd-numbered versions such as 23), and the backend running on port 8080.

```bash
cd frontend
npm ci
npm start
```

The app runs at http://localhost:4200 and reloads on changes. Requests to `/api/*` are forwarded to http://localhost:8080 (see `frontend/proxy.conf.json`), the same way nginx does in Docker, so the frontend always calls relative `/api/...` URLs.

### Tests

```bash
cd hikingsystem
./gradlew test
```

This runs the Cucumber contracts (`src/test/resources/contracts`, which use the in-memory stubs and need no database) and the Spring tests, which use an in-memory H2 database with the same Flyway migrations.

Frontend unit tests:

```bash
cd frontend
npm test
```


## Manual scheduler triggers

The Close Hike and Send Hike Reminder use cases are normally triggered automatically by Spring schedulers.

For testing and demonstrations, an administrator can trigger them manually through the following endpoints.

### Close expired hikes

```bash
curl -X POST \
  -u admin@carhms.example:Admin#2026 \
  http://localhost:8080/api/admin/triggers/close-hikes
```

### Send Hike Reminders

```bash
curl -X POST \
  -u admin@carhms.example:Admin#2026 \
  http://localhost:8080/api/admin/triggers/hike-reminders
```

## Test accounts

| Role | Email | Password | Notes |
|---|---|---|---|
| Administrator | `admin@carhms.example` | `Admin#2026` | No hiker profile |
| Hiking organizer | `organizer@carhms.example` | `Organizer#2026` | Expert hiker, organizer level, leader certification valid 2026-01-01 to 2028-12-31 |
| Hiker | `hiker@carhms.example` | `Hiker#2026` | Intermediate, active membership |
| Hiker | `hiker2@carhms.example` | `Hiker#2026` | Beginner, active membership (useful for waitlist demos) |

Passwords are stored as BCrypt hashes (`hikingsystem/src/main/resources/db/migration/common/V2__seed_test_accounts.sql`).

## Invitation codes

Each code can register one hiker. A code stays valid if the registration fails and is deactivated when a registration succeeds.

| Code | State |
|---|---|
| `CAIRN-2026-0001` | Unused |
| `CAIRN-2026-0002` | Unused |
| `CAIRN-2026-0003` | Unused |
| `CAIRN-2026-0004` | Unused |
| `CAIRN-2026-0005` | Unused |
| `SEED-HIKER` | Already used (to show the "invalid invitation code" path) |

## Sample trails

Until the NCC trail data is imported, the database contains these sample trails (`V3__seed_sample_trails.sql`):

| Trail | Difficulty | Notes |
|---|---|---|
| Pink Lake Trail | Beginner | Open year-round |
| Lauriault Trail | Intermediate | Open year-round |
| King Mountain Trail | Intermediate | Open year-round |
| Wolf Trail | Expert | Open year-round |
| Luskville Falls Trail | Expert | Open season 2027-05-01 to 2027-11-15 (shows the "outside open season" rule) |
| Ski Trail 1 (skiing only) | Beginner | Hiking not permitted (shows the "invalid trail" rule) |

## Repository layout

| Path | Content |
|---|---|
| `hikingsystem/` | Backend (Kotlin, Spring Boot). `domain/` and `application/` from deliverables 1 and 2; `infrastructure/` holds persistence, events, web, security and external-service adapters |
| `hikingsystem/src/main/resources/db/migration/` | Flyway migrations (`common/` for all databases, `postgresql/` for PostgreSQL-only constraints) |
| `frontend/` | Angular application |
| `docker/frontend/` | Frontend image (nginx configuration and Dockerfile) |
| `docker-compose.yml` | Builds and runs the database, backend and frontend |
| `docs/` | Deliverable documents |
