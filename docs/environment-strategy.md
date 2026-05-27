# Environment Strategy

## Local Development

Local development uses Docker Compose.

Services:

- React frontend
- Spring Boot backend
- PostgreSQL
- Nginx reverse proxy
- Mailpit for local email testing

Default local URL:

- Web app through Nginx: `http://localhost:8088`
- Backend direct access: `http://localhost:8080`
- Frontend direct access: `http://localhost:5173`
- Mailpit: `http://localhost:8025`

## Test

Tests that require a database should use PostgreSQL through Testcontainers.

Rationale:

- The production database is PostgreSQL.
- In-memory compatibility databases can hide SQL, migration, locking, and type
  issues.
- A portfolio project is stronger when persistence behavior is tested against
  the same database family used in production.
- Lightweight unit tests should avoid the database entirely.

## Production

The production target is AWS Lightsail.

The server already has Nginx and PostgreSQL containers. Production deployment
should not create another PostgreSQL container by default.

Production backend configuration should be injected with environment variables:

```text
SPRING_PROFILES_ACTIVE=prod
SPRING_DATASOURCE_URL=jdbc:postgresql://existing-postgres-host:5432/loho_trpg_console
SPRING_DATASOURCE_USERNAME=...
SPRING_DATASOURCE_PASSWORD=...
JWT_ACCESS_TOKEN_PRIVATE_KEY=...
JWT_ACCESS_TOKEN_PUBLIC_KEY=...
```

Production Nginx can route:

- `/api/` to the backend container.
- `/` to the frontend container or static frontend build.

## Recommendation

Use PostgreSQL for local development, integration tests, and production.
Use database-free unit tests for fast domain logic checks.
