# CivicConnect — Deep Technical Walkthrough & Architecture Guide

**SIH25031 · Clean & Green Tech · Government of Jharkhand**  
**Crowdsourced Civic Issue Reporting and Resolution System**

This document provides an in-depth technical walkthrough of **CivicConnect**, located in [`civic-issue-reporting-system/`](civic-issue-reporting-system/). It covers the end-to-end architecture, database schema, security model, backend services, frontend design/motion system, REST APIs, and local deployment.

---

## 1. System Overview & Architectural Philosophy

CivicConnect is built as a **monolithic, same-origin web application**:
- **Single-Origin Serving**: Spring Boot serves the static HTML5/CSS3/JS frontend directly from `../frontend/` (`spring.web.resources.static-locations=file:${FRONTEND_DIR:../frontend/}` with `cache.period=0`). Because the UI and `/api/**` share `http://localhost:8080`, browser session cookies work natively without CORS preflight overhead.
- **Session-Based Security**: Uses stateful HTTP-only `SameSite=Lax` `JSESSIONID` cookies managed by Spring Security (`HttpSessionSecurityContextRepository`), with 2-hour session timeout (`server.servlet.session.timeout=2h`).
- **Audit-First Data Model**: Every complaint submission and administrator action is recorded as an immutable row in `complaint_updates` within the same `@Transactional` boundary as the status change.

```mermaid
flowchart LR
    Browser["Browser (Citizen & Admin Portals)"] -->|Same-Origin HTTP + JSESSIONID| Filter["Spring Security FilterChain"]
    Filter -->|/api/auth/*| AuthC["AuthController"]
    Filter -->|/api/complaints/*| CompC["ComplaintController"]
    Filter -->|/api/admin/* (ROLE_ADMIN)| AdminC["AdminController"]
    AuthC --> AuthS["AuthService"]
    CompC --> CompS["ComplaintService"]
    AdminC --> CompS
    AdminC --> UserR["UserRepository"]
    CompS --> FileS["FileStorageService"]
    AuthS --> DB["MySQL 8 (civic_db)"]
    CompS --> DB
    UserR --> DB
    FileS --> Disk["Local Storage (UPLOAD_DIR)"]
```

---

## 2. Database Schema & Entity-Relationship Model

Hibernate (`DDL_AUTO=update`) auto-creates `civic_db` on startup, or you can provision it manually using [`database/schema.sql`](civic-issue-reporting-system/database/schema.sql) and run with `DDL_AUTO=none`. All timestamps are stored and serialized in **UTC** (`spring.jpa.properties.hibernate.jdbc.time_zone=UTC`).

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : "submits (user_id)"
    USERS ||--o{ COMPLAINT_UPDATES : "performs (updated_by)"
    COMPLAINTS ||--o{ COMPLAINT_UPDATES : "tracks history (complaint_id)"

    USERS {
        BIGINT user_id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role "CITIZEN | ADMIN"
        DATETIME created_at
    }

    COMPLAINTS {
        BIGINT complaint_id PK
        VARCHAR reference_code UK "CIVIC-YYYY-NNNNN"
        BIGINT user_id FK
        VARCHAR title
        VARCHAR category
        VARCHAR description
        VARCHAR location_text
        VARCHAR image_path
        VARCHAR status "PENDING | UNDER_REVIEW | IN_PROGRESS | RESOLVED | REJECTED"
        DATETIME created_at
        DATETIME updated_at
    }

    COMPLAINT_UPDATES {
        BIGINT update_id PK
        BIGINT complaint_id FK
        BIGINT updated_by FK
        VARCHAR previous_status
        VARCHAR new_status
        VARCHAR remarks
        DATETIME updated_at
    }
```

### Key Indexes & Constraints
- **`users`**: Unique index `uk_users_email` on `email`; check constraint `chk_users_role` (`CITIZEN`, `ADMIN`).
- **`complaints`**: Unique index `uk_complaint_reference` on `reference_code`; secondary indexes `idx_complaint_status`, `idx_complaint_category`, and `idx_complaint_user` for fast filtering; check constraint `chk_complaint_status`.
- **`complaint_updates`**: Index `idx_update_complaint` on `complaint_id`; `ON DELETE CASCADE` on `complaint_id` so history is tied to complaint lifecycle.

---

## 3. Backend Deep Dive (`backend/`)

### 3.1 Authentication & Role Enforcement (`SecurityConfig`, `AuthController`, `AuthService`)
- **Public Routes**: `/api/auth/register`, `/api/auth/login`, and static frontend assets (`/**`).
- **Protected Routes**: All `/api/**` routes require authentication (`401` JSON via `authenticationEntryPoint`), and `/api/admin/**` requires `ROLE_ADMIN` (`403` JSON via `accessDeniedHandler`).
- **CSRF**: Disabled because the API accepts only JSON/multipart payloads and relies on `SameSite=Lax` session cookies.
- **Role Safety**: `AuthService.register()` always assigns `Role.CITIZEN` server-side—roles are never accepted from client payloads. Passwords are hashed with `BCryptPasswordEncoder` and validated with `@Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$")`.
- **Login Flow**: `AuthController.login()` authenticates via `AuthenticationManager`, creates a new `SecurityContext`, and explicitly persists it via `HttpSessionSecurityContextRepository.saveContext()` to issue the `JSESSIONID` cookie.

```mermaid
sequenceDiagram
    participant U as Citizen / Admin Browser
    participant AC as AuthController
    participant AM as AuthenticationManager
    participant SR as SecurityContextRepository
    participant CC as ComplaintController

    U->>AC: POST /api/auth/login {email, password}
    AC->>AM: authenticate(email, password)
    AM-->>AC: CivicUserDetails (id, role)
    AC->>SR: saveContext(ctx, req, res)
    AC-->>U: 200 OK UserDto + Set-Cookie: JSESSIONID
    U->>CC: GET /api/complaints/my (Cookie: JSESSIONID)
    CC-->>U: 200 OK List<ComplaintDto>
```

### 3.2 Complaint Lifecycle & Reference Code Generation (`ComplaintService`)
1. **Atomic Reference ID**: When `ComplaintService.create()` saves a new complaint, it first assigns a temporary `TMP-<uuid>` placeholder, calls `complaints.saveAndFlush(c)` to obtain the auto-incremented MySQL primary key `c.getId()`, and then formats the final reference code:
   `String.format("CIVIC-%d-%05d", Year.now().getValue(), c.getId())` (e.g. `CIVIC-2026-00001`). Because the primary key is unique, reference codes are guaranteed collision-free.
2. **Initial Audit Entry**: Every creation logs an initial `ComplaintUpdate` row with `previousStatus = null`, `newStatus = PENDING`, and `remarks = "Complaint submitted"`.
3. **Ownership Enforcement**: `ComplaintService.authorize()` verifies that non-admin users can only read, track, or fetch images for complaints where `complaint.user.id == me.id` (otherwise `403 Forbidden`).
4. **Status Transitions (`updateStatus`)**:
   - Rejects no-op updates (same status with empty remarks).
   - Enforces mandatory administrator remarks when transitioning to `REJECTED`.
   - Updates `complaint.status`, `complaint.updatedAt`, and inserts a `ComplaintUpdate` row in one transaction.

### 3.3 Secure File Upload & Streaming (`FileStorageService`)
- **Size & Extension Guard**: Enforces a 5 MB limit (`spring.servlet.multipart.max-file-size=5MB` + `FileStorageService.MAX_BYTES`) and restricts extensions to `jpg`, `jpeg`, `png`.
- **Magic-Byte Verification**: Reads the raw file header bytes (`FF D8 FF` for JPEG, `89 50 4E 47` for PNG) to prevent renamed non-image uploads.
- **Path Traversal Protection**: Stores files under `UPLOAD_DIR` with `UUID.randomUUID()` filenames and validates `root.resolve(name).normalize().startsWith(root)` on read.
- **Protected Image Delivery**: Images are never exposed as static files; they are streamed through `GET /api/complaints/{id}/image` after ownership/admin authorization with `Cache-Control: no-store, private`.

### 3.4 Live Analytics, Notifications & Error Handling
- **Admin Analytics (`ComplaintService.analytics()`)**: Aggregates counts by `Category.getLabel()`, `Status.getLabel()`, and daily submission counts over the last 7 days (`AnalyticsDto`).
- **Citizen Notifications (`ComplaintService.myNotifications()`)**: Queries `ComplaintUpdateRepository.findTop15ByComplaint_User_IdOrderByUpdatedAtDescIdDesc(userId)` to return real status transitions and admin remarks (`NotificationDto`).
- **Global Error Contract (`GlobalExceptionHandler`)**: Normalizes `ApiException`, Bean Validation `BindException` (returning field-level `errors` map), `BadCredentialsException` (`401`), and `MaxUploadSizeExceededException` (`413`) into consistent `{ "message": "...", "errors": {...} }` JSON responses.
- **Startup Seeding (`DataSeeder`)**: Ensures the default `ADMIN` exists on every boot and, when `SEED_DEMO=true`, seeds 2 demo citizens (`demo@citizen.com`, `rahul@citizen.com`) and 6 sample complaints across all 5 statuses.

---

## 4. Frontend Architecture & Motion UI/UX (`frontend/`)

### 4.1 Core Shared Layer
- **[`frontend/css/style.css`](civic-issue-reporting-system/frontend/css/style.css)**:
  - **Design Tokens**: Primary Navy (`#123B68`), Secondary Blue (`#1673E8`), Accent Green (`#35B96A`), Background (`#F4F7FC`), Surface (`#FFFFFF`), Text (`#152A4A` / `#718096`), Border (`#E5EAF1`), plus semantic status pill styles.
  - **GPU-Composited Motion Layer**: Uses `transform` and `opacity` keyframes (`sidebarIn`, `slideUpFade`, `fadeIn`, `toastSlideIn`, `cloudFloat`, `treeSway`, `leafFloat`, `timelineDraw`, `bellRing`, `spinSlow`, `checkPop`) and diagonal hover sheen sweeps on `.btn-report` and `.citizen-stat`.
  - **Accessibility**: Honors `@media (prefers-reduced-motion: reduce)` by disabling animations/transitions and revealing scroll-gated sections immediately.
- **[`frontend/js/common.js`](civic-issue-reporting-system/frontend/js/common.js)**:
  - `api(path, opts)`: Same-origin `fetch` wrapper with structured error parsing.
  - `initPage(role, active)`: Auth guard (`/api/auth/me`), role redirect protection, collapsible sidebar (`localStorage`), topbar search, profile dropdown, and live notification bell (for citizens, reads `/api/complaints/my/notifications` with per-user read/unread state).
  - `animateCounter()` (`requestAnimationFrame` cubic ease-out) & `initScrollReveals()` (`IntersectionObserver` one-time reveals).
  - Reusable `confirmDialog()`, `toast()`, `stepper()`, `timeline()`, and `complaintDetailHtml()`.

### 4.2 Screen-by-Screen Walkthrough

| Portal | Page | Purpose & Key Capabilities |
|---|---|---|
| **Public** | [`index.html`](civic-issue-reporting-system/frontend/index.html) | Landing page with hero CTAs, 4-step workflow, 8 category cards, platform benefits, and live stats (when signed in) |
| **Citizen** | [`register.html`](civic-issue-reporting-system/frontend/register.html) | Split-screen registration (`POST /api/auth/register`) with validation, password toggle, and auto-login |
| **Citizen** | [`login.html`](civic-issue-reporting-system/frontend/login.html) | Citizen sign-in (`POST /api/auth/login`), remember email, password toggle, link to Admin Login |
| **Citizen** | [`citizen-dashboard.html`](civic-issue-reporting-system/frontend/citizen-dashboard.html) | Cinematic layered cityscape hero with pointer parallax, 4 count-up KPIs, Bento `Recent Complaints` with status filter tabs (`All`, `Active`, `Resolved`), `Latest Resolution Journey` spotlight, quick category tiles, and animated empty state |
| **Citizen** | [`submit-complaint.html`](civic-issue-reporting-system/frontend/submit-complaint.html) | Grouped form, drag-and-drop JPG/PNG preview & remove button, loading state, and `CIVIC-YYYY-NNNNN` confirmation |
| **Citizen** | [`my-complaints.html`](civic-issue-reporting-system/frontend/my-complaints.html) | Search, status & category filters, submission date sorting, 10-per-page pagination, and mobile card view |
| **Citizen** | [`track-complaint.html`](civic-issue-reporting-system/frontend/track-complaint.html) | Reference ID search, quick-pick chips, 4-step progress stepper, and progressive vertical timeline |
| **Citizen** | [`complaint-detail.html`](civic-issue-reporting-system/frontend/complaint-detail.html) | Full complaint metadata, authenticated photo view, admin remarks, and status history |
| **Citizen** | [`profile.html`](civic-issue-reporting-system/frontend/profile.html) | View profile, toggleable `Edit Profile` (`PUT /api/auth/profile`), and password-change UI structure |
| **Admin** | [`admin-login.html`](civic-issue-reporting-system/frontend/admin-login.html) | Restricted admin login verifying `role === 'ADMIN'` |
| **Admin** | [`admin-dashboard.html`](civic-issue-reporting-system/frontend/admin-dashboard.html) | Welcome hero banner with refresh & last-updated timestamp, 6 status KPIs, Category Doughnut (with time filter), Trend Line chart, searchable/sortable/paginated `Recent Complaints`, and `Quick Actions` panel |
| **Admin** | [`manage-complaints.html`](civic-issue-reporting-system/frontend/manage-complaints.html) | Full complaint management with search, category/status/date filters, column sorting, and pagination |
| **Admin** | [`admin-complaint.html`](civic-issue-reporting-system/frontend/admin-complaint.html) | Admin review & status update (`PATCH /api/admin/complaints/{id}/status`) with confirmation modal |
| **Admin** | [`admin-analytics.html`](civic-issue-reporting-system/frontend/admin-analytics.html) | Resolution percentage KPI, 7-day trend, status distribution, horizontal category bar chart, and ranked category breakdown |
| **Admin** | [`admin-users.html`](civic-issue-reporting-system/frontend/admin-users.html) | Registered citizens & administrators directory (`GET /api/admin/users`) with search and role filter |
| **Admin** | [`admin-settings.html`](civic-issue-reporting-system/frontend/admin-settings.html) | Administrator display name update (`PUT /api/auth/profile`) and system summary |

---

## 5. Complete REST API Reference

| Method | Endpoint | Auth | Request / Query | Response |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | Public | `{ name, email, password }` | `201 UserDto` |
| `POST` | `/api/auth/login` | Public | `{ email, password }` | `200 UserDto` + `JSESSIONID` |
| `POST` | `/api/auth/logout` | Authenticated | — | `200` (clears `JSESSIONID`) |
| `GET` | `/api/auth/me` | Authenticated | — | `200 UserDto` |
| `PUT` | `/api/auth/profile` | Authenticated | `{ name }` | `200 UserDto` |
| `POST` | `/api/complaints` | Authenticated | `multipart/form-data`: `title`, `category`, `description`, `location`, `image?` | `201 ComplaintDto` |
| `GET` | `/api/complaints/my` | Authenticated | `?q=` | `200 List<ComplaintDto>` |
| `GET` | `/api/complaints/my/summary` | Authenticated | — | `200 SummaryDto` |
| `GET` | `/api/complaints/my/notifications` | Authenticated | — | `200 List<NotificationDto>` |
| `GET` | `/api/complaints/track/{referenceCode}` | Owner / Admin | Path: `referenceCode` | `200 ComplaintDto` (with `history`) |
| `GET` | `/api/complaints/{id}` | Owner / Admin | Path: `id` | `200 ComplaintDto` (with `history`) |
| `GET` | `/api/complaints/{id}/image` | Owner / Admin | Path: `id` | `200` JPEG/PNG binary |
| `GET` | `/api/admin/complaints` | `ROLE_ADMIN` | `?q=&category=&status=` | `200 List<ComplaintDto>` |
| `GET` | `/api/admin/complaints/{id}` | `ROLE_ADMIN` | Path: `id` | `200 ComplaintDto` (with `history`) |
| `PATCH` | `/api/admin/complaints/{id}/status` | `ROLE_ADMIN` | `{ status, remarks? }` | `200 ComplaintDto` |
| `GET` | `/api/admin/summary` | `ROLE_ADMIN` | — | `200 SummaryDto` |
| `GET` | `/api/admin/analytics` | `ROLE_ADMIN` | — | `200 AnalyticsDto` |
| `GET` | `/api/admin/users` | `ROLE_ADMIN` | — | `200 List<UserDto>` |

---

## 6. Configuration & Local Execution

### Environment Variables ([`application.properties`](civic-issue-reporting-system/backend/src/main/resources/application.properties))

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | `8080` | Server HTTP port |
| `DB_URL` | `jdbc:mysql://localhost:3306/civic_db?...` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | *(empty)* | MySQL password |
| `DDL_AUTO` | `update` | Hibernate schema mode |
| `UPLOAD_DIR` | `./uploads` | Uploaded photo storage path |
| `FRONTEND_DIR` | `../frontend/` | Static frontend directory |
| `ADMIN_EMAIL` | `admin@civic.local` | Seeded admin email |
| `ADMIN_PASSWORD` | `Admin@12345` | Seeded admin password |
| `ADMIN_NAME` | `System Administrator` | Seeded admin name |
| `SEED_DEMO` | `true` | Seed demo citizens & 6 sample complaints |

### Running Locally (Windows PowerShell)
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
cd d:\civic-issue-reporting-system\civic-issue-reporting-system\backend
mvn spring-boot:run
```

### Demo Accounts
| Role | Email | Password | URL |
|---|---|---|---|
| **Administrator** | `admin@civic.local` | `Admin@12345` | http://localhost:8080/admin-login.html |
| **Citizen** | `demo@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |
| **Citizen** | `rahul@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |

### Automated Smoke Test
```bash
cd civic-issue-reporting-system
./scripts/smoke-test.sh
```
