create table members (
    id uuid primary key,
    email varchar(255) not null,
    display_name varchar(50) not null,
    role varchar(30) not null,
    status varchar(30) not null,
    character_slot_limit integer not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    constraint ck_members_character_slot_limit check (character_slot_limit >= 0),
    constraint ck_members_role check (role in ('ADMIN', 'GM', 'PLAYER')),
    constraint ck_members_status check (status in ('ACTIVE', 'SUSPENDED', 'WITHDRAWN'))
);

create unique index ux_members_email on members (email);

