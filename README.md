# SoccerNow — Futsal Match & Championship Management System

A full-stack futsal management platform featuring a **Spring Boot 4 REST API**, a **Thymeleaf Web Portal**, and a **JavaFX Desktop Client**. Manage players, certified referees, team squads, friendly and championship matches, live match states, scores, and player statistics.

---

## Key Features

- **Squad & Team Management**: Register players, enforce single-team membership (`GET /api/players/free-agents`) and per-team jersey uniqueness, transfer players seamlessly, and track club achievements and match history.
- **Match Scheduling, Live Scoring & Statistics**: Enforce futsal lineup rules (5 starters + designated goalkeeper per side, distinct home/away teams, certified referee validation), manage match lifecycle states, record/correct scores (`IN_PROGRESS` / `FINISHED`), and record per-player goals and cards directly from the Web UI (powering the Dashboard Golden Boot leaderboard).
- **Championships & League Standings**: Support `LEAGUE` and `KNOCKOUT` tournaments with automatically computed **League Standings tables** (played, W/D/L, GF, GA, GD, points) alongside full CRUD and multi-criteria filtering/sorting.
- **Role-Based Access Control (RBAC) & CSRF Security**: Powered by **Spring Security** with **BCrypt** password hashing, strict role-based API & UI permissions across both Web and JavaFX (`ROLE_ADMIN` full CRUD, `ROLE_REFEREE` match status/scores/statistics, `ROLE_PLAYER` read-only with "My Team" highlights/filters + self-service password change via `PUT /api/auth/password`), session CSRF protection for all browser API calls, and HTTP Basic authentication for stateless REST/JavaFX clients.
- **Standardized Error Responses**: Global `@RestControllerAdvice` returning **RFC 7807 (`ProblemDetail`)** payloads and Jakarta Bean Validation (`@Valid`) field errors.
- **Zero-Friction Local & Docker Profiles**: Run instantly in-memory with H2 (`dev` profile) or with persistent PostgreSQL 17 via Docker Compose (`docker` profile).

---

## Architecture

```mermaid
flowchart LR
    subgraph Clients
        Web["Browser (Thymeleaf UI)"]
        Desktop["JavaFX 21 Desktop App"]
        Swagger["Swagger UI / REST Clients"]
    end

    subgraph Backend["SoccerNow Backend (Spring Boot 4.1)"]
        Sec["Spring Security (BCrypt)"]
        ViewCtrl["MVC View Controllers"]
        RestCtrl["REST Controllers (/api/*)"]
        Svc["Service Layer (@Transactional)"]
        Repo["Spring Data JPA Repositories"]
    end

    subgraph Database
        H2[("H2 In-Memory (dev)")]
        PG[("PostgreSQL 17 (docker)")]
    end

    Web -->|Session + CSRF| Sec
    Desktop -->|HTTP Basic Auth| Sec
    Swagger -->|HTTP Basic Auth| Sec
    Sec --> ViewCtrl
    Sec --> RestCtrl
    ViewCtrl --> Svc
    RestCtrl --> Svc
    Svc --> Repo
    Repo --> H2
    Repo --> PG
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17+, Spring Boot 4.1.3, Spring Web MVC, Spring Data JPA (Hibernate 7), Bean Validation |
| **Security** | Spring Security, `BCryptPasswordEncoder` (Form Login + HTTP Basic) |
| **Database** | PostgreSQL 17 (Docker), H2 Database (`dev` & automated tests) |
| **Web UI** | Thymeleaf + Custom CSS |
| **API Docs** | Springdoc OpenAPI 3.2 / Swagger UI |
| **Desktop Client** | JavaFX 21, ControlsFX, Java `HttpClient` |
| **DevOps & QA** | Docker, Docker Compose, JUnit, Mockito, GitHub Actions CI |

---

## Quick Start

### Prerequisites

- **JDK 17+** and **Maven 3.9+**
- *(Optional)* **Docker & Docker Compose** for PostgreSQL deployment

### Option A — Run Locally (Zero External Setup, H2 In-Memory)

```bash
cd SoccerNow
mvn spring-boot:run
```

The backend starts on `http://localhost:8080` with pre-seeded demo data (`DataSeeder`):

- **Web Portal**: <http://localhost:8080/login>
- **Swagger UI**: <http://localhost:8080/swagger-ui.html>
- **H2 Console**: <http://localhost:8080/h2-console> (`JDBC URL`: `jdbc:h2:mem:soccernowdb`, user `sa`)

### Option B — Run with Docker Compose (PostgreSQL 17)

```bash
cd SoccerNow
docker compose up --build
```

For automatic app rebuilds while developing (Docker Compose Watch), use:

```bash
docker compose up --watch
```

Keep this command running; changes under `src`, or to `pom.xml` and `Dockerfile`, rebuild the app container automatically. The PostgreSQL volume is preserved.

### Option C — Launch the JavaFX Desktop Client

With the backend running on `http://localhost:8080`:

```bash
cd SoccerNow-JavaFX
mvn javafx:run
```

*(You can override the backend URL via the `SOCCERNOW_API_URL` environment variable, defaulting to `http://localhost:8080/api`.)*

---

## Demo Credentials

On first startup, `DataSeeder` populates sample teams, championships, matches, statistics, and BCrypt-hashed accounts:

| Role | Username / Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` (`admin@soccernow.io`) | `admin123` |
| **Referee** | `Mark Referee` (`mark.ref@soccernow.io`) | `ref123` |
| **Player** | `João Silva` (`joao.silva@soccernow.io`) | `pass123` |

> In **Swagger UI** (`/swagger-ui.html`), click **Authorize** and enter `admin` / `admin123` to test any protected `/api/*` endpoint interactively.

---

## REST API Overview

| Resource | Base Path | Key Operations |
| :--- | :--- | :--- |
| **Auth** | `/api/auth` | Verify credentials & active roles (`GET /me`), change own password (`PUT /password`) |
| **Users** | `/api/users` | Unified player/referee registration, lookup, update, and deletion |
| **Players** | `/api/players` | CRUD operations, free-agent lookup (`GET /free-agents`), atomic team transfer & per-team jersey validation |
| **Referees** | `/api/referees` | CRUD operations and certification status management |
| **Teams** | `/api/teams` | Team CRUD, single-team squad assignment (`PUT /api/teams/{id}/players`), roster lookup |
| **Matches** | `/api/matches` | Schedule/update matches, record/correct scores (`PUT /{id}/result`), update status (`PUT /{id}/status`), cancel |
| **Championships** | `/api/championships` | Manage `LEAGUE` and `KNOCKOUT` tournaments with computed League Standings |
| **Statistics** | `/api/statistics` | Record & query goals/cards by player, match, team, date, or date range |

---

## Running Tests

```bash
# Run unit and integration tests for the Spring Boot backend
mvn -f SoccerNow/pom.xml clean test

# Compile the JavaFX desktop client
mvn -f SoccerNow-JavaFX/pom.xml clean compile
```

---

## Project Structure

```text
├── .github/workflows/ci.yml   # GitHub Actions CI pipeline
├── SoccerNow/                 # Spring Boot 4 Backend + Thymeleaf Web Portal
│   ├── src/main/java/         # Controllers, Services, JPA Models, DTOs, Security, Exception Handler
│   ├── src/main/resources/    # Spring profiles (dev/docker), Thymeleaf templates & CSS
│   ├── src/test/java/         # JUnit & Spring Boot integration tests
│   ├── Dockerfile             # Multi-stage Maven + Eclipse Temurin 17 JRE image
│   └── docker-compose.yml     # PostgreSQL 17 + Spring Boot orchestration
├── SoccerNow-JavaFX/          # JavaFX 21 Desktop Client
│   └── src/main/java/         # JavaFX Views, Observable Models & HTTP ApiConfig
└── docs/
    └── ARCHITECTURE.md        # Detailed domain model, JPA decisions & sequence diagrams
```

For an in-depth look at the domain model, sequence diagrams, match state machine, JPA inheritance strategy, and business rule invariants, see **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**.
