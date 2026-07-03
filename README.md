<div align="center">

<img src="ledgr-frontend/public/favicon.svg" width="80" alt="Ledgr logo" />

# Ledgr

**Personal finance tracker — take control of your money**

[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=white)](https://react.dev)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

[**🌐 Live demo**](https://ledgr.cristiansg.dev) · [**GitHub repo**](https://github.com/CristianSG2/ledgr)

</div>

![Dashboard](docs/screenshots/Dashboard.png)

## ✨ Features

- 🔐 JWT authentication (register and login)
- 💸 Income and expense tracking with category, date and filters
- 🎯 Monthly budgets per category with progress bars and alerts (yellow at 80%, red at 100%)
- 🔁 Recurring transactions — auto-generated each month (salary, rent, subscriptions...)
- 📊 Dashboard with monthly summary, spending by category and recent activity
- 📈 Statistics with 6-month evolution chart and annual breakdown
- 🌙 Dark mode by default with light mode toggle
- 📱 Responsive — works on mobile and tablet

## 📸 Screenshots

<table>
  <tr>
    <td align="center"><b>Transacciones</b></td>
    <td align="center"><b>Presupuestos</b></td>
    <td align="center"><b>Estadísticas</b></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/Transacciones.png" alt="Transactions page" /></td>
    <td><img src="docs/screenshots/Presupuestos.png" alt="Budgets page" /></td>
    <td><img src="docs/screenshots/Estadisticas.png" alt="Statistics page" /></td>
  </tr>
</table>

## 🛠️ Tech stack

### Frontend

| Technology | Purpose |
|------------|---------|
| React 18 + TypeScript | UI |
| Vite | Build tool and dev server |
| React Router v6 | Routing |
| Axios | HTTP client |
| Recharts | Charts |
| Vitest + Testing Library | Tests |

### Backend

| Technology | Purpose |
|------------|---------|
| Java 21 + Spring Boot 3 | REST API |
| Spring Security (JWT) | Authentication |
| Spring Data JPA | Persistence |
| PostgreSQL 16 | Database |
| Flyway | Schema migrations (prod) |
| JUnit 5 + Mockito + MockMvc + H2 | Tests |

## 🚀 Getting started

Prerequisites: **Java 21**, **Node 18+** and **Docker**. Maven is not required — the wrapper downloads it.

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

App available at `http://localhost:5173` — the dev server proxies `/api` to the backend, so no CORS setup is needed.

## 🧪 Running tests

```bash
# Backend: unit + integration tests (in-memory H2, PostgreSQL not needed)
cd ledgr-backend && ./mvnw test

# Frontend: Vitest + Testing Library
cd ledgr-frontend && npm test
```

## 📁 Project structure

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

## 📄 License

This project is licensed under the [MIT License](LICENSE).
