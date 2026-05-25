create table characters (
    id uuid primary key,
    owner_id uuid not null references members (id),
    nickname varchar(50) not null,
    real_name varchar(50) not null,
    level integer not null,
    epic_level integer not null,
    cr integer not null,
    gender varchar(20) not null,
    age varchar(50) not null,
    race_id uuid not null references races (id),
    character_class_id uuid not null references character_classes (id),
    subclass_id uuid not null references subclasses (id),
    creed_id uuid not null references creeds (id),
    custom_creed_name varchar(50),
    custom_creed_tag varchar(50),
    custom_creed_summary varchar(255),
    custom_creed_description text,
    full_portrait_url varchar(2048) not null,
    thumbnail_portrait_url varchar(2048) not null,
    backstory text not null,
    slot_type varchar(30) not null,
    status varchar(30) not null,
    submitted_at timestamptz,
    approved_at timestamptz,
    approved_by_member_id uuid references members (id),
    rejected_at timestamptz,
    rejected_by_member_id uuid references members (id),
    rejection_reason varchar(1000),
    archived_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    constraint ck_characters_level check (level between 1 and 100),
    constraint ck_characters_epic_level check (epic_level between 0 and 2),
    constraint ck_characters_cr check (cr between 1 and 30),
    constraint ck_characters_gender check (gender in ('MALE', 'FEMALE')),
    constraint ck_characters_slot_type check (slot_type in ('BASE', 'TEMPORARY', 'HALL_OF_FAME')),
    constraint ck_characters_status check (
        status in (
            'PROFILE_DRAFT',
            'PROFILE_SUBMITTED',
            'PROFILE_REJECTED',
            'SHEET_DRAFT',
            'ARCHIVED'
        )
    )
);

create unique index ux_characters_nickname_lower on characters (lower(nickname));
create index ix_characters_owner_status on characters (owner_id, status);
create index ix_characters_status_submitted_at on characters (status, submitted_at);
create index ix_characters_race on characters (race_id);
create index ix_characters_class on characters (character_class_id);
create index ix_characters_subclass on characters (subclass_id);
create index ix_characters_creed on characters (creed_id);

create table character_custom_tags (
    id uuid primary key,
    character_id uuid not null references characters (id) on delete cascade,
    name varchar(30) not null,
    display_order integer not null,
    constraint ck_character_custom_tags_display_order check (display_order > 0)
);

create index ix_character_custom_tags_character_order
    on character_custom_tags (character_id, display_order);
