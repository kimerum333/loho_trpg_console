# Member Slice

## Scope

The first implemented slice establishes the member domain as the foundation for
authentication, character ownership, GM currency, and role-based workflows.

Implemented:

- Member persistence model.
- Member role and status.
- Default character slot limit.
- Player registration API.
- Member lookup API.
- Duplicate email handling.
- Flyway migration for `members`.
- PostgreSQL-backed integration tests through Testcontainers.

Deferred:

- Password credentials.
- JWT login and refresh token rotation.
- Admin-only member search and status management.
- Character slot expansion workflow.
- Audit logging for administrative changes.

## Member Model

Fields:

- `id`
- `email`
- `displayName`
- `role`
- `status`
- `characterSlotLimit`
- `createdAt`
- `updatedAt`

Initial defaults:

- New registered members are `PLAYER`.
- New registered members are `ACTIVE`.
- New registered members receive 4 character slots.

## API

### Register Player

```http
POST /api/members
Content-Type: application/json

{
  "email": "player@example.com",
  "displayName": "Player One"
}
```

### Get Member

```http
GET /api/members/{memberId}
```

## Notes

These endpoints are temporarily public because the authentication slice has not
been implemented yet. The next auth slice should keep registration public while
protecting member lookup and administrative operations.

