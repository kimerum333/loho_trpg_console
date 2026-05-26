package com.lohocms.item.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PrefixEffectRepository extends JpaRepository<PrefixEffect, UUID> {

    List<PrefixEffect> findByActiveTrueOrderByDisplayOrderAscNameAsc();

    List<PrefixEffect> findBySourceFileInAndActiveTrue(List<String> sourceFiles);

    Optional<PrefixEffect> findByCode(String code);
}
