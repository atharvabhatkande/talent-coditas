# JWT Gateway Filter Guide

This document explains how `JwtGatewayFilter` authenticates requests before the API gateway forwards them to auth-service, job-service, or application-service.

## Responsibility split

The gateway performs **authentication**:

1. Decide whether the endpoint is public.
2. Read the bearer token.
3. Verify the JWT signature and standard validity checks.
4. Extract the user ID and role claims.
5. Replace client identity headers with trusted headers.

The downstream services perform **authorization**. Their controllers read `X-User-Id` and `X-Role` and decide whether the role may execute that operation.

The gateway does not query the database or load `UserDetails`.

## Token creation and validation

Auth-service creates the JWT after admin password login or OTP verification. The token contains:

```json
{
  "sub": "account-uuid",
  "role": "ADMIN",
  "email": "admin@example.com",
  "iss": "TalentaApp",
  "exp": 1730000000
}
```

The gateway uses the same `JWT_SECRET` as auth-service. The signature proves that the token was created by a trusted service and has not been modified. The parser also rejects expired, malformed, incorrectly signed, or otherwise invalid tokens.

If `JWT_SECRET` differs between services, every protected request fails with `401 Unauthorized` and a signature-mismatch message in the gateway log.

## Filter execution, line by line

### 1. Filter registration and dependencies

```java
@Component
public class JwtGatewayFilter extends OncePerRequestFilter
```

`@Component` registers the filter in Spring. `OncePerRequestFilter` ensures the authentication logic runs once per request.

```java
private final SecretKey key;
private final ObjectMapper objectMapper;
```

`key` is derived from `jwt.secret` and verifies HS256 signatures. `objectMapper` creates the standard JSON error response.

```java
public JwtGatewayFilter(@Value("${jwt.secret}") String secret,
                        ObjectMapper objectMapper) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.objectMapper = objectMapper;
}
```

Spring injects the configured secret. Both auth-service and api-gateway must receive the same secret.

### 2. Read the request path and method

```java
String path = request.getRequestURI();
String method = request.getMethod();
```

These values are used only to determine whether authentication is required.

### 3. Allow public requests

```java
if (isPublicEndpoint(method, path)
        || HttpMethod.OPTIONS.name().equals(method)) {
    filterChain.doFilter(request, response);
    return;
}
```

Public requests bypass JWT validation. `OPTIONS` is allowed for browser CORS preflight requests.

The current public endpoints are:

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/jobs` | Browse open jobs |
| `GET` | `/api/jobs/{uuid}` | View one open job |
| `POST` | `/api/auth/bootstrap-admin` | Create the first admin |
| `POST` | `/api/auth/admin/login` | Admin password login |
| `POST` | `/api/auth/request-code` | Request OTP |
| `POST` | `/api/auth/verify-code` | Verify OTP and receive tokens |
| `POST` | `/api/auth/refresh` | Rotate refresh token |
| `POST` | `/api/auth/logout` | Revoke refresh token |

Every other route requires a valid access token.

### 4. Extract the bearer token

```java
String token = extractToken(request);
if (token == null) {
    writeUnauthorized(response);
    return;
}
```

`extractToken` requires this header format:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Missing headers, headers without `Bearer `, and empty tokens immediately receive `401`.

### 5. Parse and verify the JWT

```java
Claims claims = parseClaims(token);
```

`parseClaims` uses the shared signing key:

```java
return Jwts.parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();
```

This is both parsing and verification. It checks the signature and rejects expired or malformed tokens. Any `JwtException` is caught by the filter.

### 6. Read identity claims

```java
String userId = claims.getSubject();
String role = claims.get("role", String.class);
```

`sub` becomes the authenticated account ID. The `role` claim becomes the authenticated role.

```java
if (isBlank(userId) || isBlank(role)) {
    writeUnauthorized(response);
    return;
}
```

A correctly signed token without these claims is still rejected because downstream services cannot safely identify or authorize the caller.

### 7. Replace identity headers

```java
MutableHttpServletRequest mutableRequest =
        new MutableHttpServletRequest(request);

mutableRequest.removeHeader("X-User-Id");
mutableRequest.removeHeader("X-Role");
mutableRequest.putHeader("X-User-Id", userId);
mutableRequest.putHeader("X-Role", role);
```

The client is not trusted to send identity headers. A caller could otherwise send `X-Role: ADMIN` manually. The filter removes those values and adds values derived only from the verified JWT.

### 8. Forward the request

```java
filterChain.doFilter(mutableRequest, response);
```

The gateway forwards the wrapped request. Downstream controllers see the trusted identity headers as if they were normal request headers.

### 9. Handle invalid tokens

```java
catch (JwtException | IllegalArgumentException e) {
    log.warn("JWT validation failed: {}", e.getMessage());
    writeUnauthorized(response);
}
```

No downstream service is called when validation fails. The client receives:

```json
{
  "data": null,
  "errors": [
    {
      "message": "Unauthorized",
      "statusCode": 401
    }
  ]
}
```

## Request flows

### Public admin login

```text
Client
  -> POST /api/auth/admin/login
  -> gateway recognizes public endpoint
  -> auth-service validates email/password
  -> auth-service signs access JWT and creates refresh token
  -> client receives accessToken and refreshToken
```

No access token is required for this request.

### Protected admin operation

```text
Client
  -> POST /api/auth/admin/users
     Authorization: Bearer <admin-access-token>
  -> gateway verifies signature and extracts ADMIN
  -> gateway forwards X-User-Id and X-Role: ADMIN
  -> auth-service checks role == ADMIN
  -> candidate/recruiter account is created
```

### Protected candidate operation

```text
Client
  -> PUT /api/jobs/candidates/me
     Authorization: Bearer <candidate-access-token>
  -> gateway verifies token and forwards role CANDIDATE
  -> job-service checks role == CANDIDATE
  -> candidate profile is updated
```

### Public job browsing

```text
Client
  -> GET /api/jobs
  -> gateway bypasses JWT validation
  -> job-service returns open jobs
```

### Invalid or missing token

```text
Client
  -> protected endpoint without a valid Bearer token
  -> gateway returns 401
  -> downstream service is never called
```

## Role-based authorization

The gateway validates that the role claim exists, but it does not decide whether `ADMIN`, `RECRUITER`, or `CANDIDATE` may call a particular endpoint. That decision belongs to the downstream controller.

Examples:

| Service operation | Required role | Header used |
|---|---|---|
| Create candidate account through auth admin API | `ADMIN` | `X-Role` |
| Create candidate profile | `CANDIDATE` | `X-Role`, `X-User-Id` |
| Create recruiter profile | `RECRUITER` | `X-Role`, `X-User-Id` |
| Create job | `RECRUITER` | `X-Role`, `X-User-Id` |
| View all applications | `ADMIN` | `X-Role` |
| Submit application | `CANDIDATE` | `X-Role`, `X-User-Id` |

For resource ownership, the downstream service also compares `X-User-Id` with the resource owner. Possessing a valid recruiter token does not allow access to another recruiter’s job.

## HTTP status meanings

| Status | Meaning in this flow |
|---|---|
| `401 Unauthorized` | Missing, malformed, expired, or incorrectly signed token; missing claims |
| `403 Forbidden` | Token is valid, but its role is not allowed for the operation |
| `404 Not Found` | Route or requested resource does not exist |
| `2xx` | Authentication and downstream authorization succeeded |

## Debugging checklist

1. Confirm auth-service and api-gateway use the exact same `JWT_SECRET`.
2. Restart both services after changing the secret.
3. Run admin login or OTP verification again; old tokens cannot be reused after a secret change.
4. Confirm the request has `Authorization: Bearer <token>`.
5. Check the gateway log for `JWT validation failed`.
6. If the gateway returns `401`, the request did not reach the downstream service.
7. If the gateway passes the request but returns `403`, inspect the role required by the downstream controller.
8. Never trust client-supplied `X-Role` or `X-User-Id`; the gateway overwrites them.

