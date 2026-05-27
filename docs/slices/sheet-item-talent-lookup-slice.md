# Sheet, Item, And Talent Lookup Slice

## Goal

Give authenticated users a read-only workspace for building and checking
character sheets with master data close at hand.

This slice starts from lookup, not editing. The first useful demo should let a
player open a sheet workspace, browse active talents, inspect talent details,
browse imported items and prefix effects, and understand where full sheet
editing will attach later.

## Current Context

Available now:

- Authenticated workspace shell with role-aware sidebar navigation.
- Character profile lifecycle through `SHEET_DRAFT`.
- Character master APIs for race, class, subclass, and creed data.
- Talent master persistence, CSV import, and authenticated active talent lookup.
- Admin-only talent CSV import UI.
- Item master persistence, CSV import, and authenticated active item lookup.
- Prefix effect master data, lookup, member submission, and admin review.
- Admin-only item CSV import UI.

Not implemented yet:

- Character sheet entity and sheet revision model.
- Character-selected talents.
- Character inventory.
- Character-owned item instances and prefix application validation.

## UI Entry Point

The sidebar exposes a library section:

- `자료실`
  - `시트`
  - `특기`
  - `아이템`
  - `프리픽스드`
  - `프리픽스드 신청`

The implementation uses separate workspace views:

- `sheet-lookup`
- `talent-lookup`
- `item-lookup`
- `prefix-lookup`
- `prefix-submit`

The lookup panels load their own read-only data when opened so workspace
bootstrap remains focused on the current user, character profiles, and character
master data.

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

### Data Source

```http
GET /api/items
GET /api/items/{itemId}
```

Behavior today:

- Requires authentication.
- Returns active item master records.
- Includes tags, normalized category/equipment/weapon fields, combat stats,
  preserved source text, and related EX powers.
- Client-side filtering and stable index sorting are used for the current data
  volume.

### Filters

Initial client-side filters:

- Search text: name, code, effect, tags, source file.
- Category.
- Equipment position.
- Weapon type, with `경량` exposed as a practical weapon-filter option.
- Availability/sale state.
- Tag, excluding labels already covered by the main category/position/weapon
  filters.

### Layout

- Top toolbar: search input, compact filters, result count, refresh.
- Main area: two-column index-and-card layout on desktop.
- Detail cards vary by item kind so weapons, armor, support equipment,
  consumables, summons, and generic items emphasize different comparison fields.
- Related EX powers render as compact cards below the selected item.

## Prefix Effect Lookup

### User Value

Players and GMs need a searchable reference for prefix effects before inventory
and item-instance validation exist.

### Data Source

```http
GET /api/items/prefix-effects
```

Behavior today:

- Requires authentication.
- Returns active imported or admin-created prefix effects.
- Preserves `applicableRaw`, `exclusiveRequirementRaw`, item-name applicability,
  repeatability, unique-possession limit, provenance, and effect text.

### Filters

Initial client-side filters:

- Search text: name, code, applicability, exclusive requirement, item names,
  source file, effect.
- Magic grade.
- Repeatability.
- Applicable tag extracted from bracketed applicability text.

## Prefix Effect Submission

Players can submit proposed prefix effects for admin review.

Implemented endpoints:

```http
POST /api/prefix-effect-submissions
GET /api/prefix-effect-submissions/mine
```

Admin review remains under the admin section:

```http
GET /api/admin/prefix-effects/submissions
POST /api/admin/prefix-effects/submissions/{submissionId}/approve
POST /api/admin/prefix-effects/submissions/{submissionId}/reject
POST /api/admin/prefix-effects
```

The submission form composes `applicableRaw` and item-name applicability from
structured controls, but the backend stores the resulting text conservatively.

## Authorization

Lookup screens are authenticated-user features.

- Player: can read active talents, active item masters, and active prefix
  effects.
- Player: can submit prefix effect proposals and read their own submission
  history.
- GM/admin: same lookup access.
- Admin: can import CSV data, review prefix effect submissions, and create
  prefix effects directly.

## Frontend Implementation

Relevant files:

- `frontend/src/features/talents/TalentLookupPanel.tsx`
- `frontend/src/features/talents/talentFilters.ts`
- `frontend/src/features/sheets/SheetLookupPanel.tsx`
- `frontend/src/features/items/ItemLookupPanel.tsx`
- `frontend/src/features/items/PrefixEffectLookupPanel.tsx`
- `frontend/src/features/items/PrefixEffectSubmitPanel.tsx`
- `frontend/src/features/items/PrefixEffectReviewPanel.tsx`

Shared response types live in `frontend/src/types.ts`.

`App.tsx` responsibilities:

- Own the current `View`.
- Load lookup data inside each lookup panel.
- Render sidebar entries under the `library` nav section.
- Keep `loadWorkspace` focused on profile/master data; lookup panels can fetch
  their own read-only data when opened.

## Backend Implementation

Implemented backend support:

- `GET /api/talents`
- `GET /api/items`
- `GET /api/items/{itemId}`
- `GET /api/items/prefix-effects`
- `POST /api/prefix-effect-submissions`
- `GET /api/prefix-effect-submissions/mine`
- Admin prefix review endpoints under `/api/admin/prefix-effects`.

Near-term backend improvements:

- Add `TalentSearchCriteria` and filtered `GET /api/talents` query parameters.
- Add item and prefix server-side search parameters if imported data volume
  starts to make client-side filtering uncomfortable.
- Consider returning a lightweight list DTO and keeping full details on
  detail endpoints if imported data becomes large.
- Add integration tests for filter authorization and query behavior when server
  side filtering is introduced.

## Demo

1. Player signs in.
2. Player opens `자료실 > 탤런트`.
3. Player searches by name/tag and filters combat metadata.
4. Player selects a talent and reads full details, including props and EX powers.
5. Player opens `자료실 > 시트` and sees sheet-draft characters.
6. Player opens `자료실 > 아이템` and compares imported item records.
7. Player opens `자료실 > 프리픽스드` and reads prefix effect details.
8. Player submits a proposed prefix effect.
9. Admin reviews the proposal and approves it into the prefix master list.

## Done Criteria

- Authenticated users can open the lookup section from the sidebar.
- Talent lookup loads data from `GET /api/talents`.
- Item lookup loads data from `GET /api/items`.
- Prefix lookup loads data from `GET /api/items/prefix-effects`.
- Prefix submission and admin review workflows are implemented.
- Talent filters are deterministic and covered by focused frontend tests or
  extracted pure functions.
- Empty, loading, error, and no-results states are implemented for lookup
  panels.
- Sheet lookup only surfaces eligible character profiles and does not create
  sheet records yet.
