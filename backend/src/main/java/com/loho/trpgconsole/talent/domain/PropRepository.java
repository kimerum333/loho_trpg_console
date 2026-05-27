package com.loho.trpgconsole.talent.domain;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PropRepository extends JpaRepository<Prop, UUID> {

    Optional<Prop> findByCode(String code);
}
