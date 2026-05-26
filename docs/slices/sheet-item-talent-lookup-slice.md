# Sheet, Item, And Talent Lookup Slice

## Goal

Give authenticated users a read-only workspace for building and checking
character sheets with master data close at hand.

This slice starts from lookup, not editing. The first useful demo should let a
player open a sheet workspace, browse active talents, inspect talent details,
and understand where item lookup will attach once item master data exists.

## Current Context

Available now:

- Authenticated workspace shell with role-aware sidebar navigation.
- Character profile lifecycle through `SHEET_DRAFT`.
- Character master APIs for race, class, subclass, and creed data.
- Talent master persistence, CSV import, and authenticated active talent lookup.
- Admin-only talent CSV import UI.

Not implemented yet:

- Character sheet entity and sheet revision model.
- Character-selected talents.
- Item master persistence and item lookup API.
- Character inventory.

## UI Entry Point

Add a new sidebar section:

- `자료실`
  - `시트`
  - `특기`
  - `아이템`

The initial implementation can use a single view with tabs if that keeps the
current `App.tsx` view model simple:

- `sheet-lookup`
- `talent-lookup`
- `item-lookup`

Recommended first screen: `talent-lookup`, displayed to users as `특기`. It is
backed by an existing API and can become the reusable browser pattern for item
lookup later.

## Talent Lookup

### User Value

- Players can browse imported active talents while creating sheet drafts.
- GMs can quickly inspect timing, check, range, target, cost, limit, tags,
  acquisition restrictions, props, and granted EX powers.
- Admins can verify imported data without returning to the CSV report.

### Data Source

Existing endpoint:

```http
GET /api/talents
```

Behavior today:

- Requires authentication.
- Returns active `STANDARD` talents only.
- Includes props, tags, acquisition restrictions, and granted EX powers.
- Ordered by `displayOrder`, then `name`.

Initial UI can filter client-side. If imported data becomes too large, promote
the same filter model into backend query parameters.

### Filters

Initial client-side filters:

- Search text: name, code, description, tags.
- Kind: combat/general.
- Attack type: melee, magic, special, not attack.
- Timing.
- Check type.
- Range type.
- Target type.
- Training talent.
- Has props.
- Grants EX power.
- Acquisition restriction from character master data. The menu order should be
  archetype, the three classes in that archetype, then the next archetype.

Later backend query shape:

```http
GET /api/talents?query=&kind=&attackType=&timing=&checkType=&rangeType=&targetType=&tag=&restriction=
```

Pagination can be deferred until the data volume proves it is needed.

### Layout

Use a dense operations layout, not a marketing page.

- Top toolbar: search input, compact filter controls, result count, refresh.
- Main area: two-column index-and-card layout on desktop.
- Left pane: lightweight talent index rows with name, max SR, timing, kind,
  attack type, tags, and relation counts.
- Right pane: selected talent rendered as a spreadsheet-like rule card.
- Mobile: list first, detail opens below or replaces the list.

The main detail card should preserve the group's existing spreadsheet reading
style: a compact title row, SR marker, tag row, rule cells, and source effect
text. Related props and granted EX powers should appear as smaller cards below
the selected talent card, with distinct visual tones and forced wrapping when
they sit beside each other.

Detail groups:

- Basic: code, name, max SR, kind, training flag.
- Rule timing: timing, check, target, range.
- Cost and limit: hate, fate, usage limit.
- Text: description plus preserved raw/formula fields.
- Acquisition: restrictions.
- Props: installed props with PR, type, attribute, trap/destructible flags.
- EX powers: granted EX powers as compact linked summaries.

## Sheet Lookup

### User Value

This is the bridge between approved profile and full sheet editing.

Initial screen should not pretend the sheet domain exists. It should show:

- The player's characters that reached `SHEET_DRAFT`.
- The profile identity needed for sheet context: class, subclass, race, level,
  CR, tags, and approval state.
- Links or embedded panes for talent and item lookup.

### Data Source

Existing endpoint:

```http
GET /api/characters/mine
```

Initial filtering:

- Show `SHEET_DRAFT` characters as sheet candidates.
- Hide `ARCHIVED` and `DELETE_PENDING` from the normal sheet candidate list.

Future backend endpoints:

```http
GET /api/character-sheets/mine
GET /api/character-sheets/{sheetId}
```

Future entities remain deferred until sheet editing begins.

## Item Lookup

### User Value

Players and GMs need a searchable reference for equipment and named items before
inventory and rewards depend on item instances.

### Initial State

Because item master data is not implemented yet, the first UI should render a
clear empty state:

- "아이템 마스터가 아직 준비되지 않았습니다."
- No fake item data.
- Keep the search/filter shell minimal until the backend contract exists.

### Future API

```http
GET /api/items?query=&category=&tag=&active=true
GET /api/items/{itemId}
```

Future list fields:

- id, code, name, category, price, rank or tier, tags, active.

Future detail fields:

- source text, properties, tags, named-item metadata, and later inventory
  compatibility notes.

## Authorization

Lookup screens are authenticated-user features.

- Player: can read active talents and future active item masters.
- GM/admin: same lookup access, with future edit actions shown only when CRUD
  exists.
- Admin-only CSV import remains separate under the admin section.

## Frontend Implementation Plan

Recommended file direction:

- `frontend/src/features/talents/TalentLookupPanel.tsx`
- `frontend/src/features/talents/talentFilters.ts`
- `frontend/src/features/sheets/SheetLookupPanel.tsx`
- `frontend/src/features/items/ItemLookupPanel.tsx`

Shared types should be added to `frontend/src/types.ts` from backend response
records.

`App.tsx` changes:

- Extend `View`.
- Add talent list state or load inside `TalentLookupPanel`.
- Add sidebar entries under a new `library` nav section.
- Keep `loadWorkspace` focused on profile/master data; lookup panels can fetch
  their own read-only data when opened.

## Backend Implementation Plan

For the first lookup UI, no backend change is required.

Near-term backend improvements:

- Add `TalentSearchCriteria` and filtered `GET /api/talents` query parameters.
- Consider returning a lightweight list DTO and keeping full details on
  `GET /api/talents/{talentId}` if imported data becomes large.
- Add integration tests for filter authorization and query behavior when server
  side filtering is introduced.

Item backend should wait until item master scope is defined.

## Demo

1. Player signs in.
2. Player opens `자료실 > 탤런트`.
3. Player searches by name/tag and filters combat metadata.
4. Player selects a talent and reads full details, including props and EX powers.
5. Player opens `자료실 > 시트` and sees sheet-draft characters.
6. Player opens `자료실 > 아이템` and sees the explicit not-ready empty state.

## Done Criteria

- Authenticated users can open the lookup section from the sidebar.
- Talent lookup loads data from `GET /api/talents`.
- Talent filters are deterministic and covered by focused frontend tests or
  extracted pure functions.
- Empty, loading, error, and no-results states are implemented.
- Item lookup does not show mock data.
- Sheet lookup only surfaces eligible character profiles and does not create
  sheet records yet.
