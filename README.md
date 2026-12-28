# Internship management app

Spring Boot mini-project: internship and student follow-up.

- **Administrator**: Thymeleaf pages on http://localhost:8080
- **Teacher and student**: React app on http://localhost:3000

## Run

Docker Desktop must be running.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The database is filled with demo data the first time. Accounts: `admin`, `teacher1`, `teacher2`, `student1`, `student2`, `student3` (no internship yet). They all use `DEMO_PASSWORD` from `.env`.

To start again with an empty database, which **deletes all its data**: `docker compose down -v`.

## Develop

```powershell
docker compose up -d db          # database only
cd backend;  .\mvnw spring-boot:run
cd frontend; npm install; npm run dev
```

Stop the `backend` container first if it is running, because both use port 8080.

Tests (no database needed): `cd backend; .\mvnw test`

## Code structure (`backend/src/main/java/spring/internship`)

| Package | Content |
|---|---|
| `model` | JPA entities |
| `repository` | Spring Data repositories |
| `service` | Business rules: interfaces, with their implementations in `service.impl` |
| `controller.web` | MVC controllers (Thymeleaf) |
| `controller.rest` | REST controllers, under `/api` |
| `dto` | Objects sent and received by the API |
| `security` | Form login for pages, JWT for `/api` |
| `exception` | `NotFoundException` (404), `BusinessException` (409) and their handlers |
| `config` | Demo data |

## REST API

Send the token from the login in each request: `Authorization: Bearer <token>`.

| Method | URL | Who | Action |
|---|---|---|---|
| POST | `/api/auth/login` | everyone | Get a token |
| GET | `/api/auth/me` | teacher, student | Current user |
| GET | `/api/internships` | teacher | Assigned internships |
| GET | `/api/internships/me` | student | Own internship |
| GET | `/api/internships/{id}` | both | One internship |
| GET | `/api/internships/{id}/steps` | both | Progress steps |
| POST | `/api/internships/{id}/steps` | teacher | Add a step |
| PUT, DELETE | `/api/steps/{id}` | teacher | Change or delete a step |
| PUT | `/api/steps/{id}/submit` | student | Declare a step done |
| PUT | `/api/steps/{id}/validate`, `/api/steps/{id}/return` | teacher | Validate or send back |
| GET | `/api/internships/{id}/meetings` | both | Meetings |
| POST | `/api/internships/{id}/meetings` | teacher | Add a meeting |
| PUT, DELETE | `/api/meetings/{id}` | teacher | Change or delete a meeting |
| GET | `/api/internships/{id}/observations` | both | Observations and recommendations |
| POST | `/api/internships/{id}/observations` | teacher | Add one |
| GET | `/api/internships/{id}/deliverables` | both | Deliverables |
| POST | `/api/internships/{id}/deliverables` | student | Add one |
| DELETE | `/api/deliverables/{id}` | student | Delete one |

"Both" means the teacher and the student of that internship only.

Errors return `{"status", "message", "fields"}`: 400 invalid data, 401 not signed in, 403 not allowed, 404 not found, 409 business rule.

## Git

Work on `feature/ssr-*`, `feature/api-*` or `feature/core-*`, then open a Pull Request to `main`.
