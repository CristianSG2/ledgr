<div align="center">

<img src="ledgr-frontend/public/favicon.svg" width="80" alt="Logo de Ledgr" />

# Ledgr

**Gestor de finanzas personales — toma el control de tu dinero**

[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=white)](https://react.dev)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

[**🌐 Demo en vivo**](https://ledgr.cristiansg.dev) · [**Repositorio en GitHub**](https://github.com/CristianSG2/ledgr)

</div>

![Dashboard](docs/screenshots/Dashboard.png)

## ✨ Funcionalidades

- 🔐 Autenticación JWT (registro e inicio de sesión)
- 💸 Registro de ingresos y gastos con categoría, fecha y filtros
- 🎯 Presupuestos mensuales por categoría con barras de progreso y alertas (amarillo al 80%, rojo al 100%)
- 🔁 Transacciones recurrentes — generadas automáticamente cada mes (nómina, alquiler, suscripciones...)
- 📊 Dashboard con resumen mensual, gasto por categoría y actividad reciente
- 📈 Estadísticas con gráfico de evolución de 6 meses y desglose anual
- 🌙 Modo oscuro por defecto con opción de modo claro
- 📱 Responsive — funciona en móvil y tablet

## 📸 Capturas de pantalla

<table>
  <tr>
    <td align="center"><b>Transacciones</b></td>
    <td align="center"><b>Presupuestos</b></td>
    <td align="center"><b>Estadísticas</b></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/Transacciones.png" alt="Página de transacciones" /></td>
    <td><img src="docs/screenshots/Presupuestos.png" alt="Página de presupuestos" /></td>
    <td><img src="docs/screenshots/Estadisticas.png" alt="Página de estadísticas" /></td>
  </tr>
</table>

## 🛠️ Stack tecnológico

### Frontend

| Tecnología | Propósito |
|------------|-----------|
| React 18 + TypeScript | Interfaz de usuario |
| Vite | Herramienta de build y servidor de desarrollo |
| React Router v6 | Enrutado |
| Axios | Cliente HTTP |
| Recharts | Gráficos |
| Vitest + Testing Library | Tests |

### Backend

| Tecnología | Propósito |
|------------|-----------|
| Java 21 + Spring Boot 3 | API REST |
| Spring Security (JWT) | Autenticación |
| Spring Data JPA | Persistencia |
| PostgreSQL 16 | Base de datos |
| Flyway | Migraciones de esquema (producción) |
| JUnit 5 + Mockito + MockMvc + H2 | Tests |

## 🚀 Puesta en marcha

Requisitos previos: **Java 21**, **Node 18+** y **Docker**. No hace falta Maven — el wrapper lo descarga.

### 1. Base de datos

```bash
docker compose up -d
```

Arranca PostgreSQL 16 en `localhost:5432` (db/usuario/contraseña: `ledgr`).

### 2. Backend

```bash
cd ledgr-backend
./mvnw spring-boot:run
```

API disponible en `http://localhost:8080`. En el primer arranque se crean las categorías del sistema.

### 3. Frontend

```bash
cd ledgr-frontend
npm install
npm run dev
```

Aplicación disponible en `http://localhost:5173` — el servidor de desarrollo redirige `/api` al backend, así que no hace falta configurar CORS.

## 🧪 Ejecutar los tests

```bash
# Backend: unit + integration tests (in-memory H2, PostgreSQL not needed)
cd ledgr-backend && ./mvnw test

# Frontend: Vitest + Testing Library
cd ledgr-frontend && npm test
```

## 📁 Estructura del proyecto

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

## 📄 Licencia

Este proyecto está publicado bajo la [licencia MIT](LICENSE).
