# secure-auth

A standalone authentication and authorization service built with Spring Boot and Spring Security. It issues JWT access tokens for **users** and **services**, supports refresh-token rotation and logout, and protects endpoints with role- and scope-based authorization.

> Learning project: built step by step to understand Spring Security internals (filter chain, `AuthenticationManager`, custom JWT filter, 401 vs 403 handling).

## Features

- User registration with BCrypt-hashed passwords
- Login returning a short-lived JWT access token and a long-lived refresh token
- Stateless JWT authentication via a custom `OncePerRequestFilter`
- Refresh-token rotation (single-use tokens, only SHA-256 hashes stored)
- Logout by revoking the refresh token
- Role-based authorization (`ROLE_USER`, `ROLE_ADMIN`)
- Service-to-service auth using the client-credentials style flow, with scopes
- Centralized error handling (`@RestControllerAdvice`) with clean JSON 401/403/409/400

## Tech stack

| Area | Choice |
|---|---|
| Language / build | Java 21+, Gradle |
| Framework | Spring Boot 4.x, Spring Security, Spring Data JPA |
| Database | PostgreSQL 17 (Docker via Colima) |
| Tokens | JJWT 0.12.x (HS256) |

## Architecture at a glance

```
Request
  -> SecurityFilterChain
       -> JwtAuthFilter       (verifies Bearer token, sets Authentication)
       -> AuthorizationFilter (checks role/scope rules)
       -> ExceptionTranslationFilter (401 via EntryPoint, 403 via AccessDeniedHandler)
  -> Controller -> Service -> Repository -> PostgreSQL
```

Key rule: an invalid or missing token leaves the request anonymous; the authorization stage then returns **401** (anonymous) or **403** (authenticated but not permitted).

## Getting started

### Prerequisites

- Java 17+
- Gradle 9+ (or the included `./gradlew`)
- Docker runtime (Colima or Docker Desktop)

### 1. Start PostgreSQL

```bash
colima start

docker run -d --name secure-auth-db \
  -e POSTGRES_USER=secure_user \
  -e POSTGRES_PASSWORD=<choose-a-password> \
  -e POSTGRES_DB=secure_auth \
  -p 5432:5432 \
  -v secure_auth_data:/var/lib/postgresql/data \
  postgres:17-alpine
```

### 2. Configure environment variables

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Password of the database user |
| `JWT_SECRET` | Base64 secret, at least 32 bytes. Generate with `openssl rand -base64 32` |

```bash
export DB_PASSWORD=<your-db-password>
export JWT_SECRET=$(openssl rand -base64 32)
```

Never commit real secrets. If you run from an IDE, set these in the run configuration instead.

### 3. Run

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`. Tables are created automatically on first run (`ddl-auto=update`, dev only).

## API

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/register` | Public | Create a user (gets `ROLE_USER`) |
| POST | `/auth/login` | Public | Returns access + refresh token |
| POST | `/auth/refresh` | Public (refresh token in body) | Rotates refresh token, returns a new pair |
| POST | `/auth/logout` | Public (refresh token in body) | Revokes the refresh token |
| POST | `/auth/token` | Public (client id + secret) | Service access token |
| GET | `/users/me` | Bearer token | Current user and roles |
| GET | `/admin/users` | `ROLE_ADMIN` | List usernames |
| POST | `/admin/clients` | `ROLE_ADMIN` | Register a service client (secret shown once) |
| GET | `/service/ping` | Scope `orders.read` | Sample service-protected endpoint |

### Quick try

```bash
# Register
curl -i -X POST localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"userName":"archana","email":"a@x.com","password":"secret123"}'

# Login
curl -s -X POST localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userName":"archana","password":"secret123"}'

# Call a protected endpoint
curl -i localhost:8080/users/me -H "Authorization: Bearer <accessToken>"
```

### Response codes

| Code | Meaning |
|---|---|
| 400 | Validation failed |
| 401 | Not authenticated (missing/invalid/expired token) |
| 403 | Authenticated but lacks the required role or scope |
| 409 | Username or email already exists |

## Design notes

- **Passwords** are hashed with BCrypt; **refresh tokens and client secrets** are never stored in plain text.
- **Access tokens** are stateless and cannot be revoked; role changes apply after the next login or refresh. Keep their lifetime short.
- **Roles are assigned by the server**, never accepted from request bodies (prevents mass assignment).
- **CSRF is disabled** because authentication uses a header token, not cookies.
- Roles are seeded at startup by `RoleSeeder`.

## Roadmap

- [ ] Reuse detection for refresh tokens (revoke the whole token family)
- [ ] Asymmetric signing (RS256) and a JWKS endpoint
- [ ] Flyway migrations instead of `ddl-auto=update`
- [ ] Rate limiting and account lockout
- [ ] Change password / reset password
- [ ] Integration tests with `@WithMockUser` and Testcontainers

## Project structure

```
com.portfolio.secureauth
├── config       SecurityConfig, PasswordConfig, RoleSeeder
├── controller   AuthController, AdminController, UserInfoController
├── dto          request/response records
├── entity       Users, Role, RefreshToken, ServiceClient
├── repository   Spring Data repositories
├── security     JwtAuthFilter
├── service      AuthService, JwtService, RefreshTokenService, ClientService
└── exception    GlobalExceptionHandler, custom exceptions
```

Adjust package names to match your actual layout.
