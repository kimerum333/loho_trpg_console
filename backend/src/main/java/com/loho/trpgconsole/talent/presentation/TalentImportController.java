package com.loho.trpgconsole.talent.presentation;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.loho.trpgconsole.talent.importer.TalentCsvImportService;

@RestController
@RequestMapping("/api/admin/talent-imports")
public class TalentImportController {

    private final TalentCsvImportService talentCsvImportService;

    public TalentImportController(TalentCsvImportService talentCsvImportService) {
        this.talentCsvImportService = talentCsvImportService;
    }

    @PostMapping(path = "/dry-run", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TalentImportPreviewResponse dryRun(@RequestPart("file") MultipartFile file) {
        return talentCsvImportService.dryRun(file);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TalentImportResultResponse importCsv(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file") MultipartFile file
    ) {
        return talentCsvImportService.importCsv(currentMemberId(jwt), file);
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
