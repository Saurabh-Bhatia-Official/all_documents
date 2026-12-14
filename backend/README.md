# UDGMS Backend

Spring Boot modular monolith scaffold following Section 19 of the Master Project Documentation.

## Package root

`com.complexinnovators.udgms`

## Feature packages

`auth`, `organization`, `workspace`, `department`, `user`, `role`, `permission`, `category`, `documenttype`, `template`, `templatebuilder`, `formbuilder`, `document`, `generator`, `renderer`, `editor`, `ai`, `bulkgeneration`, `branding`, `localization`, `approval`, `signature`, `export`, `versioning`, `storage`, `sharing`, `notification`, `dashboard`, `analytics`, `subscription`, `billing`, and `settings`.

Shared infrastructure belongs in `common`, `config`, and `security`.

## Architecture rules

- Controllers handle HTTP; services own business logic and transactions; repositories own persistence.
- Entities never cross API boundaries; use DTOs.
- A feature must not access another feature's repositories. Use service APIs or events.
- Keep the module dependency graph acyclic. This is a modular monolith, not microservices.

## Foundation setup

The initial Maven/Spring Boot project, PostgreSQL connection, and Flyway migration baseline are in place. Java 21 and PostgreSQL follow the documentation's proposals. Spring Boot 3.5.16 is pinned provisionally; confirm the exact Java/Spring versions and database provider with the project stakeholders before production.

### Prerequisites

- JDK 21
- Docker Desktop with Docker Compose, or a local PostgreSQL server
- PowerShell 5.1+ (the Maven wrapper downloads and verifies its pinned Maven distribution on first run)

### Run locally with Docker Compose

From the `backend` directory:

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

The API base path is `/v1` (for example, `http://localhost:8080/v1/auth/register`). Flyway creates the initial `organizations` and `users` tables on startup. Spring Boot imports `backend/.env` when present. `.env` is ignored by Git; keep real credentials there and never commit them. Without `.env`, the application uses the local Compose database defaults.

### Manual authentication (JWT)

Manual registration is available at `POST /v1/auth/register`:

```json
{
  "email": "person@example.com",
  "password": "StrongPass123!",
  "fullName": "Example Person"
}
```

The backend validates the fields, hashes the password with BCrypt, and stores only the hash in PostgreSQL. Login is `POST /v1/auth/login`:

```json
{
  "email": "person@example.com",
  "password": "StrongPass123!"
}
```

Successful login returns a signed JWT access token, an opaque refresh token, and `expiresIn` in seconds. Send the access token as `Authorization: Bearer <accessToken>` to protected routes such as `GET /v1/auth/me`. Rotate refresh tokens with `POST /v1/auth/refresh` and revoke a session with authenticated `POST /v1/auth/logout`; refresh token values are stored as SHA-256 hashes. `JWT_SECRET` must be Base64 for at least 32 random bytes; `JWT_EXPIRATION_MS` defaults to 900000 (15 minutes), and `JWT_REFRESH_TTL_MS` defaults to 2592000000 (30 days). Keep these values in ignored `backend/.env`, never in Git. The example file uses a placeholder; replace it with a locally generated secret before starting the backend.

Firebase remains optional. To enable Firebase Admin, put a service-account JSON outside the repository, set `FIREBASE_CREDENTIALS_FILE` to its path and `FIREBASE_ENABLED=true` in `backend/.env`, then restart. Firebase signup remains at `POST /v1/auth/firebase/register`; Firebase ID tokens are accepted on protected routes, including `/v1/auth/me`. On supported Google Cloud runtimes, Application Default Credentials can be used by leaving the file path empty. Never commit a service-account JSON file. Use HTTPS outside local development.

`POST /v1/auth/register` and `POST /v1/auth/login` are public. Validation errors return HTTP 422 with field-level details. Duplicate registration returns 409; invalid credentials return 401.

Invalid registration fields return HTTP 422 with field-level details, for example:

```json
{
  "error": {
    "code": "VALIDATION_FAILED",
    "message": "One or more fields are invalid",
    "status": 422,
    "details": [
      { "field": "email", "message": "must be a well-formed email address" }
    ],
    "requestId": ""
  }
}
```

Validation error handling lives in `com.complexinnovators.udgms.validation`; add future request-validation handlers there.

## Organization and workspace onboarding

Create an organization with `POST /v1/organizations` using a bearer access token and body `{ "name": "Acme Corporation" }`. The operation creates the organization, its default `General` workspace, and an `ADMIN` membership for the authenticated user in one transaction. List that user's active workspaces with authenticated `GET /v1/workspaces`. Migration V005 creates workspace and membership tables.

Workspace admins can add a registered user with `POST /v1/workspaces/{workspaceId}/members` and body `{ "userId": "<user UUID>" }`; new members receive the `MEMBER` role. Remove a member with `DELETE /v1/workspaces/{workspaceId}/members/{userId}`. Both operations are scoped to the caller's workspace membership, and the last admin cannot be removed. See `docs/openapi-m02.yaml` for the M02 API contract.

### Workspace roles and permissions

Migration V006 adds a seeded permission catalog and workspace-scoped roles. New workspaces receive protected `ADMIN` and `MEMBER` roles. Workspace members with `workspace:read` can list roles with `GET /v1/workspaces/{workspaceId}/roles`; `GET /v1/permissions` lists the catalog. Workspace admins can create a custom role with `POST /v1/workspaces/{workspaceId}/roles` and `{ "name": "EDITOR", "description": "Can edit workspace documents" }`, then set its permission codes with `PUT /v1/workspaces/{workspaceId}/roles/{roleId}/permissions` and `{ "permissionCodes": ["workspace:read", "document:read", "document:update"] }`. Assign it to an existing member with `PUT /v1/workspaces/{workspaceId}/members/{userId}/role` and `{ "role": "EDITOR" }`. Only admins can manage roles or assignments; built-in role permissions cannot be edited, and the last admin cannot be demoted. `user:invite` and `user:remove` are enforced for membership changes. Other feature endpoints still need permission checks before the full catalog controls access. Existing workspace roles are migrated to the new role catalog.

## Next Phase 1 work

Continue with email verification, account lockout/rate limiting, session listing/revocation, and permission checks as the remaining feature endpoints are added. Workspace role listing and membership add/remove now enforce their corresponding permission codes. The master document is a draft: detailed DDL, endpoint examples, and some implementation decisions remain incomplete (Sections 30, 32, and 44).

## Pending decisions

- Confirm Java and Spring Boot versions and PostgreSQL hosting/provider (Section 44).
- Select the UUID generation strategy, secrets handling, CI provider, and hosting model.
- Confirm whether email verification is required before granting access; lockout and MFA are not implemented yet.
