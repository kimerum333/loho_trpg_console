package com.loho.trpgconsole.talent.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TalentRepository extends JpaRepository<Talent, UUID> {

    @EntityGraph(attributePaths = {
            "props",
            "props.propMaster",
            "tags",
            "acquisitionRestrictions",
            "grantedExPowers",
            "grantedExPowers.exPower"
    })
    @Query("""
            select distinct t
            from Talent t
            where t.entryType = :entryType
              and t.active = true
            order by t.displayOrder asc, t.name asc
            """)
    List<Talent> findActiveDetailedByEntryType(@Param("entryType") TalentEntryType entryType);

    @EntityGraph(attributePaths = {
            "props",
            "props.propMaster",
            "tags",
            "acquisitionRestrictions",
            "grantedExPowers",
            "grantedExPowers.exPower"
    })
    @Query("select t from Talent t where t.id = :id")
    Optional<Talent> findDetailedById(@Param("id") UUID id);

    Optional<Talent> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
}
