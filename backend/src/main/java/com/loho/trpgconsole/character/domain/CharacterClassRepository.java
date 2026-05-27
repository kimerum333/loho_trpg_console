package com.loho.trpgconsole.character.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CharacterClassRepository extends JpaRepository<CharacterClass, UUID> {

    List<CharacterClass> findAllByActiveTrueOrderByDisplayOrderAsc();

    Optional<CharacterClass> findByCode(String code);
}

