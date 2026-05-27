package com.loho.trpgconsole.character.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RaceRepository extends JpaRepository<Race, UUID> {

    List<Race> findAllByActiveTrueOrderByDisplayOrderAsc();

    Optional<Race> findByCode(String code);
}

