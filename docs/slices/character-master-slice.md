# Character Master Slice

## Scope

This slice adds the first character-related master data needed by character
profile creation.

Implemented:

- Race master table.
- Character class master table.
- Subclass master table.
- Creed tag master table.
- Creed master table.
- Fixed class archetype enum.
- Flyway schema migration.
- Flyway seed migration.
- Authenticated master lookup APIs.
- PostgreSQL-backed integration tests.

Deferred:

- Character profile lifecycle.
- Character sheet fields such as CR and detailed build data.
- Admin CRUD for master data.

## Master Data

### Race

Seeded races:

- `HUMAN` / 휴먼
- `ELF` / 엘프
- `DWARF` / 드워프
- `HALF_ALV` / 하프알브
- `RITIAN` / 법의족
- `CAT_FOLK` / 묘인족
- `WOLF_FANG` / 낭아족
- `FOX_TAIL` / 호미족

### Class Archetype

Class archetypes are fixed system categories.

- `WARRIOR` / 전사직
- `HEALER` / 회복직
- `WEAPON_ATTACKER` / 무기공격직
- `MAGIC_ATTACKER` / 마법공격직

### Character Class

Seeded classes:

- `GUARDIAN` / 가디언
- `SAMURAI` / 사무라이
- `MONK` / 몽크
- `CLERIC` / 클레릭
- `KANNAGI` / 칸나기
- `DRUID` / 드루이드
- `ASSASSIN` / 어새신
- `SWASHBUCKLER` / 스워시버클러
- `BARD` / 바드
- `SORCERER` / 소서러
- `SUMMONER` / 서머너
- `ENCHANTER` / 인챈터

### Subclass

The initial subclass seed contains 112 entries from the current source list.
Codes are first-pass stable identifiers and may be revised before production
data migration.

### Creed Tag And Creed

Creed tags are creed categories. Creeds are RP constraints or character
principles selected during character profile creation.

Seeded creed tags:

- `WARRIOR` / 무인
- `COMMONER` / 일반인
- `TECHNICIAN` / 기술자
- `ARTIST` / 예술가
- `FREE_SPIRIT` / 자유인
- `RULER` / 위정자
- `MERCHANT` / 상인
- `INTELLECTUAL` / 지식인
- `CUSTOM` / 임의

The initial creed seed contains 19 entries, including `CUSTOM` for later
free-form profile input.

## API

All endpoints require JWT authentication.

```http
GET /api/character-masters/races
```

```http
GET /api/character-masters/classes
```

```http
GET /api/character-masters/class-groups
```

```http
GET /api/character-masters/subclasses
```

```http
GET /api/character-masters/creed-tags
```

```http
GET /api/character-masters/creeds
```

## Character Profile Decisions

These decisions are reserved for the upcoming character profile slice:

- Gender is fixed to male/female.
- `level` is numeric.
- `cr` is numeric.
- `age` is free text to support values such as unknown, apparent age, or long
  fantasy lifespans.

## Notes

`code` is a stable domain identifier used by seed data, tests, imports, and
future rule logic. `id` remains the physical database identifier.
