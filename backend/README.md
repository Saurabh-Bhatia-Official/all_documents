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

## Pending setup

This is a directory scaffold only. Java/Spring versions, dependencies, database configuration, migrations, and build files remain to be selected against the existing project and stakeholder decisions in Section 44. The documentation proposes Java 21 and PostgreSQL, pending confirmation.
