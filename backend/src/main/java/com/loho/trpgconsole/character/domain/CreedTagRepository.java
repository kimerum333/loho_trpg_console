package com.loho.trpgconsole.character.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CreedTagRepository extends JpaRepository<CreedTag, UUID> {

    List<CreedTag> findAllByActiveTrueOrderByDisplayOrderAsc();

    Optional<CreedTag> findByCode(String code);
}

