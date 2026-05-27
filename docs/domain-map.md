# Domain Map

This document tracks the main domain areas and their relationships.

## Core Domains

### Identity And Access

- User account
- Role
- Permission
- Login credential
- Activity status
- Audit log

Initial roles:

- `ADMIN`
- `GM`
- `PLAYER`

Notes:

- Member management owns account, login identity, roles, profile, and activity
  status.
- Character slot count belongs to the member/account side because it limits how
  many characters a user may own.
- GM-specific records should not be forced into the member table just because a
  GM is also a member.

### Character Management

The character domain should eventually manage the full character sheet.
Implementation should start with a stable identity and approval workflow, then
expand into sheet details.

Entities:

- Character
- Character profile
- Race
- Character class
- Class archetype
- Subclass
- Creed tag
- Creed
- Character sheet revision
- Character approval request
- Character equipment
- Character inventory
- Character skill
- Character currency or assets

Important workflows:

- Player creates a character draft.
- Player submits the character for approval.
- GM or admin approves, rejects, or requests changes.
- Approved character can be used for session applications.
- Significant character sheet changes are revisioned.

Notes:

- One member can own multiple characters.
- The default character slot count is 4.
- Additional character slots can be opened through administrative action or a
  future purchase/reward policy.
- Character creation will depend heavily on master data from class, subclass,
  talent, and item domains. The frontend can compose the character-making flow by
  calling filtered backend APIs.
- Character management owns character identity, lifecycle, ownership, approval,
  and sheet-level state.
- Character profile approval is separated from character sheet approval. A
  profile approval moves the character to sheet drafting, not to playable
  completion.
- Base slot usage is counted from non-archived `BASE` slot characters.
- Race belongs to the character profile stage because it affects identity,
  appearance, and portrait selection.
- Character classes are grouped under fixed archetypes: warrior, healer, weapon
  attacker, and magic attacker.
- Creed tags categorize creeds. Creeds are selected during character profile
  creation and represent RP constraints or principles.

### Item Master

Item master data represents source item definitions, not a specific character's
owned item instance.

Entities:

- Item master
- Item category
- Item tag
- Item property
- Named item template or special item definition

Examples:

- Longsword, attack power 10, price 100g.
- Named item with tags such as extra attack count, damage enhancement, or
  movement enhancement.

Important workflows:

- Admin creates and updates item master records.
- Newly released items can be inserted frequently.
- Admin attaches multiple searchable/filterable tags to special items.
- GM or character inventory workflows reference item master records when
  creating actual item instances.

Notes:

- Tags should be flexible master data, not hard-coded enum values.
- A character-owned item should reference item master data but may carry
  instance-specific fields later.

### Session Management

Entities:

- Session
- Session schedule
- Session participant application
- Session participant
- Session result
- Session reward

Important workflows:

- GM creates a session.
- Players apply with approved characters.
- GM accepts or rejects applications.
- Session is completed or cancelled.
- GM records results and rewards.

### Play-Group Documents And Notices

Entities:

- Notice
- Rule document
- Static page
- Attachment

Important workflows:

- Admin or GM creates a notice.
- Notice can target all users or specific roles.
- Rule documents can be edited and versioned.

### Talent Master

Talent master data is similar to item master data, but it is used by character
creation and character sheet configuration.

Entities:

- Talent master
- Talent timing
- Talent check rule
- Talent range and target rule
- Talent usage limit
- Talent prop
- Prop master
- EX power
- Talent tag
- Talent acquisition restriction
- Class
- Subclass

Important workflows:

- Admin maintains class, subclass, and talent master data.
- Character creation queries available talents by class, subclass, level, and
  prerequisites.
- Talents can be searched or filtered by type and combat metadata.
- A talent can install one or more props, such as traps, poison gas, terrain,
  spaces, objects, walls, or scene effects.
- A talent can grant one or more EX powers. EX powers use the same data shape as
  talents, but their max SR is fixed to 1 and they are not normal learned
  talents.
- Talent acquisition restrictions are stored separately from the talent row.
  They preserve source text and optionally carry a normalized type and reference
  code for class, archetype, race, subclass, common, or free-text conditions.
- Talent tags are stored as repeatable rows because the source data contains
  many searchable tags beyond combat/general/training/attack-type shortcuts.
- Source CSV import is an admin operation. The dry-run report must be clean
  before import, and import uses deterministic generated codes so repeated runs
  update the same talent and prop rows instead of duplicating them.

Notes:

- The source term is talent, not skill, so code and API naming should use
  `Talent`.
- Character-selected talents should be modeled separately from talent master
  data.
- Talent API responses include related props and granted EX powers because those
  related records can be necessary to understand what the talent actually does.
- CSV-imported source text should be preserved through raw/formula fields for
  timing, check, target, range, cost, usage limit, and prop PR. The normalized
  enum fields support filtering, while raw fields prevent rule text loss.

### Item Master

Item master data is reusable item, equipment, summon, service, and prefix data.
It is used by library lookup first, then by character sheet equipment and
inventory workflows.

Entities:

- Item master
- Item tag
- Item related EX power
- Prefix effect
- Item category
- Equipment position
- Weapon type
- Weapon attack type

Important workflows:

- Admin imports the current `item-csv` files after a clean dry-run.
- Players browse item master data in the library while comparing starting
  equipment and talents.
- Character sheets later reference item master records when creating actual
  inventory items.
- Prefix effects are imported as master data with MG, applicability text, and
  effect text.
- Summon and magic-tool EX power rows can be attached to items directly or by
  matching names mentioned in item effect text.

Notes:

- IR allows 0 through 99 because source event summon rows include IR 0.
- Item MG is nullable. Equipment `MG 1` through `MG 8` source columns are price
  reference columns and are not stored as item fields.
- Weapon types include sword, mace/axe, staff, katana, whip, thrown, bow, spear,
  crossbow, and martial. Crossbow takes priority over bow when both tags are
  present, while the raw tags still preserve both.
- Instruments are not weapons. They remain searchable through tags and the
  `instrument` flag.
- Ranged weapon attack type is inferred from thrown, bow, and crossbow; other
  weapon types are melee.
- CSV-imported source text is preserved through raw fields so unusual rows can
  be reviewed without re-opening the spreadsheet.

### GM Currency

GM currency tracks resources earned and spent by users in their GM capacity.
It is intentionally separated from member management.

Entities:

- GM wallet
- GM currency transaction

Important workflows:

- A member receives a GM wallet only when they gain or spend GM currency.
- GM currency changes are recorded as transactions.
- Admin can adjust GM currency with an audited reason.

Notes:

- Separating this avoids nullable GM-only columns on every member row.
- The relationship between member and GM wallet is one-to-zero-or-one.

### Character Inventory

Character inventory owns actual item instances possessed by characters.

Entities:

- Character item
- Inventory location
- Equipment slot
- Item movement history

Important workflows:

- Character receives an item from session reward, trade, auction settlement, or
  admin adjustment.
- Character changes an item's location or equipped state.
- Character item can move between bag, warehouse, left hand, right hand, or
  other equipment/storage states.

Notes:

- Inventory state belongs here, not in item master.
- A character item references an item master record.
- The domain should protect invalid equipment states, such as equipping the
  same item to incompatible slots.

### Character Trade

Trading is separate from inventory even though it changes inventory state.

Entities:

- Trade
- Trade participant
- Trade offered item
- Trade offered currency
- Trade decision

Important workflows:

- Character proposes a trade to another character.
- Both sides confirm or cancel.
- On settlement, inventory ownership changes atomically.
- Trade result is recorded for audit/history.

Notes:

- The trading domain coordinates inventory changes rather than storing all
  inventory state itself.

### Auction House

Auction house handles named item auctions and related bidding.

Entities:

- Auction
- Auction lot
- Auction bid
- Auction settlement

Important workflows:

- GM or admin lists a named item.
- Characters place bids.
- Auction closes.
- Winning character receives the item through inventory settlement.

Notes:

- The bidding subject is a character, not just a member.
- Auction should integrate with notification and inventory after the core
  workflow is stable.

### Requests And Complaints

Entities:

- Request ticket
- Request category
- Request comment
- Request decision

Important workflows:

- Player submits a request.
- Admin or GM triages it.
- Responsible staff comments, approves, rejects, or resolves it.
- Status changes are auditable.

### Notification

Channels:

- Email
- In-app notification

Events:

- Character approval status changed.
- Session application status changed.
- Session schedule changed.
- Auction status changed.
- Request ticket updated.
- Notice published.

## Cross-Cutting Concerns

- Authorization
- Audit logging
- Validation
- Search and filtering
- Pagination
- File attachments
- Email templates
- Time zone handling
