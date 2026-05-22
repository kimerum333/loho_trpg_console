create table auth_credentials (
    id uuid primary key,
    member_id uuid not null,
    password_hash varchar(100) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    constraint fk_auth_credentials_member foreign key (member_id) references members (id),
    constraint ux_auth_credentials_member unique (member_id)
);

create table refresh_tokens (
    id uuid primary key,
    member_id uuid not null,
    token_hash varchar(64) not null,
    family_id uuid not null,
    status varchar(30) not null,
    expires_at timestamptz not null,
    created_at timestamptz not null,
    used_at timestamptz,
    rotated_to_token_id uuid,
    constraint fk_refresh_tokens_member foreign key (member_id) references members (id),
    constraint ck_refresh_tokens_status check (status in ('ACTIVE', 'ROTATED', 'REVOKED'))
);

create unique index ux_refresh_tokens_token_hash on refresh_tokens (token_hash);
create index ix_refresh_tokens_member_status on refresh_tokens (member_id, status);
create index ix_refresh_tokens_family_status on refresh_tokens (family_id, status);

