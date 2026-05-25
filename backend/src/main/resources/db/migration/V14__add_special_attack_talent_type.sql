alter table talents
    drop constraint ck_talents_attack_type;

alter table talents
    add constraint ck_talents_attack_type check (
        attack_type in (
            'MELEE_ATTACK',
            'WEAPON_ATTACK',
            'SHOOTING_ATTACK',
            'MAGIC_ATTACK',
            'SPECIAL_ATTACK',
            'NOT_ATTACK'
        )
    );
