package com.loho.trpgconsole.talent.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "talent_granted_ex_powers")
public class TalentGrantedExPower {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_talent_id", nullable = false)
    private Talent sourceTalent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ex_power_talent_id", nullable = false)
    private Talent exPower;

    @Column(nullable = false)
    private int displayOrder;

    protected TalentGrantedExPower() {
    }

    public TalentGrantedExPower(Talent sourceTalent, Talent exPower, int displayOrder) {
        this.id = UUID.randomUUID();
        this.sourceTalent = sourceTalent;
        this.exPower = exPower;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }

    public Talent getExPower() {
        return exPower;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    void changeDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
