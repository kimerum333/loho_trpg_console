# Loho CMS

Loho CMS is a full-stack operations CMS for a persistent Log Horizon TRPG play
group.

The project is being built as a Java developer portfolio and a real deployable
tool for team administration.

## Current Status

Project skeleton and design phase.

See:

- [Product Vision](docs/product-vision.md)
- [Domain Map](docs/domain-map.md)
- [Vertical Slice Plan](docs/vertical-slices.md)
- [Member Slice](docs/slices/member-slice.md)
- [Auth Slice](docs/slices/auth-slice.md)
- [Character Master Slice](docs/slices/character-master-slice.md)
- [Architecture Decisions](docs/architecture-decisions.md)
- [Project Structure](docs/project-structure.md)
- [Environment Strategy](docs/environment-strategy.md)

## Local Development

Copy `.env.example` to `.env`, then run:

```bash
docker compose up --build
```

Local entry points:

- Web app through Nginx: `http://localhost:8088`
- Backend direct access: `http://localhost:8080`
- Frontend direct access: `http://localhost:5173`
- Mailpit: `http://localhost:8025`

## Database Strategy

Loho CMS uses PostgreSQL across local development, integration tests, and
production. Tests that need a database should use Testcontainers PostgreSQL;
plain unit tests should avoid database access.

## Implemented API

Current public auth endpoints:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

Current authenticated endpoints:

- `GET /api/auth/me`
- `GET /api/members/{memberId}`
- `GET /api/character-masters/races`
- `GET /api/character-masters/classes`
- `GET /api/character-masters/class-groups`
- `GET /api/character-masters/subclasses`
- `GET /api/character-masters/creed-tags`
- `GET /api/character-masters/creeds`
