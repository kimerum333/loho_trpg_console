package com.loho.trpgconsole.item.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PrefixEffectSubmissionRepository extends JpaRepository<PrefixEffectSubmission, UUID> {

    @Query("""
            select s from PrefixEffectSubmission s
            join fetch s.submittedBy
            left join fetch s.reviewedBy
            where s.id = :id
            """)
    Optional<PrefixEffectSubmission> findDetailedById(UUID id);

    @Query("""
            select s from PrefixEffectSubmission s
            join fetch s.submittedBy
            left join fetch s.reviewedBy
            where s.submittedBy.id = :memberId
            order by s.createdAt desc
            """)
    List<PrefixEffectSubmission> findDetailedBySubmitter(UUID memberId);

    @Query("""
            select s from PrefixEffectSubmission s
            join fetch s.submittedBy
            left join fetch s.reviewedBy
            order by s.createdAt desc
            """)
    List<PrefixEffectSubmission> findAllDetailed();
}
