create table races (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(50) not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_races_code unique (code),
    constraint ux_races_name unique (name),
    constraint ck_races_display_order check (display_order > 0)
);

create table character_classes (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(50) not null,
    archetype varchar(30) not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_character_classes_code unique (code),
    constraint ux_character_classes_name unique (name),
    constraint ck_character_classes_archetype check (
        archetype in ('WARRIOR', 'HEALER', 'WEAPON_ATTACKER', 'MAGIC_ATTACKER')
    ),
    constraint ck_character_classes_display_order check (display_order > 0)
);

create index ix_character_classes_archetype_display_order
    on character_classes (archetype, display_order);

create table subclasses (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(50) not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_subclasses_code unique (code),
    constraint ux_subclasses_name unique (name),
    constraint ck_subclasses_display_order check (display_order > 0)
);

create table creed_tags (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(50) not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_creed_tags_code unique (code),
    constraint ux_creed_tags_name unique (name),
    constraint ck_creed_tags_display_order check (display_order > 0)
);

create table creeds (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(50) not null,
    creed_tag_id uuid not null,
    summary varchar(255) not null,
    description text not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_creeds_code unique (code),
    constraint ux_creeds_name unique (name),
    constraint ck_creeds_display_order check (display_order > 0),
    constraint fk_creeds_creed_tag foreign key (creed_tag_id) references creed_tags (id)
);

create index ix_creeds_creed_tag_display_order
    on creeds (creed_tag_id, display_order);
