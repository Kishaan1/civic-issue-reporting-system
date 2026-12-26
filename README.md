<div align="center">

<!-- Self-Hosted Animated Hero Banner -->
<img src="./assets/hero-banner.svg" width="100%" alt="CivicConnect Hero Banner" />

<!-- Dynamic Typing SVG -->
<a href="#core-modules--features">
  <img src="https://readme-typing-svg.demolab.com?font=Inter&weight=700&size=20&duration=3000&pause=1000&color=1673E8&center=true&vCenter=true&width=900&lines=Report+Potholes%2C+Streetlights+%26+Water+Leaks;Track+Live+Municipal+Resolution+Timelines;Data-Driven+Civic+Analytics+for+Smart+Cities" alt="Typing SVG" />
</a>

<br/><br/>

<!-- Live Dynamic Badges -->
<p>
  <a href="https://civic-issue-reporting-system-6.onrender.com" target="_blank"><img src="https://img.shields.io/badge/Live_Demo-Render-1673E8?style=for-the-badge&logo=render&logoColor=white" alt="Live Demo on Render" /></a>
  <img src="https://img.shields.io/badge/SIH25031-Clean_%26_Green_Tech-35B96A?style=for-the-badge&logo=leaflet&logoColor=white" alt="SIH25031" />
  <img src="https://img.shields.io/badge/Version-1.0.0-123B68?style=for-the-badge" alt="Version" />
  <img src="https://img.shields.io/badge/Build-Passing-16A34A?style=for-the-badge&logo=githubactions&logoColor=white" alt="Build Status" />
  <img src="https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge" alt="License" />
</p>
<p>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8" />
  <img src="https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white" alt="Bootstrap 5" />
  <img src="https://img.shields.io/badge/Chart.js-4.4-FF6384?style=for-the-badge&logo=chartdotjs&logoColor=white" alt="Chart.js" />
</p>

<p>
  <strong>Empowering citizens to report local infrastructure issues (potholes, broken streetlights, garbage overflow, water leaks) in real time and track municipal resolution.</strong>
</p>

<p>
  <a href="https://civic-issue-reporting-system-6.onrender.com" target="_blank"><strong>🌐 Live App</strong></a> •
  <a href="#visual-demo">Demo</a> •
  <a href="#core-modules--features">Features</a> •
  <a href="#system-workflow--architecture">Architecture</a> •
  <a href="#quick-start--setup">Setup</a> •
  <a href="#rest-api-reference">API Docs</a>
</p>

</div>

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:123B68,50:1673E8,100:35B96A&height=3" width="100%" alt="Divider" />

> [!NOTE]
> **Problem Statement & Impact (SIH25031 — Clean & Green Tech · Government of Jharkhand):**
> Citizens often lack a transparent, verifiable channel to report everyday civic failures such as potholes, garbage overflow, and broken streetlights. **CivicConnect** bridges citizens and municipal authorities with **sub-second `CIVIC-YYYY-NNNNN` reference generation**, **magic-byte `JPG`/`PNG` image verification**, **role-guarded same-origin sessions**, and **immutable `ComplaintUpdate` audit trails**—driving faster municipal turnaround and full public accountability.

## Visual Demo

<div align="center">

<p>
  🚀 <strong>Live Deployed App:</strong> <a href="https://civic-issue-reporting-system-6.onrender.com" target="_blank">https://civic-issue-reporting-system-6.onrender.com</a><br/>
  <sub>Citizen: <code>demo@citizen.com</code> / <code>Citizen@123</code> &nbsp;·&nbsp; Admin: <code>admin@civic.local</code> / <code>Admin@12345</code></sub>
</p>

<img src="./assets/civicconnect-ppt-demo.gif" width="90%" style="border-radius:12px" alt="CivicConnect SIH25031 Presentation Slideshow" />

<br/><sub><i>Auto-advancing SIH25031 presentation walkthrough (14 slides · 3.5s per slide) — Citizen Portal, Admin Console, Architecture &amp; Live Workflow</i></sub>

<br/><br/>

### 📸 Application Screenshots

<table>
  <tr>
    <th align="center">Citizen Portal</th>
    <th align="center">Admin Analytics Console</th>
  </tr>
  <tr>
    <td align="center">
      <img src="./assets/citizen-portal.png" width="100%" alt="CivicConnect Citizen Portal Dashboard" />
      <br/><sub><i>Cinematic hero, count-up KPIs, quick report tiles &amp; live status timeline</i></sub>
    </td>
    <td align="center">
      <img src="./assets/admin-console.png" width="100%" alt="CivicConnect Administrator Command Console" />
      <br/><sub><i>6 live status cards, Chart.js Category Doughnut, Trend Line &amp; triage table</i></sub>
    </td>
  </tr>
</table>

</div>

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:35B96A,50:1673E8,100:123B68&height=3" width="100%" alt="Divider" />

## Core Modules & Features

| Module | Key Capabilities |
| :--- | :--- |
| **Citizen Portal** | • **Cinematic Dashboard**: Staggered entrance animations, count-up KPIs (`Total`, `Pending`, `In Progress`, `Resolved`), interactive status filter tabs, and `Latest Resolution Journey` spotlight.<br>• **Issue Reporting**: Multipart form with drag-and-drop `JPG`/`PNG` upload (max `5 MB`, magic-byte & extension verified) and instant unique reference ID (`CIVIC-YYYY-NNNNN`).<br>• **Live Tracking & Notifications**: Vertical 4-step progress timeline with official administrator remarks and a real-time notification bell (`GET /api/complaints/my/notifications`).<br>• **Self-Service Management**: Search, filter, sort, and paginate personal reports (`my-complaints.html`) and manage profile details (`profile.html`). |
| **Municipal / Admin Console** | • **Executive Overview**: 6 live status cards (`Total`, `Pending`, `Under Review`, `In Progress`, `Resolved`, `Rejected`) with refreshable metrics.<br>• **Interactive Analytics**: Chart.js Category Doughnut (with time-range filter), 7-Day/Monthly Trend Line, and Resolution Rate KPIs (`admin-analytics.html`).<br>• **Complaint Workflow**: Search by ID/title/citizen/location, filter by category/status/date, sort columns, paginate, and update status with confirmation modals (`Remarks` enforced on `REJECTED`).<br>• **User Directory & Settings**: Live MySQL-backed citizen/admin directory (`GET /api/admin/users`) and administrator profile settings. |
| **Security & Integrity** | • **Same-Origin Session Auth**: HTTP-only `SameSite=Lax` `JSESSIONID` cookies via Spring Security (`BCrypt` password hashing).<br>• **Strict Ownership Guards**: Citizens can access only their own complaints and streamed photos (`/api/complaints/{id}/image`); `/api/admin/**` requires `ROLE_ADMIN`.<br>• **Immutable Audit Log**: Every submission and status change writes a timestamped `ComplaintUpdate` record in MySQL within a single transaction. |

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:123B68,50:1673E8,100:35B96A&height=3" width="100%" alt="Divider" />

## System Workflow & Architecture

```mermaid
flowchart LR
    A["Citizen Portal<br/>(Title, Category & Photo)"] --> B["Spring Boot API<br/>(Validate & Assign CIVIC-ID)"]
    B --> C["MySQL 8 (civic_db)<br/>(Save Complaint & PENDING Row)"]
    C --> D["Admin Console<br/>(Verify, Update Status & Remarks)"]
    D --> E["Live Citizen Tracking<br/>(Notifications & Timeline)"]
    E ~~~ S[" "]
    style S fill:transparent,stroke:transparent,color:transparent
```

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:35B96A,50:1673E8,100:123B68&height=3" width="100%" alt="Divider" />

## Quick Start & Setup

<details>
<summary><b>1. Prerequisites & Environment Variables</b></summary>

Ensure **JDK 17+**, **Maven 3.9+**, and **MySQL 8** (running on `localhost:3306`) are installed. Override defaults in `civic-issue-reporting-system/backend/src/main/resources/application.properties` via environment variables:

```env
PORT=8080
DB_URL=jdbc:mysql://localhost:3306/civic_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-mysql-password
DDL_AUTO=update
UPLOAD_DIR=./uploads
FRONTEND_DIR=../frontend/
ADMIN_EMAIL=admin@civic.local
ADMIN_PASSWORD=Admin@12345
ADMIN_NAME=System Administrator
SEED_DEMO=true
```

</details>

<details>
<summary><b>2. Installation & Running Locally</b></summary>

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/civic-issue-reporting-system.git
cd civic-issue-reporting-system/civic-issue-reporting-system/backend

# 2. Configure MySQL password (Windows PowerShell)
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"

# 3. Build and run Spring Boot (serves ../frontend on http://localhost:8080)
mvn spring-boot:run
```

**Seeded Demo Accounts** (created on first startup when `SEED_DEMO=true`):

| Role | Email | Password | Portal URL |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@civic.local` | `Admin@12345` | http://localhost:8080/admin-login.html |
| **Citizen** | `demo@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |
| **Citizen** | `rahul@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |

</details>

<details>
<summary><b>3. Automated Smoke Test</b></summary>

With the backend running on port `8080` (`curl` and `python3` required):

```bash
cd civic-issue-reporting-system
./scripts/smoke-test.sh
```

</details>

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:123B68,50:1673E8,100:35B96A&height=3" width="100%" alt="Divider" />

## REST API Reference

<details>
<summary><b>Authentication Endpoints (<code>/api/auth</code>)</b></summary>

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new `CITIZEN` account (`{ name, email, password }`) |
| `POST` | `/api/auth/login` | Public | Authenticate and issue `JSESSIONID` session cookie |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate session and clear `JSESSIONID` |
| `GET` | `/api/auth/me` | Authenticated | Retrieve current signed-in user profile |
| `PUT` | `/api/auth/profile` | Authenticated | Update display name (`{ name }`) |

</details>

<details>
<summary><b>Citizen Complaint Endpoints (<code>/api/complaints</code>)</b></summary>

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/complaints` | Authenticated | Submit complaint (`multipart/form-data` with optional `JPG`/`PNG`) |
| `GET` | `/api/complaints/my` | Authenticated | List current user's complaints (optional `?q=` search) |
| `GET` | `/api/complaints/my/summary` | Authenticated | Status counts for current citizen |
| `GET` | `/api/complaints/my/notifications` | Authenticated | Recent status updates & admin remarks for current citizen |
| `GET` | `/api/complaints/track/{referenceCode}` | Owner / Admin | Track complaint & full audit history by reference ID |
| `GET` | `/api/complaints/{id}` | Owner / Admin | Fetch complaint details & history |
| `GET` | `/api/complaints/{id}/image` | Owner / Admin | Stream uploaded photo evidence |

</details>

<details>
<summary><b>Administrator Endpoints (<code>/api/admin</code> · <code>ROLE_ADMIN</code>)</b></summary>

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/complaints` | `ROLE_ADMIN` | List/filter all complaints (`?q=&category=&status=`) |
| `GET` | `/api/admin/complaints/{id}` | `ROLE_ADMIN` | Get complaint details with full audit history |
| `PATCH` | `/api/admin/complaints/{id}/status` | `ROLE_ADMIN` | Update status & append remark (`{ status, remarks }`) |
| `GET` | `/api/admin/summary` | `ROLE_ADMIN` | System-wide status counts |
| `GET` | `/api/admin/analytics` | `ROLE_ADMIN` | Counts by category, status, and last 7 days |
| `GET` | `/api/admin/users` | `ROLE_ADMIN` | List all registered citizens and administrators |

</details>

<!-- Animated Divider -->
<img src="https://capsule-render.vercel.app/api?type=rect&color=0:123B68,50:1673E8,100:35B96A&height=3" width="100%" alt="Divider" />

## 👥 Team & Acknowledgments

Built for **Smart India Hackathon (SIH25031)** under the **Clean & Green Tech** theme.

| Member | Role | Focus Area | GitHub |
| :--- | :--- | :--- | :--- |
| **Team Member 1** | Backend Engineer | Spring Boot, Security, JPA & File Storage | [@github-handle](https://github.com/github-handle) |
| **Team Member 2** | Frontend & UI/UX Designer | Citizen/Admin Portals, Motion UI & Chart.js | [@github-handle](https://github.com/github-handle) |
| **Team Member 3** | Database & QA Engineer | MySQL Schema, Data Seeding & Smoke Testing | [@github-handle](https://github.com/github-handle) |

## 📄 License

This project is licensed under the **MIT License** — feel free to use, modify, and distribute it with attribution.

<div align="center">
  <img src="https://capsule-render.vercel.app/api?type=waving&color=0:35B96A,50:1673E8,100:123B68&height=110&section=footer" width="100%" alt="CivicConnect Footer" />
</div>
