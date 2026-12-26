# CivicConnect — Crowdsourced Civic Issue Reporting and Resolution System

**SIH25031 · Clean & Green Tech · Government of Jharkhand**

This workspace contains the **CivicConnect** web application inside [`civic-issue-reporting-system/`](civic-issue-reporting-system/).

## Workspace Structure

```text
d:\civic-issue-reporting-system\
├── README.md                          # Workspace overview (this file)
└── civic-issue-reporting-system\      # Main application repository
    ├── backend\                       # Spring Boot 3.3 (Java 17, Maven, Spring Security, JPA)
    ├── frontend\                      # HTML5, CSS3, Bootstrap 5, Chart.js, Fetch API
    ├── database\                      # schema.sql
    ├── documentation\                 # Project, API, testing, and presentation docs
    ├── postman\                       # civic-api.postman_collection.json
    ├── scripts\                       # smoke-test.sh
    └── README.md                      # Detailed project documentation
```

## Quick Start

### Prerequisites
- **JDK 17+**
- **Maven 3.9+**
- **MySQL 8** running on `localhost:3306`

### Run the Application
1. Start MySQL 8 (the `civic_db` database is created automatically on startup).
2. Set database credentials if your MySQL `root` user has a password:
   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your-mysql-password"
   ```
3. Start the Spring Boot backend from `civic-issue-reporting-system\backend` (the frontend is served from `../frontend` on the same origin):
   ```powershell
   cd civic-issue-reporting-system\backend
   mvn spring-boot:run
   ```
4. Open **http://localhost:8080** in your browser.

## Demo Accounts (Seeded on First Start)

| Role | Email | Password | Login URL |
|---|---|---|---|
| **Administrator** | `admin@civic.local` | `Admin@12345` | http://localhost:8080/admin-login.html |
| **Citizen** | `demo@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |
| **Citizen** | `rahul@citizen.com` | `Citizen@123` | http://localhost:8080/login.html |

For full design notes, API details, and testing instructions, see [`civic-issue-reporting-system/README.md`](civic-issue-reporting-system/README.md).
