# Member Slice

## Scope

The first implemented slice establishes the member domain as the foundation for
authentication, character ownership, GM currency, and role-based workflows.

Implemented:

- Member persistence model.
- Member role and status.
- Default character slot limit.
- Member lookup API.
- Duplicate email handling.
- Flyway migration for `members`.
- PostgreSQL-backed integration tests through Testcontainers.

Deferred:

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

### Get Member

```http
GET /api/members/{memberId}
Authorization: Bearer ...
```

## Notes

Member creation now happens through the authentication slice:

```http
POST /api/auth/register
```

Member lookup is protected by JWT authentication.
