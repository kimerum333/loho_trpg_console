alter table talents
    add column entry_type varchar(30) not null default 'STANDARD';

alter table talents
    add constraint ck_talents_entry_type check (entry_type in ('STANDARD', 'EX_POWER'));

alter table talents
    add constraint ck_talents_ex_power_max_sr check (
        entry_type <> 'EX_POWER' or max_sr = 1
    );

create table talent_props (
    id uuid primary key,
    talent_id uuid not null references talents (id) on delete cascade,
    name varchar(100) not null,
    pr integer not null,
    prop_type varchar(30) not null,
    attribute varchar(30) not null,
    destructible boolean not null,
    trap boolean not null,
    disarm_difficulty integer,
    analysis_difficulty integer,
    description text not null,
    display_order integer not null,
    constraint ck_talent_props_pr check (pr > 0),
    constraint ck_talent_props_type check (prop_type in ('TERRAIN', 'SPACE', 'SCENE_EFFECT')),
    constraint ck_talent_props_attribute check (attribute in ('MAGIC', 'MACHINE', 'NATURAL')),
    constraint ck_talent_props_disarm_difficulty check (
        disarm_difficulty is null or disarm_difficulty > 0
    ),
    constraint ck_talent_props_analysis_difficulty check (
        analysis_difficulty is null or analysis_difficulty > 0
    ),
    constraint ck_talent_props_display_order check (display_order > 0)
);

create index ix_talent_props_talent_order
    on talent_props (talent_id, display_order);

create table talent_granted_ex_powers (
    id uuid primary key,
    source_talent_id uuid not null references talents (id) on delete cascade,
    ex_power_talent_id uuid not null references talents (id),
    display_order integer not null,
    constraint ux_talent_granted_ex_powers unique (source_talent_id, ex_power_talent_id),
    constraint ck_talent_granted_ex_powers_display_order check (display_order > 0),
    constraint ck_talent_granted_ex_powers_not_self check (source_talent_id <> ex_power_talent_id)
);

create index ix_talent_granted_ex_powers_source_order
    on talent_granted_ex_powers (source_talent_id, display_order);

create index ix_talent_granted_ex_powers_ex_power
    on talent_granted_ex_powers (ex_power_talent_id);
