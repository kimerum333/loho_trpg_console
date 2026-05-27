# Loho TRPG Console

Loho TRPG Console is a full-stack back-office and play-group management tool
for a persistent Log Horizon TRPG play group.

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
- [Character Profile Slice](docs/slices/character-profile-slice.md)
- [Sheet, Item, And Talent Lookup Slice](docs/slices/sheet-item-talent-lookup-slice.md)
- [Item Master Slice](docs/slices/item-master-slice.md)
- [Architecture Decisions](docs/architecture-decisions.md)
- [Project Structure](docs/project-structure.md)
- [Environment Strategy](docs/environment-strategy.md)
- [Notification Event Backlog](docs/notification-events.md)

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

## Test Stack

Run a disposable full-stack test environment:

```bash
make test-up
```

On Windows without `make`:

```powershell
.\test-up.cmd
```

Test stack entry points:

- Web app through test Nginx: `http://localhost:18088`
- Backend direct access: `http://localhost:18080`
- Frontend direct access: `http://localhost:15173`
- PostgreSQL test port: `localhost:15432`

Seeded test accounts:

- `admin@example.com` / `password123`
- `gm@example.com` / `password123`
- `player@example.com` / `password123`

Stop it with:

```bash
make test-down
```

On Windows without `make`:

```powershell
.\test-down.cmd
```

Reset the test database only when you intentionally want a clean test stack:

```bash
make test-reset
```

On Windows without `make`:

```powershell
.\test-reset.cmd
```

## Talent CSV Dry Run

Analyze `talent_table.csv` without writing to the database:

```bash
make talent-dry-run
```

Equivalent direct Gradle command:

```bash
gradle -p backend talentCsvDryRun
```

The report is written to:

- `backend/build/reports/talent-csv-dry-run.md`

Admins can also run the same flow through the web app:

1. Sign in with an `ADMIN` account.
2. Open `관리자 > 특기 임포트`.
3. Upload a CSV file and run `드라이런`.
4. Run `임포트` only when the issue count is `0`.

The backing API is:

- `POST /api/admin/talent-imports/dry-run`
- `POST /api/admin/talent-imports`

Both endpoints accept `multipart/form-data` with a `file` part. Import is
idempotent: the same CSV should create rows on the first run and update the
same rows on later runs.

## Database Strategy

Loho TRPG Console uses PostgreSQL across local development, integration tests, and
production. Tests that need a database should use Testcontainers PostgreSQL;
plain unit tests should avoid database access.

The project keeps runtime profiles intentionally simple:

- `local`: non-production use, including local development and the Docker test
  stack.
- `prod`: production use, with database settings supplied through environment
  variables.

Database separation is handled by the actual datasource URL, not by inventing a
profile for every database. The test stack uses the `local` profile but points
at an isolated PostgreSQL database named `loho_trpg_console_test`.

Switching a profile does not remove rows that were already inserted into a
database. Local/test/prod data must be separated by connecting to different
physical databases.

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
- `POST /api/characters`
- `GET /api/characters/mine`
- `GET /api/characters/pending-review`
- `GET /api/characters/{characterId}`
- `PUT /api/characters/{characterId}`
- `POST /api/characters/{characterId}/submit`
- `POST /api/characters/{characterId}/approve`
- `POST /api/characters/{characterId}/reject`
- `POST /api/characters/{characterId}/archive`
- `GET /api/talents`
- `GET /api/talents/{talentId}`
- `POST /api/talents`
- `PUT /api/talents/{talentId}`
- `POST /api/admin/talent-imports/dry-run`
- `POST /api/admin/talent-imports`
