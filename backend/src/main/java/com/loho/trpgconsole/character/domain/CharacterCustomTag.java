package com.loho.trpgconsole.character.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "character_custom_tags")
public class CharacterCustomTag {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private PlayerCharacter character;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(nullable = false)
    private int displayOrder;

    protected CharacterCustomTag() {
    }

    CharacterCustomTag(PlayerCharacter character, String name, int displayOrder) {
        this.id = UUID.randomUUID();
        this.character = character;
        this.name = name;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }

    public PlayerCharacter getCharacter() {
        return character;
    }

    public String getName() {
        return name;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
