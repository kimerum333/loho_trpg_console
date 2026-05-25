alter table talents
    add column timing_raw varchar(100),
    add column check_raw varchar(100),
    add column my_check_modifier varchar(50),
    add column opponent_check_modifier varchar(50),
    add column target_raw varchar(100),
    add column target_formula varchar(50),
    add column range_raw varchar(100),
    add column range_formula varchar(50),
    add column cost_raw varchar(255),
    add column usage_limit_raw varchar(100);

alter table talents
    drop constraint ck_talents_timing;

alter table talents
    add constraint ck_talents_timing check (
        timing in (
            'ALWAYS',
            'TEXT',
            'ACTION',
            'BRIEFING',
            'PRE_PLAY',
            'INITIATIVE',
            'SETUP',
            'MOVE',
            'MINOR',
            'MAJOR',
            'CLEANUP',
            'BEFORE_CHECK',
            'AFTER_CHECK',
            'DAMAGE_ROLL',
            'BEFORE_DAMAGE_APPLY',
            'AFTER_DAMAGE_APPLY',
            'INSTANT',
            'REST_TIME'
        )
    );

alter table talents
    drop constraint ck_talents_check_type;

alter table talents
    add constraint ck_talents_check_type check (
        check_type in ('TEXT', 'AUTOMATIC_SUCCESS', 'CONTEST', 'BASIC', 'NONE')
    );

alter table talents
    drop constraint ck_talents_check_stat,
    drop constraint ck_talents_opponent_check_stat;

alter table talents
    add constraint ck_talents_check_stat check (
        my_contest_stat is null
        or my_contest_stat in (
            'HIT',
            'DODGE',
            'RESISTANCE',
            'ATHLETICS',
            'ENDURANCE',
            'DISPEL',
            'OPERATE',
            'PERCEPTION',
            'NEGOTIATION',
            'ANALYSIS',
            'KNOWLEDGE',
            'IDENTIFICATION_DIFFICULTY',
            'TEXT'
        )
    ),
    add constraint ck_talents_opponent_check_stat check (
        opponent_contest_stat is null
        or opponent_contest_stat in (
            'HIT',
            'DODGE',
            'RESISTANCE',
            'ATHLETICS',
            'ENDURANCE',
            'DISPEL',
            'OPERATE',
            'PERCEPTION',
            'NEGOTIATION',
            'ANALYSIS',
            'KNOWLEDGE',
            'IDENTIFICATION_DIFFICULTY',
            'TEXT'
        )
    );

alter table talents
    drop constraint ck_talents_range_type;

alter table talents
    add constraint ck_talents_range_type check (
        range_type in ('WEAPON', 'CLOSE', 'SQUARES', 'TEXT')
    );

alter table talents
    drop constraint ck_talents_target_type;

alter table talents
    add constraint ck_talents_target_type check (
        target_type in ('SELF', 'UNITS', 'AREA', 'WIDE_AREA', 'LINE', 'TEXT')
    );

alter table talents
    drop constraint ck_talents_usage_limit_formula;

alter table talents
    add constraint ck_talents_usage_limit_formula check (
        usage_limit_formula is null
        or usage_limit_formula in ('FIXED', 'SR_PLUS_FIXED', 'SR', 'SR_TIMES_FIXED')
    );

create table props (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(100) not null,
    default_pr integer,
    prop_type varchar(30) not null,
    attribute varchar(30) not null,
    destructible boolean not null,
    trap boolean not null,
    disarm_difficulty integer,
    analysis_difficulty integer,
    description text not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_props_code unique (code),
    constraint ux_props_name unique (name),
    constraint ck_props_default_pr check (default_pr is null or default_pr > 0),
    constraint ck_props_type check (prop_type in ('TERRAIN', 'SPACE', 'OBJECT', 'WALL', 'SCENE_EFFECT')),
    constraint ck_props_attribute check (attribute in ('MAGIC', 'MACHINE', 'NATURAL')),
    constraint ck_props_disarm_difficulty check (
        disarm_difficulty is null or disarm_difficulty > 0
    ),
    constraint ck_props_analysis_difficulty check (
        analysis_difficulty is null or analysis_difficulty > 0
    ),
    constraint ck_props_display_order check (display_order > 0)
);

create index ix_props_active_display_order
    on props (active, display_order, name);

alter table talent_props
    add column prop_master_id uuid references props (id),
    add column pr_formula varchar(100),
    add column raw_text text;

alter table talent_props
    drop constraint ck_talent_props_type;

alter table talent_props
    add constraint ck_talent_props_type check (
        prop_type in ('TERRAIN', 'SPACE', 'OBJECT', 'WALL', 'SCENE_EFFECT')
    );

alter table talent_props
    alter column pr drop not null;

alter table talent_props
    drop constraint ck_talent_props_pr;

alter table talent_props
    add constraint ck_talent_props_pr check (pr is null or pr > 0);

create table talent_tags (
    id uuid primary key,
    talent_id uuid not null references talents (id) on delete cascade,
    name varchar(50) not null,
    display_order integer not null,
    constraint ux_talent_tags unique (talent_id, name),
    constraint ck_talent_tags_display_order check (display_order > 0)
);

create index ix_talent_tags_talent_order
    on talent_tags (talent_id, display_order);

create table talent_acquisition_restrictions (
    id uuid primary key,
    talent_id uuid not null references talents (id) on delete cascade,
    restriction_type varchar(30) not null,
    reference_code varchar(100),
    display_text varchar(100) not null,
    raw_text varchar(255) not null,
    display_order integer not null,
    constraint ck_talent_acquisition_restriction_type check (
        restriction_type in ('COMMON', 'ARCHETYPE', 'MAIN_CLASS', 'RACE', 'SUBCLASS', 'TEXT')
    ),
    constraint ck_talent_acquisition_restrictions_display_order check (display_order > 0)
);

create index ix_talent_acquisition_restrictions_talent_order
    on talent_acquisition_restrictions (talent_id, display_order);

create index ix_talent_acquisition_restrictions_lookup
    on talent_acquisition_restrictions (restriction_type, reference_code);
