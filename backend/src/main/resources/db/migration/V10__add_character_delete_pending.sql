alter table characters
    add column deletion_requested_at timestamptz,
    add column status_before_deletion varchar(30);

alter table characters
    drop constraint ck_characters_status;

alter table characters
    add constraint ck_characters_status check (
        status in (
            'PROFILE_DRAFT',
            'PROFILE_SUBMITTED',
            'PROFILE_REJECTED',
            'SHEET_DRAFT',
            'DELETE_PENDING',
            'ARCHIVED'
        )
    );

alter table characters
    add constraint ck_characters_status_before_deletion check (
        status_before_deletion is null
        or status_before_deletion in (
            'PROFILE_DRAFT',
            'PROFILE_SUBMITTED',
            'PROFILE_REJECTED',
            'SHEET_DRAFT'
        )
    );

create index ix_characters_status_deletion_requested_at
    on characters (status, deletion_requested_at);
