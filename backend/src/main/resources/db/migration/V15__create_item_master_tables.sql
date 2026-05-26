create table items (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(150) not null,
    item_category varchar(30) not null,
    category_raw varchar(100),
    rank integer not null,
    magic_grade integer,
    timing_raw varchar(100),
    target_raw varchar(100),
    range_raw varchar(100),
    check_raw varchar(100),
    cost_raw varchar(100),
    price integer,
    price_raw varchar(50),
    effect text not null,
    flavor_text text,
    event_name varchar(150),
    equipment_position varchar(30),
    weapon_type varchar(30),
    weapon_attack_type varchar(30),
    lightweight boolean not null,
    shield boolean not null,
    instrument boolean not null,
    not_for_sale boolean not null,
    trade_locked boolean not null,
    attack_power integer,
    extra_attack_power integer,
    hit_modifier integer,
    physical_defense integer,
    magical_defense integer,
    magic_power integer,
    extra_magic_power integer,
    action_modifier integer,
    source_file varchar(255) not null,
    source_record_number integer not null,
    source_row_kind varchar(30) not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_items_code unique (code),
    constraint ux_items_name unique (name),
    constraint ck_items_category check (
        item_category in (
            'WEAPON',
            'ARMOR',
            'SUPPORT',
            'MAGIC_TOOL',
            'SUMMON',
            'CONSUMABLE',
            'STORAGE',
            'SERVICE',
            'OTHER'
        )
    ),
    constraint ck_items_rank check (rank between 0 and 99),
    constraint ck_items_magic_grade check (magic_grade is null or magic_grade between 0 and 99),
    constraint ck_items_price check (price is null or price >= 0),
    constraint ck_items_equipment_position check (
        equipment_position is null
        or equipment_position in (
            'ONE_HAND',
            'TWO_HANDS',
            'SUPPORT',
            'LIGHT_ARMOR',
            'MEDIUM_ARMOR',
            'HEAVY_ARMOR',
            'HEAD',
            'LEGS',
            'ARMS',
            'CLOAK',
            'BAG'
        )
    ),
    constraint ck_items_weapon_type check (
        weapon_type is null
        or weapon_type in (
            'SWORD',
            'MACE_AXE',
            'STAFF',
            'KATANA',
            'WHIP',
            'THROWN',
            'BOW',
            'SPEAR',
            'CROSSBOW',
            'MARTIAL'
        )
    ),
    constraint ck_items_weapon_attack_type check (
        weapon_attack_type is null or weapon_attack_type in ('MELEE', 'RANGED')
    ),
    constraint ck_items_source_row_kind check (source_row_kind in ('STANDARD', 'SHIFTED_SUMMON')),
    constraint ck_items_attack_power check (attack_power is null or attack_power between 1 and 99),
    constraint ck_items_extra_attack_power check (extra_attack_power is null or extra_attack_power between 1 and 99),
    constraint ck_items_hit_modifier check (hit_modifier is null or hit_modifier between -99 and 99),
    constraint ck_items_physical_defense check (physical_defense is null or physical_defense between 1 and 99),
    constraint ck_items_magical_defense check (magical_defense is null or magical_defense between 1 and 99),
    constraint ck_items_magic_power check (magic_power is null or magic_power between 1 and 99),
    constraint ck_items_extra_magic_power check (extra_magic_power is null or extra_magic_power between 1 and 99),
    constraint ck_items_action_modifier check (action_modifier is null or action_modifier between -99 and 99),
    constraint ck_items_source_record_number check (source_record_number > 0),
    constraint ck_items_display_order check (display_order > 0)
);

create index ix_items_active_display_order
    on items (active, display_order, name);

create index ix_items_category_rank
    on items (item_category, rank, name);

create index ix_items_weapon_lookup
    on items (weapon_type, weapon_attack_type, rank);

create table item_tags (
    id uuid primary key,
    item_id uuid not null references items (id) on delete cascade,
    name varchar(50) not null,
    display_order integer not null,
    constraint ux_item_tags unique (item_id, name),
    constraint ck_item_tags_display_order check (display_order > 0)
);

create index ix_item_tags_name
    on item_tags (name);

create index ix_item_tags_item_order
    on item_tags (item_id, display_order);

create table item_related_powers (
    id uuid primary key,
    item_id uuid not null references items (id) on delete cascade,
    name varchar(150) not null,
    timing_raw varchar(100),
    target_raw varchar(100),
    range_raw varchar(100),
    check_raw varchar(100),
    cost_raw varchar(100),
    tags_raw varchar(255),
    effect text not null,
    display_order integer not null,
    constraint ck_item_related_powers_display_order check (display_order > 0)
);

create index ix_item_related_powers_item_order
    on item_related_powers (item_id, display_order);

create table prefix_effects (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(100) not null,
    magic_grade integer not null,
    repeatable boolean not null,
    applicable_raw varchar(255) not null,
    effect text not null,
    source_file varchar(255) not null,
    source_record_number integer not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_prefix_effects_code unique (code),
    constraint ux_prefix_effects_name unique (name),
    constraint ck_prefix_effects_magic_grade check (magic_grade between 0 and 99),
    constraint ck_prefix_effects_source_record_number check (source_record_number > 0),
    constraint ck_prefix_effects_display_order check (display_order > 0)
);

create index ix_prefix_effects_active_display_order
    on prefix_effects (active, display_order, name);

create index ix_prefix_effects_magic_grade
    on prefix_effects (magic_grade, name);
