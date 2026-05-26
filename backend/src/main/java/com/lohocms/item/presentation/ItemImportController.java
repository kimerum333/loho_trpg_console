package com.lohocms.item.presentation;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.lohocms.item.importer.ItemCsvImportService;

@RestController
@RequestMapping("/api/admin/item-imports")
public class ItemImportController {

    private final ItemCsvImportService itemCsvImportService;

    public ItemImportController(ItemCsvImportService itemCsvImportService) {
        this.itemCsvImportService = itemCsvImportService;
    }

    @PostMapping(path = "/dry-run", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ItemImportPreviewResponse dryRun(@RequestPart("files") List<MultipartFile> files) {
        return itemCsvImportService.dryRun(files);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ItemImportResultResponse importCsvs(@RequestPart("files") List<MultipartFile> files) {
        return itemCsvImportService.importCsvs(files);
    }
}
