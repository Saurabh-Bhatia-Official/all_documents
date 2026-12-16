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

Workspace members with `user:invite` can invite an existing account using `POST /v1/workspaces/{workspaceId}/invitations` with `{ "email": "person@example.com", "role": "MEMBER" }`. The response includes a one-time invitation token, valid for seven days; send it to the invitee through the product's trusted email or notification channel. The server stores only its SHA-256 hash. The signed-in invitee accepts with `POST /v1/users/invitations/accept` and `{ "invitationToken": "..." }`; the account email must match the invitation. The last admin cannot be displaced by assigning an invite role, and inviters cannot grant permissions they do not hold. Email delivery and inviting unregistered addresses are not configured yet.

Migration V008 adds user-management permissions. Members with `user:read` can list workspace members with `GET /v1/workspaces/{workspaceId}/members?query=...` (search matches email or name). A user can update their own name with `PATCH /v1/workspaces/{workspaceId}/members/{userId}/profile`; changing another member's name requires `user:update` in every workspace that member belongs to. Account admins can deactivate/reactivate with `POST /v1/workspaces/{workspaceId}/members/{userId}/deactivate` or `/activate`; this changes the account globally, revokes its refresh sessions on deactivation, and requires `user:deactivate` across all of the target's workspaces. A last workspace admin cannot be deactivated. Access JWTs expire on their configured short lifetime; refresh sessions are revoked immediately.

`GET /v1/users/me/permissions` returns each of the signed-in user's workspaces, assigned role, and effective permission codes. `ADMIN` receives the full permission catalog; custom roles return their configured permission set.

### Dynamic categories

Each new organization is seeded with the ten system categories from the master catalog (`HR`, `BUS`, `FIN`, `LEG`, `EDU`, `ITS`, `PER`, `COR`, `GOV`, `CUS`). Migration V009 creates the category schema and `category:*` permissions. Category APIs are scoped by workspace, while category records are shared by that workspace's organization: `GET/POST /v1/workspaces/{workspaceId}/categories`, `GET/PATCH /.../categories/{categoryId}`, `PUT /.../categories/order`, and `POST /.../categories/{categoryId}/archive|restore`. Create requests include `code`, `name`, and optional `icon`, `parentId`, `sortOrder`, and `visibleToRoles` (role names or `ALL`). Listing filters by role visibility. System categories cannot be archived; active subcategories must be archived or moved first. A category with active document types cannot be archived.

### Document types

Migration V010 creates organization-scoped document types and `doctype:*` permissions. Workspace-scoped routes are `GET/POST /v1/workspaces/{workspaceId}/document-types`, `GET/PATCH /.../document-types/{typeId}`, and `POST /.../{typeId}/clone|activate|archive`. Creating a type requires a visible active category and `fieldSchema` shaped as `{ "fields": [{ "key": "employeeName", "type": "text" }] }`; keys must be unique and field types must be supported. Optional policy settings are stored in `config` JSONB. Draft edits increment `configVersion`; only drafts can be edited. Category archive is blocked when it has active document types. Activation validates the schema and requires a published template.

Migration V011 adds templates and immutable template versions with `template:*` permissions. Workspace routes are `GET/POST /v1/workspaces/{workspaceId}/templates`, `GET /.../templates/{id}`, `GET /.../{id}/versions`, `POST /.../{id}/versions`, `PUT /.../{id}/versions/{version}/layout`, `POST /.../{id}/versions/{version}/publish`, `POST /.../{id}/duplicate`, `POST /.../{id}/archive`, `POST /.../{id}/preview`, and `POST /.../templates/import`. Create/import requests provide `documentTypeId`, name, optional description and scope (`ORG`, `WORKSPACE`, or `PERSONAL`), and a JSON layout. Layout publication validates its variables against the document type's `fieldSchema`. Draft versions can be edited; published versions cannot. Preview substitutes values in `{{variable}}` placeholders from `sampleData`; it returns JSON and does not generate a PDF. An active document type requires at least one published template.

The M07 builder API uses `PUT /v1/workspaces/{workspaceId}/templates/{id}/versions/{version}/layout` for draft autosave, with `POST .../validate` returning validation errors and `POST .../preview` rendering a sample layout. The layout validator enforces supported components and variables from the bound document type schema. Undo/redo history is client-side; PDF rendering and visual drag-and-drop are not part of these backend endpoints.

Migration V012 adds schema version snapshots and the `form:manage` permission for document type schemas. M08 routes are `GET/PUT /v1/workspaces/{workspaceId}/document-types/{typeId}/schema`, `POST .../schema/validate`, and `GET .../schema/preview`. Read routes require `doctype:read`; updates and candidate validation require `form:manage`. Schema updates replace the full JSON definition and are allowed while the type is a draft; active types must be cloned first. Every successful schema change increments `schemaVersion` and stores an immutable snapshot. The validator checks unique field keys, supported types and rules, group/conditional references, repeating columns, restricted calculation syntax, and calculation dependency cycles. Preview returns fields in display order with each default value as its initial value. The schema contract is in [openapi-m08.yaml](docs/openapi-m08.yaml).

Migration V013 adds document snapshots, generation jobs, numbering sequences, and scoped idempotency keys. M09 routes are `POST /v1/workspaces/{workspaceId}/documents/validate`, `POST .../documents/generate`, `GET .../jobs/{jobId}`, and `POST .../jobs/{jobId}/retry`; all require `generate:run`. Generation pins an active document type to a published template version, validates values/defaults, applies restricted arithmetic calculations, substitutes placeholders and evaluates simple numeric section conditions, then persists a JSON render model and content hash. `Idempotency-Key` is required and cached for 24 hours; same-key/same-payload replays the prior result, while a payload mismatch returns 422. Number sequences are allocated under a database row lock when the type config requests generation-stage numbering. Retries are limited to failed transient render jobs, up to three attempts; value and calculation errors are permanent. Actual PDF/DOCX/HTML files are not rendered yet; successful responses have an empty `files` list for the later M17 renderer. Generation currently runs synchronously; stuck-job recovery and audit-log persistence are not implemented. The API contract is in [openapi-m09.yaml](docs/openapi-m09.yaml).

## Next Phase 1 work

Continue with email verification, account lockout/rate limiting, session listing/revocation, and permission checks as the remaining feature endpoints are added. Workspace role listing and membership add/remove now enforce their corresponding permission codes. The master document is a draft: detailed DDL, endpoint examples, and some implementation decisions remain incomplete (Sections 30, 32, and 44).

## Pending decisions

- Confirm Java and Spring Boot versions and PostgreSQL hosting/provider (Section 44).
- Select the UUID generation strategy, secrets handling, CI provider, and hosting model.
- Confirm whether email verification is required before granting access; lockout and MFA are not implemented yet.
