# API Documentation
Base URL `http://localhost:8080`. Session cookie (`JSESSIONID`) is set by login. Errors: `{"message": "...", "errors": {"field": "..."}}`.

| Method | Path | Role | Description | Success | Typical errors |
|---|---|---|---|---|---|
| POST | /api/auth/register | public | `{name,email,password}` creates a CITIZEN | 201 UserDto | 400 validation, 409 duplicate email |
| POST | /api/auth/login | public | `{email,password}` starts a session | 200 UserDto | 400, 401 invalid credentials |
| POST | /api/auth/logout | any | ends session | 200 | – |
| GET | /api/auth/me | any | current user | 200 | 401 |
| PUT | /api/auth/profile | any | `{name}` | 200 | 400 |
| POST | /api/complaints | citizen | multipart: `category,title,description,location,image?` | 201 ComplaintDto (status PENDING, referenceCode) | 400 validation / bad image, 413 |
| GET | /api/complaints/my?q= | citizen | own complaints (search ref/title) | 200 list | 401 |
| GET | /api/complaints/my/summary | citizen | own counts by status | 200 SummaryDto | 401 |
| GET | /api/complaints/track/{referenceCode} | owner/admin | detail + history | 200 | 403 not owner, 404 |
| GET | /api/complaints/{id} | owner/admin | detail + history | 200 | 403, 404 |
| GET | /api/complaints/{id}/image | owner/admin | photograph bytes | 200 image | 403, 404 |
| GET | /api/admin/complaints?q=&category=&status= | admin | all complaints, filtered | 200 list | 401, 403 |
| GET | /api/admin/complaints/{id} | admin | detail + history | 200 | 404 |
| PATCH | /api/admin/complaints/{id}/status | admin | `{status, remarks?}` – transactional update + history row | 200 ComplaintDto | 400 invalid status / no change / reject without remark |
| GET | /api/admin/summary | admin | total + per-status counts | 200 | 403 |
| GET | /api/admin/analytics | admin | byCategory, byStatus, last7Days | 200 | 403 |

Enums – status: `PENDING, UNDER_REVIEW, IN_PROGRESS, RESOLVED, REJECTED`; category: `POTHOLE, GARBAGE, WATER_LEAKAGE, DRAINAGE, STREETLIGHT, SANITATION, INFRASTRUCTURE, OTHER`.
