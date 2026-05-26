alter table prefix_effects
    add column exclusive_requirement_raw varchar(100),
    add column applicable_item_names varchar(255),
    add column unique_possession_limit boolean not null default false;
