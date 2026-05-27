package com.loho.trpgconsole.character.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayerCharacterRepository extends JpaRepository<PlayerCharacter, UUID> {

    boolean existsByNicknameIgnoreCase(String nickname);

    boolean existsByNicknameIgnoreCaseAndIdNot(String nickname, UUID id);

    @EntityGraph(attributePaths = {
            "owner",
            "race",
            "characterClass",
            "subclass",
            "creed",
            "creed.creedTag",
            "approvedBy",
            "rejectedBy",
            "portraitImage",
            "customTags"
    })
    @Query("select c from PlayerCharacter c where c.id = :id")
    Optional<PlayerCharacter> findDetailedById(@Param("id") UUID id);

    @EntityGraph(attributePaths = {
            "owner",
            "race",
            "characterClass",
            "subclass",
            "creed",
            "creed.creedTag",
            "approvedBy",
            "rejectedBy",
            "portraitImage",
            "customTags"
    })
    @Query("""
            select distinct c
            from PlayerCharacter c
            where c.owner.id = :ownerId
            order by c.createdAt desc
            """)
    List<PlayerCharacter> findAllByOwnerIdOrderByCreatedAtDesc(@Param("ownerId") UUID ownerId);

    @EntityGraph(attributePaths = {
            "owner",
            "race",
            "characterClass",
            "subclass",
            "creed",
            "creed.creedTag",
            "portraitImage",
            "customTags"
    })
    @Query("""
            select distinct c
            from PlayerCharacter c
            where c.status = :status
            order by c.submittedAt asc
            """)
    List<PlayerCharacter> findAllByStatusOrderBySubmittedAtAsc(@Param("status") CharacterStatus status);

    @EntityGraph(attributePaths = {
            "owner",
            "portraitImage"
    })
    @Query("""
            select c
            from PlayerCharacter c
            where c.status = com.loho.trpgconsole.character.domain.CharacterStatus.DELETE_PENDING
              and c.deletionRequestedAt < :cutoff
            """)
    List<PlayerCharacter> findDeletionPendingBefore(@Param("cutoff") Instant cutoff);

    @Query("""
            select count(c)
            from PlayerCharacter c
            where c.owner.id = :ownerId
              and c.slotType = com.loho.trpgconsole.character.domain.CharacterSlotType.BASE
              and c.status <> com.loho.trpgconsole.character.domain.CharacterStatus.ARCHIVED
            """)
    long countActiveBaseSlots(@Param("ownerId") UUID ownerId);
}
