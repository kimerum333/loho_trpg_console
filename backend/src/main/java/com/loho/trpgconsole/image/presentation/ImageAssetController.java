package com.loho.trpgconsole.image.presentation;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.loho.trpgconsole.image.application.ImageAssetService;
import com.loho.trpgconsole.image.application.ImageAssetService.ImageFile;
import com.loho.trpgconsole.image.domain.ImageAsset;

@RestController
@RequestMapping("/api/images")
public class ImageAssetController {

    private final ImageAssetService imageAssetService;

    public ImageAssetController(ImageAssetService imageAssetService) {
        this.imageAssetService = imageAssetService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImageAssetResponse upload(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file") MultipartFile file
    ) {
        ImageAsset image = imageAssetService.upload(currentMemberId(jwt), file);
        return ImageAssetResponse.from(image, imageAssetService);
    }

    @GetMapping("/{imageId}/content")
    public ResponseEntity<Resource> content(@PathVariable UUID imageId) {
        ImageFile imageFile = imageAssetService.load(imageId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imageFile.image().getContentType()))
                .cacheControl(CacheControl.noCache())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(imageFile.resource());
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
