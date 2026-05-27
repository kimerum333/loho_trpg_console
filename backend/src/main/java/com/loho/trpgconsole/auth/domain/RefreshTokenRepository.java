package com.loho.trpgconsole.auth.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByFamilyIdAndStatus(UUID familyId, RefreshTokenStatus status);

    List<RefreshToken> findAllByMemberIdAndStatus(UUID memberId, RefreshTokenStatus status);

    @Modifying(clearAutomatically = true)
    @Query("""
            update RefreshToken refreshToken
               set refreshToken.status = :revokedStatus,
                   refreshToken.usedAt = :usedAt
             where refreshToken.familyId = :familyId
               and refreshToken.status = :activeStatus
            """)
    int revokeActiveFamily(
            @Param("familyId") UUID familyId,
            @Param("activeStatus") RefreshTokenStatus activeStatus,
            @Param("revokedStatus") RefreshTokenStatus revokedStatus,
            @Param("usedAt") java.time.Instant usedAt
    );
}
