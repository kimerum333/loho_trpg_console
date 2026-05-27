# Character Profile Slice

## Scope

This slice implements the first playable character-making workflow. It stops at
profile approval; detailed character sheet data remains a later slice.

Implemented:

- Character profile entity.
- Base slot type.
- Profile lifecycle status.
- Global unique character nickname.
- Race, class, subclass, and creed selection by stable master `code`.
- Free-form custom creed fields when the selected creed is `CUSTOM`.
- Player custom tags as child rows with orphan removal.
- Base slot limit check using `members.character_slot_limit`.
- Profile submit, approve, reject, delete-request, restore, and delayed archive
  workflow.
- GM/admin review queue.
- PostgreSQL-backed integration tests.

Deferred:

- Temporary slot purchase through GM currency.
- Hall of Fame retirement workflow.
- Detailed character sheet creation and approval.
- Audit log table for review decisions.
- Notification dispatch.
- Frontend character maker screen.

## Lifecycle

Current statuses:

- `PROFILE_DRAFT`: profile is saved but not submitted.
- `PROFILE_SUBMITTED`: profile is waiting for GM/admin review.
- `PROFILE_REJECTED`: profile was rejected and can be edited.
- `SHEET_DRAFT`: profile was approved; sheet creation can start later.
- `DELETE_PENDING`: deletion was requested and can still be restored.
- `ARCHIVED`: deletion pending period expired and the character no longer
  consumes a base slot.

Allowed transitions in this slice:

- Create -> `PROFILE_DRAFT`
- `PROFILE_DRAFT` -> submit -> `PROFILE_SUBMITTED`
- `PROFILE_REJECTED` -> edit -> `PROFILE_REJECTED`
- `PROFILE_REJECTED` -> submit -> `PROFILE_SUBMITTED`
- `PROFILE_SUBMITTED` -> approve -> `SHEET_DRAFT`
- `PROFILE_SUBMITTED` -> reject -> `PROFILE_REJECTED`
- Any non-archived visible character -> request deletion -> `DELETE_PENDING`
- `DELETE_PENDING` -> restore -> previous visible status
- `DELETE_PENDING` older than 24 hours -> scheduler archive -> `ARCHIVED`

## Slot Policy

Only `BASE` slots are created in this slice.

The service checks active base slot usage with:

- `slot_type = BASE`
- `status <> ARCHIVED`

This means archived base characters free a base slot. `TEMPORARY` and
`HALL_OF_FAME` are reserved enum values for later rules and are excluded by
the slot type check.

## Authorization

All endpoints require authentication.

Player-owned operations:

- Create own profile.
- List own profiles.
- Read own profile.
- Edit own draft or rejected profile.
- Submit own draft or rejected profile.
- Request deletion for own visible profile.
- Restore own deletion-pending profile.

Staff operations:

- GM/admin can list pending profiles.
- GM/admin can approve submitted profiles.
- GM/admin can reject submitted profiles.
- GM/admin can read visible profiles.
- GM/admin can request or restore deletion for visible profiles.

The service checks the current member role from the database. This avoids
trusting only a possibly stale role claim inside an already issued JWT.

## API

```http
POST /api/characters
```

Create a base-slot character profile as `PROFILE_DRAFT`.

```http
GET /api/characters/mine
```

List the current member's character profiles.

```http
GET /api/characters/{characterId}
```

Read a character profile. The requester must be the owner or staff.

```http
PUT /api/characters/{characterId}
```

Edit a profile in `PROFILE_DRAFT` or `PROFILE_REJECTED`.

```http
POST /api/characters/{characterId}/submit
```

Submit a draft or rejected profile for review.

```http
GET /api/characters/pending-review
```

List submitted profiles waiting for review. GM/admin only.

```http
POST /api/characters/{characterId}/approve
```

Approve a submitted profile and move it to `SHEET_DRAFT`. GM/admin only.

```http
POST /api/characters/{characterId}/reject
```

Reject a submitted profile with a reason. GM/admin only.

```http
POST /api/characters/{characterId}/delete-request
```

Mark a profile as `DELETE_PENDING`. Owner or staff.

```http
POST /api/characters/{characterId}/restore-deletion
```

Restore a deletion-pending profile to its previous visible status. Owner or
staff.

## Notes

The entity is named `PlayerCharacter` instead of `Character` to avoid confusion
with Java's `java.lang.Character`. The table name is still `characters`.
