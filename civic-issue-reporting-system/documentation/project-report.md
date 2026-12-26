# Project Report – Crowdsourced Civic Issue Reporting and Resolution System (SIH25031)

## 1. Problem statement
Citizens lack a transparent, trackable channel to report civic issues, and administrators lack a central place to prioritise and close them. This project provides a web platform (Theme: Clean & Green Tech, Government of Jharkhand).

## 2. Objectives
Allow citizens to report issues with photo and location; give every complaint a unique reference; let administrators manage status with remarks; preserve a full audit history; give live analytics.

## 3. Roles & use cases
**Citizen:** register, login/logout, dashboard, submit complaint, upload photo, view/search own complaints, track status and history, edit profile.
**Administrator:** login, dashboard analytics, view/search/filter all complaints, view photos and citizen info, update status, add remarks, view history.

## 4. Architecture
```
Browser (HTML/CSS/JS, Bootstrap, Chart.js)
   │ Fetch API (JSON / multipart, session cookie)
Spring Boot  ── controller → service → repository (Spring Data JPA) ──► MySQL
   │ Spring Security (BCrypt, roles, session)      uploads/ (private image folder)
```
Layers: `controller` (REST), `service` (business rules, transactions, ownership checks), `repository` (JPA), `entity`, `dto` (validation), `security`, `config`, `exception` (uniform JSON errors).

## 5. Database design (ER)
```mermaid
erDiagram
  USERS ||--o{ COMPLAINTS : submits
  COMPLAINTS ||--o{ COMPLAINT_UPDATES : has
  USERS ||--o{ COMPLAINT_UPDATES : creates
  USERS { bigint user_id PK  varchar name  varchar email UK  varchar password_hash  varchar role  datetime created_at }
  COMPLAINTS { bigint complaint_id PK  varchar reference_code UK  bigint user_id FK  varchar title  varchar category  varchar description  varchar location_text  varchar image_path  varchar status  datetime created_at  datetime updated_at }
  COMPLAINT_UPDATES { bigint update_id PK  bigint complaint_id FK  bigint updated_by FK  varchar previous_status  varchar new_status  varchar remarks  datetime updated_at }
```
Indexes on status, category, user_id and complaint_id; unique constraints on email and reference_code.

## 6. Key implementation points
- Status update and history insert run in one `@Transactional` method.
- Reference generation from the DB primary key guarantees uniqueness.
- Ownership enforced in `ComplaintService.authorize`; admin routes enforced by `SecurityConfig` (`hasRole("ADMIN")`).
- Dashboard numbers come from `GROUP BY` queries on real data.

## 7. Security summary
BCrypt hashing; backend-only authorisation; role never taken from client; bean validation; file type + signature + size checks, random file names, protected image endpoint; environment-based DB credentials; generic 500 messages; HTTP-only SameSite cookie.

## 8. Limitations & future work
GPS/map picker, email/SMS notifications, pagination for very large datasets, department assignment, multilingual (Hindi) UI, rate limiting, automated unit/integration tests.

## 9. Testing
See `testing-report.md`. Results must be filled in only after actually executing the tests.
