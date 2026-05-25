create table talents (
    id uuid primary key,
    code varchar(50) not null,
    name varchar(100) not null,
    max_sr integer not null,
    timing varchar(30) not null,
    check_type varchar(30) not null,
    my_contest_stat varchar(30),
    opponent_contest_stat varchar(30),
    range_type varchar(30) not null,
    range_squares integer,
    target_type varchar(30) not null,
    target_number integer,
    target_selection varchar(30),
    hate_cost integer not null,
    fate_cost integer not null,
    training_talent boolean not null,
    talent_kind varchar(30) not null,
    attack_type varchar(30) not null,
    usage_limit_type varchar(30) not null,
    usage_limit_formula varchar(30),
    usage_limit_number integer,
    description text not null,
    display_order integer not null,
    active boolean not null,
    constraint ux_talents_code unique (code),
    constraint ux_talents_name unique (name),
    constraint ck_talents_max_sr check (max_sr between 1 and 5),
    constraint ck_talents_timing check (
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
            'CLEANUP'
        )
    ),
    constraint ck_talents_check_type check (
        check_type in ('TEXT', 'AUTOMATIC_SUCCESS', 'CONTEST', 'NONE')
    ),
    constraint ck_talents_check_stat check (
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
            'KNOWLEDGE'
        )
    ),
    constraint ck_talents_opponent_check_stat check (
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
            'KNOWLEDGE'
        )
    ),
    constraint ck_talents_range_type check (
        range_type in ('WEAPON', 'CLOSE', 'SQUARES')
    ),
    constraint ck_talents_range_squares check (
        range_squares is null or range_squares > 0
    ),
    constraint ck_talents_target_type check (
        target_type in ('SELF', 'UNITS', 'AREA', 'WIDE_AREA')
    ),
    constraint ck_talents_target_number check (
        target_number is null or target_number > 0
    ),
    constraint ck_talents_target_selection check (
        target_selection is null or target_selection in ('SELECTIVE', 'INDISCRIMINATE')
    ),
    constraint ck_talents_costs check (
        hate_cost >= 0 and fate_cost >= 0
    ),
    constraint ck_talents_talent_kind check (
        talent_kind in ('COMBAT', 'GENERAL')
    ),
    constraint ck_talents_attack_type check (
        attack_type in (
            'MELEE_ATTACK',
            'WEAPON_ATTACK',
            'SHOOTING_ATTACK',
            'MAGIC_ATTACK',
            'NOT_ATTACK'
        )
    ),
    constraint ck_talents_usage_limit_type check (
        usage_limit_type in ('SCENARIO', 'SCENE', 'ROUND', 'UNLIMITED')
    ),
    constraint ck_talents_usage_limit_formula check (
        usage_limit_formula is null or usage_limit_formula in ('FIXED', 'SR_PLUS_FIXED', 'SR')
    ),
    constraint ck_talents_usage_limit_number check (
        usage_limit_number is null or usage_limit_number > 0
    ),
    constraint ck_talents_display_order check (display_order > 0)
);

create index ix_talents_active_display_order on talents (active, display_order, name);
