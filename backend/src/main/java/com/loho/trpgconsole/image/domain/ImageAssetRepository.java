package com.loho.trpgconsole.image.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageAssetRepository extends JpaRepository<ImageAsset, UUID> {

    List<ImageAsset> findByStatusAndCreatedAtBefore(ImageAssetStatus status, Instant cutoff);
}
