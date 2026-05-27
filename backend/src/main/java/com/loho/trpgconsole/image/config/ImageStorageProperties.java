package com.loho.trpgconsole.image.config;

import java.nio.file.Path;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "loho.storage")
public record ImageStorageProperties(
        Path imageDirectory,
        long maxImageBytes,
        Duration orphanTtl
) {

    public ImageStorageProperties {
        if (imageDirectory == null) {
            imageDirectory = Path.of("./data/images");
        }
        if (maxImageBytes <= 0) {
            maxImageBytes = 5 * 1024 * 1024;
        }
        if (orphanTtl == null || orphanTtl.isNegative() || orphanTtl.isZero()) {
            orphanTtl = Duration.ofDays(1);
        }
    }
}
