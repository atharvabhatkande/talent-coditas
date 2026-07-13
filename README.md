# Talenta

Talenta is a Spring Boot hiring platform with OTP login, role-based access, candidate and recruiter profiles, job postings, applications, recruiter decisions, and offers.

The active services are:

| Service | Port | Responsibility |
|---|---:|---|
| `api-gateway` | 8080 | Single public entry point, routing, and JWT validation. |
| `auth-service` | 8081 | OTP login, tokens, admin accounts, and OTP/welcome email. |
| `job-service` | 8082 | Profiles, skills, experience, and job postings. |
| `application-service` | 8083 | Applications, status decisions, and offers. |

AI screening and the notification service have been removed. A submitted application is immediately available in the owning recruiter's review queue.

## Run locally

1. Create a PostgreSQL database named `talenta` and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for each service.
2. Set the same `JWT_SECRET` for auth-service and api-gateway. It must be at least 32 bytes long.
3. For email delivery, set `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and optionally `MAIL_FROM`. Without a mail sender, auth-service logs OTP email content locally.
4. Start `auth-service`, `job-service`, `application-service`, then `api-gateway`, each with `mvn spring-boot:run`.
5. Import [Talenta.postman_collection.json](Talenta.postman_collection.json) into Postman and set its `baseUrl` collection variable if needed.

See [API.md](docs/API.md) for endpoints and [REQUEST_FLOW.md](docs/REQUEST_FLOW.md) for the detailed architecture, authentication, and application workflow.
