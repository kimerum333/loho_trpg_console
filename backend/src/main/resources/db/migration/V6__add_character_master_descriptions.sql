alter table races
    add column description varchar(500) not null default '';

alter table character_classes
    add column description varchar(500) not null default '';
