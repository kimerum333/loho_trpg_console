package com.loho.trpgconsole.image.application;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.loho.trpgconsole.common.exception.BusinessRuleViolationException;
import com.loho.trpgconsole.common.exception.ForbiddenException;
import com.loho.trpgconsole.common.exception.NotFoundException;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.image.config.ImageStorageProperties;
import com.loho.trpgconsole.image.domain.ImageAsset;
import com.loho.trpgconsole.image.domain.ImageAssetRepository;
import com.loho.trpgconsole.image.domain.ImageAssetStatus;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberStatus;

@Service
public class ImageAssetService {

    private static final Map<String, String> ALLOWED_CONTENT_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif"
    );

    private final ImageAssetRepository imageAssetRepository;
    private final MemberRepository memberRepository;
    private final ImageStorageProperties properties;

    public ImageAssetService(
            ImageAssetRepository imageAssetRepository,
            MemberRepository memberRepository,
            ImageStorageProperties properties
    ) {
        this.imageAssetRepository = imageAssetRepository;
        this.memberRepository = memberRepository;
        this.properties = properties;
    }

    @Transactional
    public ImageAsset upload(UUID uploaderId, MultipartFile file) {
        Member uploader = getActiveMember(uploaderId);
        validateFile(file);

        UUID imageId = UUID.randomUUID();
        String contentType = normalizeContentType(file.getContentType());
        String storedFilename = imageId + ALLOWED_CONTENT_TYPES.get(contentType);
        Path target = storageRoot().resolve(storedFilename).normalize();

        try {
            Files.createDirectories(storageRoot());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("failed to store image file", exception);
        }

        ImageAsset image = ImageAsset.createOrphan(
                imageId,
                uploader,
                cleanOriginalFilename(file.getOriginalFilename()),
                storedFilename,
                contentType,
                file.getSize()
        );

        return imageAssetRepository.save(image);
    }

    @Transactional
    public ImageAsset connect(UUID imageId, UUID requesterId) {
        ImageAsset image = imageAssetRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("image not found"));
        if (!image.getUploader().getId().equals(requesterId)) {
            throw new ForbiddenException("image is owned by another member");
        }
        image.connect();
        return image;
    }

    @Transactional
    public void disconnect(ImageAsset image, UUID requesterId) {
        if (image == null) {
            return;
        }
        if (!image.getUploader().getId().equals(requesterId)) {
            throw new ForbiddenException("image is owned by another member");
        }
        image.disconnect();
    }

    @Transactional
    public void disconnect(ImageAsset image) {
        if (image == null) {
            return;
        }
        image.disconnect();
    }

    @Transactional(readOnly = true)
    public ImageFile load(UUID imageId) {
        ImageAsset image = imageAssetRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("image not found"));
        Path file = storageRoot().resolve(image.getStoredFilename()).normalize();
        try {
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new NotFoundException("image file not found");
            }
            return new ImageFile(image, resource);
        } catch (MalformedURLException exception) {
            throw new NotFoundException("image file not found");
        }
    }

    @Transactional
    public int deleteExpiredOrphans(Instant now) {
        Instant cutoff = now.minus(properties.orphanTtl());
        List<ImageAsset> expiredImages = imageAssetRepository.findByStatusAndCreatedAtBefore(ImageAssetStatus.ORPHAN, cutoff);
        for (ImageAsset image : expiredImages) {
            deletePhysicalFile(image);
            imageAssetRepository.delete(image);
        }
        return expiredImages.size();
    }

    public String publicUrl(ImageAsset image) {
        return "/api/images/" + image.getId() + "/content";
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleViolationException("image file is required");
        }
        if (file.getSize() > properties.maxImageBytes()) {
            throw new BusinessRuleViolationException("image file is too large");
        }

        String contentType = normalizeContentType(file.getContentType());
        if (!ALLOWED_CONTENT_TYPES.containsKey(contentType)) {
            throw new BusinessRuleViolationException("only jpeg, png, webp, and gif images are allowed");
        }
    }

    private String normalizeContentType(String contentType) {
        return contentType == null ? "" : contentType.toLowerCase(Locale.ROOT).trim();
    }

    private String cleanOriginalFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "image";
        }
        return Path.of(originalFilename).getFileName().toString();
    }

    private Member getActiveMember(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new UnauthorizedException("member not found"));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        return member;
    }

    private Path storageRoot() {
        return properties.imageDirectory().toAbsolutePath().normalize();
    }

    private void deletePhysicalFile(ImageAsset image) {
        try {
            Files.deleteIfExists(storageRoot().resolve(image.getStoredFilename()).normalize());
        } catch (IOException exception) {
            throw new IllegalStateException("failed to delete orphan image file", exception);
        }
    }

    public record ImageFile(ImageAsset image, Resource resource) {
    }
}
