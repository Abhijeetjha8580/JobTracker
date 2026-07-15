# JobTrack — Job Application Pipeline Tracker

A backend REST API that tracks job applications through their pipeline (applied → interview → offer, etc.), enforces valid status transitions, surfaces pipeline analytics, and flags applications that have gone quiet too long.

Built as a second Spring Boot + MongoDB project, focused on state-machine logic and aggregation rather than the date-math focus of a previous project.

---

## Problem it solves

Job hunting means juggling dozens of applications across different companies and stages. It's easy to lose track of where each one stands, forget to follow up after a quiet interview round, or lose sight of overall progress (how many interviews, what's the offer rate, etc.). JobTrack is a single source of truth for the whole pipeline.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.16 |
| Database | MongoDB (via Spring Data MongoDB) |
| Build Tool | Maven |
| API Docs | springdoc-openapi (Swagger UI) |
| Utilities | Lombok |

No authentication/security layer — same scope decision as the companion SubTrack project, to keep focus on core API design and business logic.

---

## Features

- **Full CRUD** for job applications
- **Status transition validation (state machine)** — an application can only move through sensible pipeline stages. For example, `APPLIED → INTERVIEW` is allowed, but `REJECTED → INTERVIEW` is rejected with a `409 Conflict`. `INTERVIEW` can loop to itself to represent multiple interview rounds.
- **Filter by status** — see all applications currently at a given stage
- **Pipeline analytics** — total applications, status breakdown, success rate (offers ÷ total), active count, stale count
- **Scheduled staleness detection** — a daily background job flags any active application with no status update in 14+ days (configurable), surfaced via a dedicated endpoint
- **Centralized exception handling** — clean, consistent error responses (404 for missing resources, 409 for invalid transitions, 400 for validation failures)
- **Interactive API documentation** via Swagger UI

---

## Project Structure

```
src/main/java/com/jobtrack/jobtrack/
├── config/          → OpenAPI/Swagger configuration
├── controller/       → REST API endpoints
├── dto/              → Request/response data shapes
├── entity/           → MongoDB document models + status enum
├── exception/        → Custom exceptions + global error handler
├── repository/       → MongoDB data access (Spring Data)
├── scheduler/         → Background job (staleness detection)
├── service/           → Business logic (CRUD, transitions, analytics)
└── util/              → Status transition rule engine (state machine)
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven (or use the included `mvnw` wrapper)
- MongoDB running locally on `localhost:27017`

### Run locally

```bash
git clone https://github.com/Abhijeetjha8580/jobtrack.git
cd jobtrack

mvn clean install
mvn spring-boot:run
```

The app starts on `http://localhost:8081` (a different port than SubTrack, so both can run side by side).

### API Documentation

```
http://localhost:8081/swagger-ui/index.html
```

---

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/applications` | Log a new application (starts as APPLIED) |
| GET | `/api/applications` | List all applications |
| GET | `/api/applications/{id}` | Get an application by ID |
| PUT | `/api/applications/{id}` | Update company/role/notes/link (not status) |
| PATCH | `/api/applications/{id}/status` | Move to a new status (validated) |
| DELETE | `/api/applications/{id}` | Delete an application |
| GET | `/api/applications/status/{status}` | Filter by status |
| GET | `/api/applications/stale` | List applications flagged as needing follow-up |
| GET | `/api/applications/analytics` | Pipeline analytics summary |

### Status pipeline rules

```
APPLIED    → OA, INTERVIEW, REJECTED, WITHDRAWN
OA         → INTERVIEW, REJECTED, WITHDRAWN
INTERVIEW  → INTERVIEW (another round), OFFER, REJECTED, WITHDRAWN
OFFER      → WITHDRAWN
REJECTED   → (terminal, no further transitions)
WITHDRAWN  → (terminal, no further transitions)
```

### Example: create an application

```http
POST /api/applications
Content-Type: application/json

{
  "companyName": "Acme Corp",
  "role": "Backend Engineering Intern",
  "appliedDate": "2026-07-01",
  "notes": "Referred by a senior",
  "jobLink": "https://acme.com/careers/123"
}
```

### Example: move status forward

```http
PATCH /api/applications/{id}/status
Content-Type: application/json

{
  "newStatus": "INTERVIEW"
}
```

### Example: invalid transition (rejected)

```http
PATCH /api/applications/{id}/status
Content-Type: application/json

{
  "newStatus": "INTERVIEW"
}
```
If the application's current status is `REJECTED`, this returns:
```json
{
  "status": 409,
  "error": "Invalid Status Transition",
  "message": "Cannot move from REJECTED to INTERVIEW. Allowed next statuses: []"
}
```

### Example: analytics response

```json
{
  "totalApplications": 12,
  "statusBreakdown": {
    "APPLIED": 5,
    "INTERVIEW": 3,
    "OFFER": 1,
    "REJECTED": 3
  },
  "successRatePercent": 8.33,
  "activeApplications": 8,
  "staleApplications": 2
}
```

---

## Scheduled Job

| Job | Schedule | What it does |
|---|---|---|
| Staleness check | Daily, 8:00 AM | Flags any active (non-terminal) application with no status update in `jobtrack.staleness.days-threshold` days (default: 14). Flagged applications appear via `GET /api/applications/stale` until their status changes again. |

Configurable via `application.properties`:
```properties
jobtrack.staleness.days-threshold=14
```

---

## Possible Future Enhancements

- Email/notification integration for stale-application alerts
- Interview round tracking (multiple rounds per application, with dates/feedback)
- Resume/cover-letter version tracking per application
- Time-to-hire analytics (average days from applied to offer)

---

## Author

Abhijeet Jha
