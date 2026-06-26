# Ledgr

Personal finance tracker built with React, TypeScript, and Spring Boot. Track income and expenses, set monthly budgets, and visualize your spending habits.

## Features

- 🔐 JWT authentication (register / login)
- 💸 Income & expense tracking with category, month and type filters
- 🏷️ System categories (seeded) + user-defined custom categories
- 🎯 Monthly budgets per category with progress bars and 80% / 100% alerts
- 🔁 Recurring transactions, auto-generated each month (lazily, no cron)
- 📊 Dashboard: monthly totals, spending by category, 6-month evolution, recent activity
- 📈 Statistics page with monthly and annual charts (Recharts)
- 🌙 Dark mode by default with light mode toggle (persisted in localStorage)

## Tech stack

| Layer    | Stack |
|----------|-------|
| Backend  | Java 21 · Spring Boot 3 · Spring Security (JWT) · Spring Data JPA · PostgreSQL · Maven |
| Frontend | React 18 · TypeScript · Vite · React Router v6 · Axios · Recharts |
| Tests    | JUnit 5 · Mockito · MockMvc · H2 (backend) — Vitest · Testing Library (frontend) |
| Infra    | Docker Compose (PostgreSQL 16) |

## Project structure

```
ledgr/
├── docker-compose.yml      # PostgreSQL 16
├── ledgr-backend/          # Spring Boot API (port 8080)
│   └── src/main/java/com/ledgr/
│       ├── auth/           # JWT login/register, security filter
│       ├── user/
│       ├── category/       # system + custom categories
│       ├── transaction/
│       ├── budget/
│       ├── recurringtransaction/
│       ├── dashboard/
│       └── config/         # security, seeding, error handling
└── ledgr-frontend/         # React SPA (port 5173)
    ├── src/{api,components,pages,hooks,types,context}
    └── tests/
```

## Running locally

Prerequisites: **Java 21**, **Node 18+**, **Docker**. Maven is not required (the wrapper downloads it).

### 1. Database

```bash
docker compose up -d
```

Starts PostgreSQL 16 on `localhost:5432` (db/user/password: `ledgr`).

### 2. Backend

```bash
cd ledgr-backend
./mvnw spring-boot:run
```

API available at `http://localhost:8080`. On first run it seeds the system categories.

### 3. Frontend

```bash
cd ledgr-frontend
npm install
npm run dev
```

App available at `http://localhost:5173` (dev server proxies `/api` to the backend, so no CORS setup is needed).

## Running tests

```bash
# Backend: unit + integration tests (run on in-memory H2, PostgreSQL not needed)
cd ledgr-backend && ./mvnw test

# Frontend: Vitest + Testing Library
cd ledgr-frontend && npm test
```

## API overview

All endpoints except `POST /api/auth/register` and `POST /api/auth/login` require a `Bearer` token. The user is always resolved from the JWT, never from the request body.

| Resource | Endpoints |
|----------|-----------|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Categories | `GET/POST /api/categories`, `PUT/DELETE /api/categories/{id}` |
| Transactions | `GET /api/transactions?month=&year=&categoryId=&type=`, `POST`, `PUT/DELETE /{id}` |
| Budgets | `GET /api/budgets?month=&year=` (includes `currentSpend`), `POST`, `PUT/DELETE /{id}` |
| Recurring | `GET/POST /api/recurring`, `PUT/DELETE /api/recurring/{id}` |
| Dashboard | `GET /api/dashboard?month=&year=` — totals, spending by category, recent transactions, 6-month evolution, budget alerts |

### Recurring transactions

Active recurring transactions are materialized as regular transactions for the current month the first time the user hits `GET /api/transactions` or `GET /api/dashboard` that month (tracked per user/month, so it happens at most once). Day 29–31 templates are clamped to the last day of shorter months.

## Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `LEDGR_JWT_SECRET` | dev-only key | Base64-encoded HMAC secret (≥ 256 bits). Override in production. |

Database connection defaults live in `ledgr-backend/src/main/resources/application.yml` and match `docker-compose.yml`.

## Production configuration

Schema migrations are managed by **Flyway**. Migration scripts live in `ledgr-backend/src/main/resources/db/migration/` and are applied automatically on startup when the prod profile is active.

### Activating the prod profile

```bash
java -jar ledgr-backend.jar --spring.profiles.active=prod
# or via env var:
SPRING_PROFILES_ACTIVE=prod java -jar ledgr-backend.jar
```

On Railway, set `SPRING_PROFILES_ACTIVE=prod` in the service's environment variables.

### Required environment variables

| Variable | Description |
|----------|-------------|
| `PGHOST` | Postgres host (set automatically by the Railway Postgres plugin) |
| `PGPORT` | Postgres port (set automatically by the Railway Postgres plugin) |
| `PGDATABASE` | Database name (set automatically by the Railway Postgres plugin) |
| `PGUSER` | Database user (set automatically by the Railway Postgres plugin) |
| `PGPASSWORD` | Database password (set automatically by the Railway Postgres plugin) |
| `LEDGR_JWT_SECRET` | Base64-encoded HMAC secret, at least 256 bits |
| `CORS_ALLOWED_ORIGINS` | Frontend origin, e.g. `https://your-app.up.railway.app` |

### Schema changes

Add a new versioned file (e.g. `V2__add_column.sql`) to `db/migration/`. Flyway applies pending migrations in order on the next startup. Never edit a migration that has already been applied — add a new one instead.

### Frontend environment variable

| Variable | Required in prod | Description |
|----------|-----------------|-------------|
| `VITE_API_URL` | Yes | Full URL of the backend API **including the `/api` suffix**, e.g. `https://backend.up.railway.app/api`. Must be set at **build time** (Vite embeds it into the bundle). Without it the frontend falls back to `/api` (relative), which works via the Vite dev-server proxy locally but will 404 in production where the frontend and backend are separate services. |

Set this as a build variable in the Railway frontend service (not a runtime variable — Vite bakes it in at `npm run build` time).
