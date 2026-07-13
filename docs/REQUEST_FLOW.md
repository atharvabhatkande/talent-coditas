# Talenta platform request flow

## Architecture

Talenta is a four-service Spring Boot system. The API gateway is the only public entry point and the only service that validates access JWTs.

| Service | Port | Context path | Responsibility |
|---|---:|---|---|
| API gateway | 8080 | — | Routes requests, validates JWTs, and supplies trusted identity headers. |
| Auth service | 8081 | `/auth/v1` | OTP login, JWT/refresh-token lifecycle, admin account management, and OTP/welcome emails. |
| Job service | 8082 | `/job/v1` | Candidate and recruiter profiles, skills, experience, and job postings. |
| Application service | 8083 | `/application/v1` | Applications, recruiter decisions, and offers. |

There is intentionally no AI/screening component and no notification service. Application submissions go directly to recruiter review. OTP and welcome emails are sent directly by auth-service when SMTP is configured.

## Gateway routes

| Browser path | Upstream service URL |
|---|---|
| `/api/auth/**` | `http://localhost:8081/auth/v1` |
| `/api/jobs/**` | `http://localhost:8082/job/v1` |
| `/api/applications/**` | `http://localhost:8083/application/v1` |

Only port `8080` should be exposed outside the private network. The service ports are intentionally trusted internal endpoints.

## Authentication request flow

### 1. Bootstrap the first admin

`POST /api/auth/bootstrap-admin` is public only while no admin account exists. It requires a password of 12 to 72 characters.

```text
Client
  -> API gateway (public-route allowlist)
  -> auth-service /auth/v1/api/auth/bootstrap-admin
  -> account table with role ADMIN
  -> 201 Created
```

### 2. Admin password login

`POST /api/auth/admin/login` accepts an admin email and password and returns an access/refresh-token pair. The gateway permits this endpoint without an existing access token.

### 3. Request an OTP

`POST /api/auth/request-code` accepts an account email.

```text
Client
  -> API gateway (public-route allowlist)
  -> auth-service finds active account
  -> auth-service creates a six-digit code, valid for ten minutes
  -> otp_code table
  -> auth-service EmailService sends the code through SMTP
  -> 200 OK
```

If a mail sender is unavailable, auth-service logs the email body for local development. Configure `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and optionally `MAIL_FROM` for real delivery.

### 4. Verify an OTP and receive tokens

`POST /api/auth/verify-code` checks that the latest code is correct, unexpired, and unused.

```text
Client
  -> API gateway (public-route allowlist)
  -> auth-service verifies otp_code and marks it used
  -> auth-service creates an HS256 access JWT (15 minutes by default)
  -> auth-service creates a random refresh token (seven days), stores only its SHA-256 hash
  -> { data: { accessToken, refreshToken, userId, role } }
```

The access token has these claims:

```json
{
  "sub": "<account UUID>",
  "role": "ADMIN | CANDIDATE | RECRUITER",
  "email": "user@example.com"
}
```

### 5. Access a protected endpoint

```text
Client
  -> Authorization: Bearer <access token>
  -> API gateway JwtGatewayFilter
       - rejects a missing, expired, malformed, or incorrectly signed token with 401
       - removes client-supplied X-User-Id and X-Role headers
       - adds X-User-Id from JWT sub and X-Role from JWT role
  -> downstream controller
       - checks the required role and resource ownership
  -> service response
```

For example, a recruiter can only read application queues for jobs whose `createdBy` UUID matches `X-User-Id`.

### 6. Refresh or log out

`POST /api/auth/refresh` receives a refresh token, revokes its stored hash, and returns a newly rotated access/refresh pair. `POST /api/auth/logout` revokes the supplied refresh token. Neither endpoint requires an access token.

## Public and protected routes

The only unauthenticated routes are:

- `POST /api/auth/bootstrap-admin`
- `POST /api/auth/admin/login`
- `POST /api/auth/request-code`
- `POST /api/auth/verify-code`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/jobs`
- `GET /api/jobs/{id}` for a UUID job ID

All other browser routes require a valid access JWT. The gateway also allows `OPTIONS` so CORS preflight requests succeed.

## Job and profile flow

Candidates use `X-User-Id` to create their profile, skills, and work experience. Recruiters use the same trusted header to create their recruiter profile and jobs. Job-service records `createdBy` as the recruiter account UUID.

Public job browsing returns only jobs where `is_open = true`. Closing a job is limited to its owner, and application-service also refuses submissions to a closed job.

## Application and offer flow

### Candidate submits an application

```text
Candidate -> gateway -> application-service
  -> job-service internal GET /internal/candidates/user/{userId}
  -> job-service internal GET /internal/jobs/{jobId}
  -> checks candidate profile exists, job is open, and candidate has not applied before
  -> application table, status RECRUITER_REVIEW
  -> 201 Created
```

`candidate_id` is the candidate-profile UUID. The database enforces one application per candidate and job.

### Recruiter review

```text
Recruiter -> GET /api/applications/job/{jobId}
  -> application-service asks job-service for job ownership
  -> only the job creator receives the application queue

Recruiter -> PATCH /api/applications/{id}/status
  -> application-service verifies job ownership
  -> allowed statuses: INTERVIEW, HOLD, REJECTED
  -> optional recruiter comment is saved with the application
```

### Offer lifecycle

```text
Recruiter -> POST /api/applications/{id}/offer
  -> verifies job ownership and no existing offer
  -> creates pending offer
  -> application status becomes OFFERED

Candidate -> PATCH /api/applications/{id}/offer/respond
  -> verifies candidate owns the application
  -> verifies pending, non-expired offer
  -> ACCEPTED => OFFER_ACCEPTED
  -> DECLINED => OFFER_DECLINED
```

`REJECTED`, `OFFERED`, `OFFER_ACCEPTED`, and `OFFER_DECLINED` are terminal application states. Admins can read every application but cannot alter recruiter decisions.

## Service-to-service calls

Application-service is the only retained service that calls another service directly:

```text
application-service -> job-service /job/v1/internal/jobs/{id}
application-service -> job-service /job/v1/internal/candidates/user/{userId}
```

Those calls stay on the private network and do not pass through the gateway. No service-to-service notifications, queues, SSE streams, or AI calls remain.

## Database migrations

All services use the same PostgreSQL database, but each maintains an independent Flyway history table to avoid migration-version collisions:

- `auth_flyway_schema_history`
- `job_flyway_schema_history`
- `application_flyway_schema_history`

Start services in this order: `auth-service`, `job-service`, `application-service`, then `api-gateway`.
