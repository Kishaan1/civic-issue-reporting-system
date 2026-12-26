# CivicConnect – Crowdsourced Civic Issue Reporting and Resolution System
**SIH25031 · Clean & Green Tech · Government of Jharkhand**

Citizens report civic problems (potholes, garbage, leaks, drainage, streetlights, sanitation…) with a description, location and optional photo.
Administrators review complaints, change status, add remarks and monitor live analytics. Every complaint gets a unique reference such as `CIVIC-2026-00001`.

> **Status of this code:** it was written and statically reviewed, but it has **not been compiled or run** in the environment where it was generated
> (no Maven/network access there). Run the steps below plus `scripts/smoke-test.sh`, then record real results in `documentation/testing-report.md`.

## Tech stack
Spring Boot 3.3 (Web, Data JPA, Security, Validation), Java 17, MySQL 8, Maven · HTML5/CSS3/JS, Bootstrap 5, Chart.js, Fetch API.

## Folder structure
```
civic-issue-reporting-system/
├── backend/        Spring Boot app (config, controller, dto, entity, repository, service, security, exception)
├── frontend/       Static pages, css/, js/, assets/  (served by Spring Boot from ../frontend)
├── database/       schema.sql
├── documentation/  project-report.md, api-documentation.md, testing-report.md, presentation-outline.md
├── postman/        civic-api.postman_collection.json
├── scripts/        smoke-test.sh (curl-based end-to-end test)
└── README.md
```

## Prerequisites
JDK 17+, Maven 3.9+, MySQL 8 running locally, internet access in the browser (Bootstrap, Bootstrap Icons, Chart.js and Google Fonts load from CDNs).

## Run it
1. **Database** – start MySQL. The database `civic_db` is created automatically. (Or run `database/schema.sql` in MySQL Workbench and start the backend with `DDL_AUTO=none`.)
2. **Configure credentials via environment variables** (never commit them):
   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD='your-mysql-password'
   # optional: DB_URL, ADMIN_EMAIL, ADMIN_PASSWORD, UPLOAD_DIR, SEED_DEMO=false, PORT
   ```
   Windows PowerShell: `$env:DB_PASSWORD="your-mysql-password"`
3. **Start** (from the `backend` folder – the frontend is served from `../frontend`):
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Open **http://localhost:8080** – frontend and API share one origin, so there is no CORS setup and the session cookie just works.

If you open the HTML files directly from disk or another server, API calls will fail; always use the URL above.

## Demo accounts (created on first start)
| Role | Email | Password |
|---|---|---|
| Administrator | `admin@civic.local` | `Admin@12345` (override with `ADMIN_EMAIL` / `ADMIN_PASSWORD`; **change for any real deployment**) |
| Citizen | `demo@citizen.com` | `Citizen@123` |
| Citizen | `rahul@citizen.com` | `Citizen@123` |

Six sample complaints in various statuses are seeded. Set `SEED_DEMO=false` to skip demo citizens/complaints (the admin is always created if missing).

## Demonstration script (acceptance workflow)
1. Register a new citizen at `/register.html` → you are signed in automatically.
2. **Submit New Complaint**: choose a category, title, description, location, attach a JPG/PNG → note the reference number.
3. Logout, login as **admin** → the complaint appears on the dashboard (cards, charts, recent list).
4. **Manage Complaints** → search/filter → use the pencil button: set *Under Review* or *In Progress* and add a remark → Save.
5. Open **History** (clock button) or the complaint detail page → previous statuses are preserved with admin name and timestamp.
6. Login as the citizen → **Track Complaint** → see the new status, remark, progress stepper and timeline.
7. Back as admin → dashboard counts and charts reflect the change.

## Automated smoke test
With the backend running: `./scripts/smoke-test.sh` (needs `curl` and `python3`). It exercises registration, duplicate email, login, validation, invalid image,
reference format/uniqueness, ownership checks, role checks, status updates, history and dashboard totals, and prints PASS/FAIL per case.
Postman: import `postman/civic-api.postman_collection.json`.

## Design decisions & assumptions
- **Session authentication** (HTTP-only, SameSite=Lax cookie) instead of JWT: simplest secure option for a same-origin app. CSRF tokens are disabled because the API accepts only JSON/multipart; revisit if you host the frontend on another origin.
- Roles are never accepted from the client; registration always creates `CITIZEN`. The first `ADMIN` is created from environment configuration.
- Reference number = `CIVIC-<year>-<5-digit database id>`, generated on the backend from the primary key, so it is unique by construction.
- Photos are validated by extension **and** file signature (JPG/PNG, max 5 MB), stored with random names outside the web root, and served only through `/api/complaints/{id}/image` after an ownership/admin check.
- The initial "Complaint submitted" event is stored as the first history row (`previous_status = NULL`).
- Rejecting a complaint requires a remark. Remarks alone can be added without changing status.
- Location is a free-text address (GPS/maps are a future enhancement). Timestamps are stored and sent as UTC and shown in the browser's local time.
- Citizens can track only their own complaints, including by reference number (another user's reference returns 403).
- Charts, tables and cards read only from backend APIs; nothing is hard-coded or kept in localStorage.

## Not included (be honest in your submission)
Real screenshots (capture them after running the app), a `.pptx` file (an outline is in `documentation/presentation-outline.md`), executed test results, email/SMS notifications, GPS/maps.
