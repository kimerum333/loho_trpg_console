# Vertical Slice Plan

The project should grow by small, demonstrable vertical slices. Each slice
should include backend API, persistence, authorization, frontend screen, tests,
and basic deployment compatibility where practical.

## Slice 0: Project Foundation

Goal: Create a runnable full-stack application skeleton.

Scope:

- Spring Boot backend project.
- React TypeScript frontend project.
- Docker Compose with PostgreSQL.
- Basic health check endpoint.
- Basic CI-friendly test setup.
- Local development instructions.

Demo:

- Run backend and frontend locally.
- Frontend can call backend health endpoint.

## Slice 1: Identity And Login

Goal: Users can sign in and see role-aware navigation.

Scope:

- User entity.
- Member role and status.
- Default character slot policy.
- Role model.
- Login API.
- Spring Security configuration.
- JWT access token.
- Refresh token storage and rotation.
- Token revocation for logout and forced logout.
- React login page.
- Current user endpoint.
- Seed admin account for local development.

Demo:

- Admin logs in.
- Player logs in.
- UI changes according to role.
- Logout invalidates refresh token and prevents issuing new access tokens.

Current progress:

- Member entity, password credentials, JWT access token, refresh token rotation,
  logout, and current-user API are implemented.

## Slice 2: Character Registration And Approval

Goal: Players can register character drafts and staff can approve them.

Scope:

- Race master data.
- Character class master data and archetypes.
- Subclass master data.
- Creed tag and creed master data.
- Character basic profile.
- Character draft/submitted/approved/rejected states.
- Submit approval request.
- Admin/GM review screen.
- Audit log for approval decisions.

Demo:

- Player sees race and class options.
- Player submits character.
- GM approves.
- Approved character appears in player's character list.

Current progress:

- Race and character class master data are implemented.
- Subclass master data is implemented.
- Creed tag and creed master data are implemented.
- Character profile create/edit/submit/review/delete-request/restore and
  delayed archive lifecycle is implemented.
- Character sheet creation remains deferred.

## Slice 3: Talent Master

Goal: Staff can maintain reusable talent data before character sheets reference
it.

Scope:

- Talent master table.
- Talent timing, check, range, target, attack, and usage-limit metadata.
- Talent props such as terrain, space, scene effects, traps, and destructible
  installed objects.
- EX powers granted by talents, modeled as talent-shaped records with max SR 1.
- Talent tags and acquisition restrictions for source-table filtering.
- Raw/formula fields that preserve CSV source expressions that do not fit cleanly
  into normalized enums.
- Staff-only create/update API.
- Admin-only CSV dry-run and idempotent import API.
- Admin UI for uploading the source CSV, reviewing the dry-run report, and
  executing import only after the issue count reaches zero.
- Authenticated active talent list API.
- Validation for conditional fields such as contest stats, range number, target
  number, check modifiers, and usage-limit formula.

Demo:

- GM creates a talent master record.
- GM links installed props and granted EX powers to a talent.
- Admin uploads `talent_table.csv`, reviews the dry-run report, and imports the
  parsed master data.
- Players can read active talent master records.
- Invalid conditional combinations are rejected.

Current progress:

- Talent master persistence, create/update API, authenticated lookup API,
  admin CSV dry-run/import API, and admin import UI are implemented.
- Imported talent responses include props, granted EX powers, tags, acquisition
  restrictions, and preserved raw/formula text.

## Slice 3.5: Sheet, Item, And Talent Lookup UI

Goal: Players and staff can inspect sheet-adjacent master data before full sheet
editing, inventory, or item instance workflows exist.

Scope:

- Sidebar lookup section for sheet, talent, item, and prefix references.
- Authenticated talent browser backed by the existing active talent API.
- Client-side search and filters for imported talent metadata.
- Talent detail panel with props, granted EX powers, restrictions, and preserved
  raw/formula text.
- Sheet lookup shell showing characters that reached `SHEET_DRAFT`.
- Authenticated item browser backed by the active item API.
- Authenticated prefix effect browser backed by the active prefix API.
- Member-facing prefix effect submission screen.

Demo:

- Player opens the talent browser, filters imported talents, and reads details.
- Player opens sheet lookup and sees sheet-draft characters.
- Player opens item lookup and compares imported item master records.
- Player opens prefix lookup and reads imported or admin-approved prefix effects.
- Player submits a proposed prefix effect for admin review.

Current progress:

- The library sidebar, sheet lookup, talent lookup, item lookup, prefix lookup,
  and prefix submission screens are implemented.
- Lookup screens fetch their own read-only data and preserve loading, error,
  empty, and no-results states.

## Slice 4: Session Calendar And Applications

Goal: GMs can schedule sessions and players can apply.

Scope:

- Session create/edit.
- Calendar-style session list.
- Participant application workflow.
- Application approval/rejection.
- Basic schedule change notification event.

Demo:

- GM schedules a session.
- Player applies with approved character.
- GM accepts application.

## Slice 5: Session Result And Rewards

Goal: GMs can record what happened and assign rewards.

Scope:

- Session completion.
- Participants locked at completion time.
- Reward records.
- Character reward history.
- Audit log for reward changes.

Demo:

- GM completes session.
- Player sees reward history.

## Slice 6: Item Master

Goal: Admins can import and maintain reusable item data before character sheet
starting equipment references it.

Scope:

- Item master table.
- Item tags and selected normalized fields for equipment position, weapon type,
  weapon attack type, and key combat stats.
- Prefix effect master data with raw applicability text and conservative tag
  parsing.
- CSV dry-run and idempotent import for the current `item-csv` files.
- Authenticated item lookup API.
- Item lookup UI in the existing library workspace.
- Prefix effect lookup API and UI.
- Member prefix effect proposal workflow.
- Admin prefix effect review and direct creation workflow.

Demo:

- Admin dry-runs and imports item CSV files.
- Player searches item master records in the library.
- Player can compare item data before the character sheet loadout workflow
  exists.
- Player proposes a prefix effect and sees its review status.
- Admin approves a proposal with edits or creates a prefix effect directly.

Current progress:

- Item master, item tags, related EX powers, prefix effects, CSV dry-run/import,
  lookup APIs, lookup UI, prefix submission, and admin review are implemented.
- Character-owned inventory, starting loadout, prefix application validation, and
  named item instance workflows remain deferred.

## Slice 7: Named Item Auction

Goal: Named item drops can be auctioned and settled.

Scope:

- Auction listing.
- Bid workflow.
- Auction status transitions.
- Settlement result.
- Notification event hooks.

Demo:

- GM lists a named item.
- Players bid.
- Admin closes auction and settlement is recorded.

## Slice 8: Requests And Complaints

Goal: Players can submit administrative requests.

Scope:

- Request categories.
- Ticket creation.
- Staff comments.
- Status transitions.
- Decision records.

Demo:

- Player submits request.
- Admin resolves it.
- Player sees decision.

## Slice 9: Email Notification

Goal: Important workflow updates can notify users by email.

Scope:

- Notification event table.
- Email sender abstraction.
- SMTP configuration.
- Email templates.
- Retry/error handling baseline.

Demo:

- Character approval or session application update sends email in local/dev mode.

## Backlog: Inter-Session Activities

Goal: Characters can perform structured activities between sessions.

See:

- [Inter-Session Activity Slice](slices/inter-session-activity-slice.md)
