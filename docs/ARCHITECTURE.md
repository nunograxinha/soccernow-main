# SoccerNow — Architecture & Technical Design

This document details the layered architecture, domain model, object-relational mapping (JPA) decisions, match lifecycle, sequence flows, and business rule invariants of **SoccerNow**.

---

## 1. System Overview & Dual-Client Design

SoccerNow is designed around a centralized **Spring Boot 4** backend serving two complementary user interfaces alongside interactive **OpenAPI / Swagger** documentation:

1. **JavaFX Desktop Client (`SoccerNow-JavaFX`) — Administrative Interface**:
   - Dedicated rich-client UI for back-office operations: registering players and referees, building team squads, creating championships, scheduling matches, updating match states, and recording final scores over authenticated REST calls (`HTTP Basic`).
2. **Thymeleaf Web Portal (`SoccerNow`) — Query & Analytics Interface**:
   - Server-rendered web portal focused on fast browsing and multi-criteria filtering across players, referees (including officiated match counts), teams (squad size, achievements, missing positions), matches (status, score ranges, location, time of day), and championships.

---

## 2. Layered Architecture

The backend follows a strict multi-layered architecture to enforce separation of concerns, testability, and maintainability:

- **Security & Cross-Cutting Layer (`config/`, `security/`, `exception/`)**:
  - `SecurityConfig` & `CustomUserDetailsService`: Authenticates users by username or email using `BCryptPasswordEncoder`, enforcing fine-grained RBAC (`ROLE_ADMIN`, `ROLE_REFEREE`, `ROLE_PLAYER`), stateful session + CSRF token protection for all browser UI & `/api/**` calls, and stateless `HTTP Basic` for JavaFX/Swagger/REST clients.
  - `GlobalExceptionHandler`: Intercepts domain, validation (`@Valid`), and persistence exceptions, returning standardized **RFC 7807 (`ProblemDetail`)** JSON responses.
- **Controller Layer (`controllers/`)**:
  - **REST Controllers** (`PlayerController`, `RefereeController`, `TeamController`, `MatchController`, `ChampionshipController`, `StatisticsController`, `UserController`, `AuthController`): Expose JSON endpoints under `/api/*`.
  - **MVC View Controllers** (`LoginController`, `MenuController`, `PlayersViewController`, `RefereesViewController`, `TeamsViewController`, `MatchesViewController`, `ChampionshipsViewController`): Populate Thymeleaf models and apply query filters.
- **Service Layer (`services/`)**:
  - Encapsulates transactional (`@Transactional`) business logic, cross-entity validation, and DTO conversion via `Mapper`.
- **Persistence Layer (`repositories/`, `models/`)**:
  - Spring Data JPA repositories backed by Hibernate 7, targeting **PostgreSQL 17** in Docker/production and **H2** in local development and automated tests.

---

## 3. Domain Model

```mermaid
classDiagram
    class User {
        <<abstract>>
        +Long id
        +String username
        +String email
        +String password
    }

    class Admin {
    }

    class Player {
        +String position
        +Integer jerseyNumber
    }

    class Referee {
        +boolean certified
    }

    class Team {
        +Long id
        +String name
        +String city
        +String matchHistory
        +String achievements
    }

    class Championship {
        +Long id
        +String name
        +LocalDate startDate
        +LocalDate endDate
        +String format
    }

    class Match {
        +Long id
        +LocalDateTime dateTime
        +String location
        +Integer homeGoals
        +Integer awayGoals
        +MatchStatus status
    }

    class Statistics {
        +Long id
        +Integer goals
        +Integer yellowCards
        +Integer redCards
    }

    User <|-- Admin
    User <|-- Player
    User <|-- Referee

    Team "*" -- "*" Player : team_players
    Match "*" --> "1" Team : homeTeam
    Match "*" --> "1" Team : awayTeam
    Match "*" -- "*" Player : homeStarters (5)
    Match "*" -- "*" Player : awayStarters (5)
    Match "*" --> "1" Player : homeGoalkeeper
    Match "*" --> "1" Player : awayGoalkeeper
    Match "*" -- "*" Referee : referees
    Match "*" --> "1" Referee : mainReferee
    Match "*" --> "0..1" Championship : championship
    Statistics "*" --> "1" Player : player
    Statistics "*" --> "1" Match : match
```

---

## 4. Sequence Diagram — Scheduling a Match

The sequence below illustrates how a match creation request (`POST /api/matches`) flows through authentication, Bean Validation, business rule verification, and persistence:

```mermaid
sequenceDiagram
    actor Organizer as Organizer (JavaFX / API)
    participant Sec as Spring Security
    participant Ctrl as MatchController
    participant Svc as MatchService
    participant TeamRepo as TeamRepository
    participant PlayerRepo as PlayerRepository
    participant RefRepo as RefereeRepository
    participant MatchRepo as MatchRepository

    Organizer->>Sec: POST /api/matches (Basic Auth + MatchDTO)
    Sec->>Ctrl: Authenticated request
    Ctrl->>Svc: createMatch(matchDTO)
    Svc->>Svc: Validate distinct teams, 5 starters/side & goalkeepers
    Svc->>TeamRepo: findById(homeTeamId) & findById(awayTeamId)
    TeamRepo-->>Svc: homeTeam, awayTeam
    Svc->>PlayerRepo: findById(...) for starters & goalkeepers
    PlayerRepo-->>Svc: Player entities
    Svc->>RefRepo: findById(mainRefereeId) & assistants
    RefRepo-->>Svc: Referee entities
    Svc->>MatchRepo: save(match)
    MatchRepo-->>Svc: Persisted Match (status = SCHEDULED)
    Svc-->>Ctrl: MatchDTO
    Ctrl-->>Organizer: 201 Created (MatchDTO JSON)
```

---

## 5. Match Lifecycle (`MatchStatus`)

Matches follow an explicit state machine that governs when lineups can be modified and when final scores can be recorded:

```mermaid
stateDiagram-v2
    [*] --> SCHEDULED : Match created
    SCHEDULED --> IN_PROGRESS : Kick-off
    SCHEDULED --> POSTPONED : Rescheduled
    POSTPONED --> IN_PROGRESS : Resumed
    SCHEDULED --> CANCELLED : Cancelled
    POSTPONED --> CANCELLED : Cancelled
    IN_PROGRESS --> FINISHED : Record result
    FINISHED --> FINISHED : Post-match score correction (VAR)
    FINISHED --> [*]
    CANCELLED --> [*]
```

---

## 6. JPA / ORM Mapping Decisions

1. **User Hierarchy — `SINGLE_TABLE` Inheritance (`users`)**:
   - `User` is mapped with `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` and `@DiscriminatorColumn(name = "user_type")`, storing `Admin`, `Player`, and `Referee` in a single `users` table.
   - *Rationale*: Subclasses add only a few columns (`position`, `jersey_number`, `certified`). Single-table inheritance avoids polymorphic `JOIN` overhead during authentication (`UserRepository.findByUsernameIgnoreCase` / `findByEmailIgnoreCase`) while keeping schema queries fast and simple.
2. **Team–Player Roster — `@ManyToMany` (`team_players`) with Single-Team Invariant**:
   - `Team` owns the join table `team_players` (`team_id`, `player_id`), while `TeamService` and `PlayerService` enforce single-club membership at the service layer (a player belongs to at most one team at a time; unassigned players are queried via `GET /api/players/free-agents`, and transfers atomically reassign a player between clubs).
3. **Match Lineups & Officiating Crew**:
   - Starting lineups are stored via dedicated `@ManyToMany` join tables (`match_home_starters` and `match_away_starters`) to preserve historical match squads independently of future team roster transfers.
   - Goalkeepers (`home_goalkeeper_id`, `away_goalkeeper_id`) and the lead official (`main_referee_id`) are modeled as explicit `@ManyToOne` foreign keys on `matches`, complemented by `match_referees` for the full officiating crew.
   - `championship_id` is nullable on `matches`: `NULL` denotes a friendly match (`Match.isFriendly()`), while a non-null foreign key links competitive fixtures to a `Championship`.
4. **DTO Boundary & Serialization Safety**:
   - Entities are never exposed with sensitive fields or cyclic object graphs: `Mapper` converts JPA entities into dedicated DTOs and strips `password` hashes from all API responses.

---

## 7. Business Rules & Domain Invariants

- **Unique Identifiers**:
  - User `email` is unique at the database constraint level.
  - Player `jerseyNumber` must be unique within each team (players on different teams may share the same jersey number).
  - Team `name` is unique across all registered teams.
- **Futsal Match Lineup Rules**:
  - Home and away teams must be distinct.
  - Each team must field **exact 5 starting players**, and each side's designated goalkeeper must be included among those 5 starters.
  - Competitive (non-friendly) matches must be associated with an existing `Championship`.
  - Match results can only be recorded when a match is `IN_PROGRESS` (automatically transitioning it to `FINISHED`) or corrected on a `FINISHED` match (e.g. post-match/VAR review); `SCHEDULED`, `POSTPONED`, and `CANCELLED` matches reject score recording (`MatchStatus.allowsResultRecording()`).
- **Futsal Disciplinary & Statistics Rules**:
  - Only one `Statistics` record may exist per `(player, match)` pair.
  - Goals and card counts cannot be negative.
  - Per futsal rules, a player can receive at most **2 yellow cards** and at most **1 red card** in a single match; if a red card is recorded (`redCards == 1`), `yellowCards` cannot exceed `1`.
  - Championship `endDate` cannot precede `startDate`.
