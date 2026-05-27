package com.loho.trpgconsole.item.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PrefixEffectRepository extends JpaRepository<PrefixEffect, UUID> {

    @Query("""
            select p from PrefixEffect p
            left join fetch p.submittedBy
            left join fetch p.approvedBy
            where p.active = true
            order by p.displayOrder asc, p.name asc
            """)
    List<PrefixEffect> findActiveDetailed();

    List<PrefixEffect> findBySourceFileInAndActiveTrue(List<String> sourceFiles);

    Optional<PrefixEffect> findByCode(String code);

    boolean existsByNameIgnoreCase(String name);

    @Query("select coalesce(max(p.displayOrder), 0) from PrefixEffect p")
    int findMaxDisplayOrder();
}
