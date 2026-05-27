# Item Master Slice

## Goal

Build reusable item master data so character sheet drafting can let players
compare starting equipment and talents in one workflow.

This slice should import source CSV files into searchable item and prefix master
data. Character-owned inventory remains deferred.

## Current Progress

Implemented:

- Item master tables, item tags, related EX powers, and prefix effects.
- Item CSV dry-run and idempotent import.
- Authenticated item and prefix lookup APIs.
- Item and prefix lookup screens in the library workspace.
- Member prefix effect submission history.
- Admin prefix effect review with editable approval, rejection, and direct
  creation.
- PostgreSQL-backed integration tests for import, lookup, and prefix review
  workflows.

Deferred:

- Character starting loadout.
- Character-owned item instances.
- Inventory movement and equipment state.
- Prefix rule enforcement in character sheet validation.
- Named item templates for auctions and rewards.
- Magic price formula/table unless the UI needs price simulation.

## Current Source Files

Source CSV files are stored under `item-csv/`.

Observed groups:

- Equipment: one-hand weapons, two-hand weapons, armor, support equipment.
- Consumables and services: food, drinks, potions, scrolls, charms, services,
  miscellaneous items.
- Special sources: summon items, event additions, union-only items.
- Prefix data: `프리픽스드 리스트`.
- Current dry-run result: 774 item rows, 270 prefix rows, 93 related EX power
  rows, 5 shifted summon rows, and 0 issues.

The files are not uniform. Some files have an empty first header column that
should be normalized to `name`. Some rows are section or note rows and must not
be imported as item records. Some event and union rows use summon-style columns
inside equipment-style files, so the importer must detect and normalize row
shape, not only file shape.

## Item Master Decisions

### IR

IR is the item rank.

- Code stores this as `rank`; UI displays it as IR.
- Allow `0..99`.
- `0` exists in current event summon items.
- EX power rows may use `-`; those should not become normal item master rows.

### MG

MG is magic grade when an item or item instance has magic effects.

- Prefer nullable `mg` over sentinel `0` for "no magic grade".
- Code stores this as `magicGrade`; values should be `null` or `0..99`
  depending on source row type.
- Source `MG 1` through `MG 8` columns in equipment CSVs are not item MG values.
  They are price references for applying each MG level.
- Do not store the `MG 1..8` price columns on `ItemMaster` for the first MVP.
  If needed later, model the formula or a separate magic-price table.

### Shared Rule Fields

Item rule fields overlap with talent rule fields:

- Timing
- Target
- Check
- Cost

Store both normalized enum fields where parsing is reliable and raw text fields
where source expressions should be preserved.

### Prices

- `price` is numeric when the source value is numeric.
- Preserve `priceRaw` because values such as `30~` exist.
- Equipment MG price columns should be ignored by the first item master import
  unless a later pricing feature needs them.

### Text

- `effect` is long source text.
- Preserve optional note, flavor text, event source, and source file/row metadata
  where available.

## Tags

Item tags are important because prefix applicability depends on them.

Store repeatable item tags instead of only enum columns. Also derive selected
normalized fields from tags for sheet calculations.

Observed tag families:

- Equipment position: `한손`, `양손`, `보조장비`, `머리`, `팔`, `다리`, `외투`,
  `가방`.
- Armor: `연갑`, `경갑`, `중갑`.
- Weapon type: `검`, `둔기/도끼`, `지팡이`, `카타나`, `채찍`, `투척`, `활`,
  `창`, `쇠뇌`, `격투`.
- Non-weapon equipment markers: `방패`, `악기`, `마석`, `마도서`.
- Availability/source: `비매품`, `거래불가`, `특산품`, `이벤트 배포`.
- Consumable/service kinds: `소모품`, `식료`, `물약`, `주약`, `두루마리`,
  `영부`, `보주`, `서비스`.
- Other data tags: `소환`, `EX파워`, `마법도구`, `설치`, and elemental tags.

### Equipment Position

Initial normalized equipment position candidates:

- `ONE_HAND`
- `TWO_HANDS`
- `SUPPORT`
- `LIGHT_ARMOR`
- `MEDIUM_ARMOR`
- `HEAVY_ARMOR`
- `HEAD`
- `LEGS`
- `ARMS`
- `CLOAK`
- `BAG`

Head, legs, arms, cloak, and bag are support-equipment-like positions, but this
can be derived from tags and does not need duplicate storage as a second
position column.

### Weapon Type

Initial normalized weapon type candidates:

- `SWORD`
- `MACE_AXE`
- `STAFF`
- `KATANA`
- `WHIP`
- `THROWN`
- `BOW`
- `SPEAR`
- `CROSSBOW`
- `MARTIAL`

`악기` is not a weapon type. Model it as an instrument flag or tag.

Crossbow rows also carry the `활` tag. The normalized weapon type should prefer
`CROSSBOW` when both tags are present, while preserving both raw tags.

### Weapon Attack Type

Add a normalized attack type for weapons where possible:

- `MELEE`
- `RANGED`

Current rule of thumb:

- `투척`, `활`, and `쇠뇌` are ranged weapons.
- Other weapon types are melee weapons.

This helps parse prefix applicability such as `[백병공격] 가능한 무기`.

## Combat Stats

Source columns include:

- Attack power
- Hit modifier
- Range
- Physical defense
- Magic defense
- Magic power
- Action modifier

Stats should be nullable when absent.

Important split:

- Weapon attack power becomes base `attackPower`.
- `[보조장비][팔]` attack values become `extraAttackPower`.
- Weapon magic power and `[보조장비][마석]` magic power become base
  `magicPower`.
- `[보조장비][팔]` magic values become `extraMagicPower`.

The importer should report how each source value was classified.

## Prefix Effects

Prefix effects are separate master data.

Implemented model:

- `PrefixEffect`
  - code
  - name
  - magicGrade
  - repeatable
  - applicableRaw
  - exclusiveRequirementRaw
  - applicableItemNames
  - uniquePossessionLimit
  - effect
  - source file and row metadata
  - submitted/approved provenance
  - active
  - displayOrder
- A later `PrefixApplicableTag` or richer applicability rule table if sheet
  validation needs it.

MG decisions:

- Prefix MG values currently include `0..5`.
- `명품의` is an MG 0 special prefix.
- A prefixed item instance calculates MG from attached prefix effects.

Applicability is partly structured and partly free text:

- Easy examples: `[방패]`, `[팔]`, `[지팡이][마석]`.
- Rule-like examples: `모든 무기`, `[한손] 무기`, `[백병공격] 가능한 무기`.
- Item-name examples: `무기집, 상급 무기집`, `집중의 마도서`.

For the first import, preserve `applicableRaw` without enforcing applicability
rules. Parse reliable tags later when sheet validation needs them.

Updated working decisions:

- Expand selectable variants into separate prefix effects during import. Examples
  include elemental variants and similar "choose one option" effects.
- Preserve exclusive requirements such as `〈전사직〉 전용` in a raw text column
  such as `exclusiveRequirementRaw` rather than modeling each requirement type
  immediately.
- Store item-name-only applicability such as `무기집, 상급 무기집` or
  `집중의 마도서` in `applicableItemNames`. A separate join table is deferred
  until validation needs richer item-name matching.
- Store "cannot own two or more items with this prefix" as a simple flag for
  later inventory validation.

Stack policy should initially be conservative:

- Preserve raw effect text.
- Detect obvious phrases such as "다중 사용으로 누적되지 않는다", "추가로 부여",
  "중복해 선택할 수는 없다", and "2개 이상 소지할 수 없다".
- Do not over-normalize until sheet rules need enforcement.

## Prefix Effect Submissions

Prefix effects can also be proposed through the application instead of CSV.

Implemented workflow:

1. Any authenticated active member submits a proposed prefix effect.
2. The submitted values remain preserved on the submission row.
3. Admins can list submitted, approved, and rejected proposals.
4. Admins approve with edits, reject with a reason, or create a prefix effect
   directly.
5. Approval creates an active `PrefixEffect` master row and records submitter
   and approver provenance.

Submission statuses:

- `SUBMITTED`
- `APPROVED`
- `REJECTED`

Validation remains conservative: the backend trims and stores composed raw
applicability text and item-name applicability, but it does not attempt to
fully validate item applicability until character-owned item workflows exist.

## Named Items

Named items are an extension of prefixed items, not a separate first-class item
master in the initial model.

Named item instance behavior:

- Has base item.
- May have prefix effects.
- Has additional named effect text.
- MG is fixed to `6`.

If auctions or rewards later need reusable named item definitions, introduce a
`NamedItemTemplate` then.

## Import Strategy

The import workflow mirrors the talent CSV workflow:

1. Dry-run all item CSV files.
2. Report parsed item rows, skipped section rows, prefix rows, and issues.
3. Preserve source file and row number.
4. Import idempotently using deterministic generated codes.

Importer responsibilities:

- Normalize empty first header column to `name`.
- Skip section/note rows.
- Detect summon-style shifted rows in event and union files.
- Parse bracket tags.
- Preserve raw fields when normalized parsing is uncertain.
- Classify attack/magic values into base or extra stats.
- Preserve prefix applicability raw text and parse reliable tags only.
