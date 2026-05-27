-- Prefix effects can now be added in-system through a submit/approve workflow,
-- not only by one-time CSV import. CSV-only provenance columns become nullable,
-- and master rows can carry who submitted and who approved them.
alter table prefix_effects
    add column submitted_by_member_id uuid references members (id),
    add column approved_by_member_id uuid references members (id);

alter table prefix_effects
    alter column source_file drop not null;

alter table prefix_effects
    alter column source_record_number drop not null;

-- The submission preserves the applicant's original proposal even after an admin
-- edits the values before approval. The published master row is built from the
-- approved (possibly edited) values and linked back here.
create table prefix_effect_submissions (
    id uuid primary key,
    submitted_by_member_id uuid not null references members (id),
    status varchar(20) not null,
    name varchar(100) not null,
    magic_grade integer not null,
    repeatable boolean not null,
    applicable_raw varchar(255) not null,
    exclusive_requirement_raw varchar(100),
    applicable_item_names varchar(255),
    unique_possession_limit boolean not null,
    effect text not null,
    reviewed_by_member_id uuid references members (id),
    reviewed_at timestamptz,
    decision_note varchar(1000),
    resulting_prefix_effect_id uuid references prefix_effects (id),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    constraint ck_prefix_effect_submissions_status
        check (status in ('SUBMITTED', 'APPROVED', 'REJECTED')),
    constraint ck_prefix_effect_submissions_magic_grade
        check (magic_grade between 0 and 99)
);

create index ix_prefix_effect_submissions_status_created
    on prefix_effect_submissions (status, created_at);

create index ix_prefix_effect_submissions_submitter
    on prefix_effect_submissions (submitted_by_member_id, created_at);
