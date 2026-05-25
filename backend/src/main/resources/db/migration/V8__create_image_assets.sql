create table image_assets (
    id uuid primary key,
    uploader_id uuid not null references members (id),
    original_filename varchar(255) not null,
    stored_filename varchar(255) not null,
    content_type varchar(100) not null,
    size_bytes bigint not null,
    status varchar(20) not null,
    created_at timestamptz not null,
    connected_at timestamptz,
    constraint ux_image_assets_stored_filename unique (stored_filename),
    constraint ck_image_assets_size_bytes check (size_bytes > 0),
    constraint ck_image_assets_status check (status in ('ORPHAN', 'CONNECTED'))
);

create index ix_image_assets_status_created_at on image_assets (status, created_at);
create index ix_image_assets_uploader_created_at on image_assets (uploader_id, created_at);

alter table characters
    add column portrait_image_id uuid references image_assets (id);

create index ix_characters_portrait_image on characters (portrait_image_id);
