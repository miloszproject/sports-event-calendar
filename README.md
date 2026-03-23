# Sports Event Calendar

Sports Event Calendar is a full-stack application for storing, browsing, creating, and importing sports fixtures. The solution is based on a normalized PostgreSQL database, a Spring Boot backend, and a React frontend.

The implemented domain flow is:

`sport -> competition -> season -> stage -> event`

Examples:

- `Football` -> sport
- `Ekstraklasa`, `1 Liga`, `UEFA Champions League` -> competition
- `2025`, `2025/2026` -> season
- `Round 23`, `Quarter-finals`, `League Phase` -> stage
- `Legia Warszawa vs Lech Poznan` -> event

Example events from the assignment domain:

- Sat., 18.07.2019, 18:30, Football, Salzburg vs. Sturm
- Sun., 23.10.2019, 09:45, Ice Hockey, KAC vs. Capitals

## Project Structure

- `sec-backend` - Spring Boot API and PostgreSQL integration
- `sec-frontend` - React application for calendar, filters, details, and event creation
- `docs` - additional project documentation
- `docker-compose.yml` - local runtime for PostgreSQL, backend, and frontend

## Technology Stack

Backend:

- Java 21
- Spring Boot 4
- Spring Data JPA
- Bean Validation
- Flyway
- PostgreSQL
- Gradle

Frontend:

- React 19
- TypeScript
- React Router
- Vite
- Axios
- Vitest

Runtime:

- Docker Compose

Security and deployment:

- Spring Security
- Nginx security headers
- non-root container runtime

## Task 1 - Database Modeling

### Objective

Design a database schema for a sports event calendar and reusable catalog metadata.

### Implemented Entities

The current `V1` schema contains these entities:

- `sport`
- `competition`
- `season`
- `stage`
- `team`
- `venue`
- `event`

### Modeling Notes

- `sport` is the top-level catalog entity
- `competition` belongs to one sport
- `season` belongs to one competition
- `stage` belongs to one season
- `event` belongs to one competition and one season, and may also reference one stage
- `team` and `venue` are reusable shared entities referenced by events

This design follows third normal form in practical terms:

- catalog data is separated from transactional event data
- seasons and stages are stored as standalone entities
- events reference reusable teams and venues instead of duplicating them

### ER Diagram

```mermaid
erDiagram
    SPORT ||--o{ COMPETITION : classifies
    COMPETITION ||--o{ SEASON : has
    SEASON ||--o{ STAGE : contains
    COMPETITION ||--o{ EVENT : groups
    SEASON ||--o{ EVENT : schedules
    STAGE ||--o{ EVENT : phases
    TEAM ||--o{ EVENT : home_team
    TEAM ||--o{ EVENT : away_team
    VENUE ||--o{ EVENT : hosts

    SPORT {
        BIGSERIAL id PK
        VARCHAR code UK
        VARCHAR name UK
    }

    COMPETITION {
        BIGSERIAL id PK
        BIGINT _sport_id FK
        VARCHAR business_key UK
        VARCHAR name
        VARCHAR competition_type
        VARCHAR scope
        VARCHAR country_code
        INTEGER level
        VARCHAR origin_competition_id
    }

    SEASON {
        BIGSERIAL id PK
        BIGINT _competition_id FK
        VARCHAR name
        INTEGER year_start
        INTEGER year_end
        DATE start_date
        DATE end_date
        BOOLEAN is_current
    }

    STAGE {
        BIGSERIAL id PK
        BIGINT _season_id FK
        VARCHAR name
        VARCHAR external_id
        INTEGER ordering
    }

    TEAM {
        BIGSERIAL id PK
        VARCHAR name UK
        VARCHAR official_name
        VARCHAR slug UK
        VARCHAR short_name
        VARCHAR country_code
    }

    VENUE {
        BIGSERIAL id PK
        VARCHAR name
        VARCHAR city
        VARCHAR country_code
        VARCHAR timezone
    }

    EVENT {
        BIGSERIAL id PK
        BIGINT _competition_id FK
        BIGINT _season_id FK
        BIGINT _stage_id FK
        BIGINT _home_team_id FK
        BIGINT _away_team_id FK
        BIGINT _venue_id FK
        VARCHAR status
        TIMESTAMP start_time_utc
        DATE date_venue
        TIME time_venue_utc
        TIME time_venue_local
        INTEGER home_score
        INTEGER away_score
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

### Relationship Details

- one `sport` has many `competition`
- one `competition` has many `season`
- one `season` has many `stage`
- one `competition` has many `event`
- one `season` has many `event`
- one `stage` can be referenced by many `event`
- one `team` can be used as home or away team in many `event`
- one `venue` can host many `event`

### Current `V1` Schema Note

Competition hierarchy is represented indirectly through:

- `competition.level`
- `competition.country_code`
- `competition.scope`

If needed in a future schema version, an explicit parent-child competition relation could be added. The current implementation intentionally stays aligned with the existing `V1` schema.

## Task 2 - Database Structure And Data

### Objective

Implement the database in PostgreSQL with proper keys, constraints, and season-scoped stage uniqueness.

### Implemented Schema

The database schema is implemented in:

- [V1__create_schema.sql](/C:/Users/mpods/IdeaProjects/sports-event-calendar/sec-backend/src/main/resources/db/migration/V1__create_schema.sql)

### Primary Keys

Each main table uses `BIGSERIAL` primary keys:

- `sport.id`
- `competition.id`
- `season.id`
- `stage.id`
- `team.id`
- `venue.id`
- `event.id`

### Foreign Keys

The schema uses underscore-prefixed foreign key columns, as required:

- `competition._sport_id`
- `season._competition_id`
- `stage._season_id`
- `event._competition_id`
- `event._season_id`
- `event._stage_id`
- `event._home_team_id`
- `event._away_team_id`
- `event._venue_id`

### Important Constraints

- `season` is a first-class entity rather than a primitive event field
- `stage` uniqueness is season-scoped:
  - `UNIQUE (_season_id, name)`
  - `UNIQUE (_season_id, external_id)`
- `season` uniqueness is competition-scoped:
  - `UNIQUE (_competition_id, name)`
- event season and competition consistency is enforced by:
  - `FOREIGN KEY (_season_id, _competition_id) REFERENCES season (id, _competition_id)`
- event home and away teams cannot be the same

### Seed Data

The project contains seed and expansion migrations in:

- `V2__seed_data.sql`
- `V3__expand_polish_leagues_seed.sql`
- `V4__expand_spanish_leagues_seed.sql`

These migrations provide sample sports, competitions, seasons, stages, teams, venues, and events for the application UI.

## Task 3 - Implementation

### Objective

Build a web application that displays sports events and supports backend data manipulation.

### Backend

Implemented backend features:

- database connection to PostgreSQL
- automatic schema migration through Flyway
- add new event
- get all events
- get one event
- import provider JSON
- calendar day and month endpoints

Current import behavior:

- if the import payload contains `sport`, that value is normalized and canonicalized before persistence
- if `sport` is missing, the backend falls back to sport inference from competition metadata
- inference is handled by a rule-based resolver and supports both competition name and provider competition id hints
- the import flow still resolves normalized catalog entities for competition, season, stage, team, and venue before saving events

Main backend endpoints:

- `GET /api/events`
- `GET /api/events/{id}`
- `POST /api/events`
- `POST /api/events/import`
- `GET /api/calendar/day`
- `GET /api/calendar/month`

Provider JSON import supports fields such as:

- `season`
- `status`
- `timeVenueUTC`
- `dateVenue`
- `stage`
- `sport`
- `originCompetitionId`
- `originCompetitionName`

The backend resolves normalized catalog entities instead of storing everything as raw strings in the event row.

### Frontend

Implemented frontend features:

- event calendar/day presentation
- event list grouped by competition
- event details page
- create event form
- sport and competition filtering
- date filtering
- basic navigation
- visual styling for readability
- Google Calendar export link

Current routes:

- `/`
- `/events/:eventId`
- `/events/new`

### Query And Performance Notes

The implementation avoids obvious query inefficiencies by:

- using repository-level entity graphs for event reads
- loading event ranges once for calendar views
- resolving import dependencies in batches before saving events

## Example Payloads

### Create Event

```json
{
  "competitionName": "UEFA Champions League",
  "sport": "Football",
  "competitionType": "TOURNAMENT",
  "scope": "INTERNATIONAL",
  "stageName": "League Phase",
  "homeTeamName": "Legia Warszawa",
  "homeTeamShortName": "LEG",
  "homeTeamCountryCode": "POL",
  "awayTeamName": "Lech Poznan",
  "awayTeamShortName": "LPO",
  "awayTeamCountryCode": "POL",
  "venueName": "Stadion Wojska Polskiego",
  "venueCity": "Warsaw",
  "venueCountryCode": "POL",
  "venueTimezone": "Europe/Warsaw",
  "season": 2026,
  "status": "SCHEDULED",
  "startTimeUtc": "2026-09-17T19:00:00",
  "dateVenue": "2026-09-17",
  "timeVenueLocal": "21:00:00",
  "homeScore": null,
  "awayScore": null,
  "originCompetitionId": "UCL"
}
```

### Import Events

```json
{
  "data": [
    {
      "season": 2026,
      "status": "Scheduled",
      "timeVenueUTC": "20:00:00",
      "dateVenue": "2026-02-18",
      "stadium": "Allianz Arena",
      "homeTeam": {
        "name": "Bayern Munich",
        "officialName": "FC Bayern Munchen",
        "slug": "bayern-munich",
        "abbreviation": "FCB",
        "teamCountryCode": "GER"
      },
      "awayTeam": {
        "name": "Benfica",
        "officialName": "SL Benfica",
        "slug": "benfica",
        "abbreviation": "BEN",
        "teamCountryCode": "POR"
      },
      "result": null,
      "stage": {
        "id": "RO16",
        "name": "Round of 16",
        "ordering": 4
      },
      "group": null,
      "sport": "Football",
      "originCompetitionId": "UCL",
      "originCompetitionName": "UEFA Champions League"
    }
  ]
}
```

Repository example files for manual requests:

- [create-event.json](/C:/Users/mpods/IdeaProjects/sports-event-calendar/docs/input/create-event.json)
- [import-events-custom.json](/C:/Users/mpods/IdeaProjects/sports-event-calendar/docs/input/import-events-custom.json)

## Running The Project

### Docker

Start the full stack:

```bash
docker compose up --build
```

Available services:

- frontend: `http://localhost:4173`
- backend: `http://localhost:8080`
- postgres: `localhost:5432`

Security-related Docker notes:

- frontend and backend containers run as non-root users
- frontend is served by an unprivileged Nginx image on internal port `8080`
- published ports are bound to `127.0.0.1`, so services are exposed locally rather than on all host interfaces
- backend and frontend containers use `no-new-privileges`, dropped Linux capabilities, and read-only root filesystems with dedicated temporary mounts

### Backend Local

```bash
cd sec-backend
./gradlew bootRun
```

Backend defaults from [application.yml](/C:/Users/mpods/IdeaProjects/sports-event-calendar/sec-backend/src/main/resources/application.yml):

- `DB_URL=jdbc:postgresql://localhost:5432/sports_event_calendar`
- `DB_USERNAME=postgres`
- `DB_PASSWORD=postgres`
- `SERVER_PORT=8080`
- `APP_CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:4173`
- `APP_EVENT_LIVE_WINDOW_HOURS=3`

### Frontend Local

```bash
cd sec-frontend
npm install
npm run dev
```

Useful frontend commands:

- `npm run dev`
- `npm run build`
- `npm run test`
- `npm run preview`

## Tests

Backend:

```bash
cd sec-backend
./gradlew test
```

Frontend:

```bash
cd sec-frontend
npm test
```

### Backend Test Coverage Added

The backend now includes both unit and integration tests for the most important application paths.

Unit tests cover:

- status policy logic
- event mapping
- event service behavior
- calendar service filtering and preview building
- import service behavior
- import sport inference rules
- controller request/response handling

Integration tests cover:

- repository range loading and entity graph usage
- catalog resolver persistence and reuse against a real in-memory database

### Frontend Test Coverage Added

The frontend test suite covers the main user-facing flows implemented in the submission.

Frontend tests cover:

- event list rendering grouped by competition
- empty state rendering for a selected day without fixtures
- sport filter interaction through the custom select component
- competition filter interaction through the searchable ladder dropdown
- event details rendering
- event details error state
- create event validation errors
- create event payload normalization
- create event backend error handling
- country code normalization in the form

## Current Implementation Notes

This submission intentionally stays aligned with the existing `V1` schema and current application code.

Possible future improvements, if the project is extended later:

- add explicit parent-child competition hierarchy if needed
- map `season.start_date` and `season.end_date` in the JPA entity if application logic starts using them
- move more calendar filtering directly into repository queries if data volume grows
- move import sport rules into configuration or catalog tables if the provider matrix grows significantly
- add authentication and role-based authorization if the API is extended beyond a trusted local/demo environment

## Submission Notes

Against the assignment requirements, the project currently includes:

- database modeling with ERD inside this README
- PostgreSQL schema implementation with primary and foreign keys
- underscore-prefixed foreign key columns
- backend add event, get events, get one event, and import support
- frontend event listing, details view, and create event form
- navigation and styling
- optional filters
- automated backend and frontend tests
- 
## 👤 Maintainer

**Milosz Podsiadly**  
📧 [m.podsiadly99@gmail.com](mailto:m.podsiadly99@gmail.com)  
🔗 [GitHub – MiloszPodsiadly](https://github.com/MiloszPodsiadly)

---

## 🪪 License

Licensed under the [MIT License](https://opensource.org/licenses/MIT).