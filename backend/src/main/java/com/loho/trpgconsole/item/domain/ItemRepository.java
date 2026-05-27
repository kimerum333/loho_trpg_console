package com.loho.trpgconsole.item.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, UUID> {

    @EntityGraph(attributePaths = {
            "tags",
            "relatedPowers"
    })
    @Query("""
            select distinct i
            from Item i
            where i.active = true
            order by i.displayOrder asc, i.name asc
            """)
    List<Item> findActiveDetailed();

    @EntityGraph(attributePaths = {
            "tags",
            "relatedPowers"
    })
    @Query("select i from Item i where i.id = :id")
    Optional<Item> findDetailedById(@Param("id") UUID id);

    Optional<Item> findByCode(String code);
}
