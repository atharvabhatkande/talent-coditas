# Talenta API reference

Base URL: `http://localhost:8080`. Responses use `{ "data": ... }`; handled errors use `{ "errors": [{ "message", "statusCode" }] }`.

Except for the public endpoints listed below, send `Authorization: Bearer <accessToken>`. Do not send `X-User-Id` or `X-Role`; the gateway creates them from the verified token.

## Public authentication

| Method and path | Body |
|---|---|
| `POST /api/auth/bootstrap-admin` | `{ "email", "firstName", "lastName", "password" }` |
| `POST /api/auth/admin/login` | `{ "email", "password" }` |
| `POST /api/auth/request-code` | `{ "email" }` |
| `POST /api/auth/verify-code` | `{ "email", "code" }` |
| `POST /api/auth/refresh` | `{ "refreshToken" }` |
| `POST /api/auth/logout` | `{ "refreshToken" }` |

`admin/login`, `verify-code`, and `refresh` return `{ accessToken, refreshToken, userId, role }` within `data`. Admin passwords must be 12 to 72 characters.

## Admin account management

All endpoints in this section require an `ADMIN` access token.

| Method and path | Body |
|---|---|
| `POST /api/auth/admin/users` | `{ "email", "firstName", "lastName", "role": "CANDIDATE" | "RECRUITER" }` |
| `PATCH /api/auth/admin/users/{id}/role` | `{ "role": "CANDIDATE" | "RECRUITER" }` |
| `DELETE /api/auth/admin/users/{id}` | — |

## Job browsing and profiles

`GET /api/jobs` and `GET /api/jobs/{id}` are public and return open postings.

| Method and path | Role | Body |
|---|---|---|
| `PUT /api/jobs/candidates/me` | Candidate | `{ "highestEducation", "yearsOfExperience", "profilePhoto", "summary" }` |
| `GET /api/jobs/candidates/me` | Candidate | — |
| `POST /api/jobs/candidates/me/skills` | Candidate | `{ "name" }` |
| `POST /api/jobs/candidates/me/experience` | Candidate | `{ "company", "position", "description", "startDate": "YYYY-MM-DD", "endDate": "YYYY-MM-DD", "current": false }` |
| `PUT /api/jobs/recruiters/me` | Recruiter | `{ "companyName", "companyDescription" }` |
| `GET /api/jobs/recruiters/me` | Recruiter | — |
| `POST /api/jobs` | Recruiter | `{ "title", "description", "requirements", "department", "experienceRequired", "jobRole" }` |
| `GET /api/jobs/my?page=0&size=10` | Recruiter | — |
| `PATCH /api/jobs/{id}/close` | Recruiter owner | — |

## Applications and offers

| Method and path | Role | Body |
|---|---|---|
| `POST /api/applications` | Candidate | `{ "jobId", "resumeUrl", "resumeText", "coverLetter" }` |
| `GET /api/applications/me` | Candidate | — |
| `GET /api/applications/{id}` | Candidate owner, job-owner recruiter, or admin | — |
| `GET /api/applications/job/{jobId}` | Recruiter job owner | — |
| `GET /api/applications/admin/all` | Admin | — |
| `PATCH /api/applications/{id}/status` | Recruiter job owner | `{ "status": "INTERVIEW" | "HOLD" | "REJECTED", "comment": "optional" }` |
| `POST /api/applications/{id}/offer` | Recruiter job owner | `{ "comments": "optional", "expiresAt": "2026-12-31T12:00:00Z" }` |
| `PATCH /api/applications/{id}/offer/respond` | Candidate owner | `{ "status": "ACCEPTED" | "DECLINED" }` |

There are no AI, screening, email-notification, in-app notification, or SSE endpoints in this version.
