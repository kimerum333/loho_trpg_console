package com.loho.trpgconsole.character.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreedRepository extends JpaRepository<Creed, UUID> {

    @EntityGraph(attributePaths = "creedTag")
    List<Creed> findAllByActiveTrueOrderByDisplayOrderAsc();

    @EntityGraph(attributePaths = "creedTag")
    Optional<Creed> findByCode(String code);
}

