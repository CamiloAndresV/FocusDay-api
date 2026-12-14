# FocusDay API

Spring Boot REST API for FocusDay task persistence and the daily verse.

## Requirements

- Java 21
- PostgreSQL
- A YouVersion Platform app key to load the daily verse

Create the database once in PostgreSQL:

```sql
CREATE DATABASE tasks_db;
```

Run `Copy-Item .env.example .env` in PowerShell, then fill in the PostgreSQL credentials and YouVersion app key. Do not commit `.env`. In the YouVersion Platform portal, register the app and accept the license for RVR1960 (Bible ID 147).

The `.env` file is loaded by Spring Boot from the backend project directory. Alternatively, set the same variables in the process environment. The app key stays on the backend and is never returned to the frontend.

## Run locally (Windows PowerShell)

From the `focusdayapi` directory:

```powershell
.\gradlew.bat bootRun
```

The API starts at `http://localhost:8080`. PostgreSQL settings default to `tasks_db` on `localhost:5432`; override them in `.env` when needed. CORS allows `localhost` and `127.0.0.1` on ports 5500.

## Task API

Task JSON uses the frontend's Spanish field names. Dates use `YYYY-MM-DD`.

```json
{
  "titulo": "Preparar entrega",
  "estado": "pendiente",
  "descripcion": "Revisar el proyecto",
  "fecha": "2026-12-20",
  "prioridad": "alta"
}
```

Allowed states: `pendiente`, `en-proceso`, `completada`. The API also accepts `pending`, `in_progress`, and `done`; responses use the Spanish values. Priorities are `alta`, `media`, and `baja`.

| Method | Endpoint | Result |
| --- | --- | --- |
| GET | `/api/tasks` | List tasks |
| POST | `/api/tasks` | Create a task (201) |
| PUT | `/api/tasks/{id}` | Replace a task (200) |
| DELETE | `/api/tasks/{id}` | Delete a task (204) |
| GET | `/api/verse-of-the-day` | Load today's verse and, when available, its image |

Quick notes remain in browser `localStorage`; they are not user or task records and are not stored in PostgreSQL.

The daily-verse endpoint uses YouVersion's verse-of-the-day, passage, and image APIs. If the key is missing or the external service is unavailable, the endpoint responds with an error instead of returning placeholder verse data.

## Tests

```powershell
.\gradlew.bat test
```

Tests use an in-memory H2 database and do not require a running PostgreSQL server or YouVersion key.
