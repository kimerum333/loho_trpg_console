package com.loho.trpgconsole.item.presentation;

import com.loho.trpgconsole.item.importer.ItemCsvParser.ParsedItemCsv;

public record ItemImportPreviewResponse(
        int sourceFiles,
        int csvRecords,
        int emptyRows,
        int sectionRows,
        int skippedRows,
        int itemRows,
        int prefixRows,
        int relatedPowerRows,
        int shiftedRows,
        int issueCount,
        String reportMarkdown
) {

    public static ItemImportPreviewResponse from(ParsedItemCsv parsed) {
        return new ItemImportPreviewResponse(
                parsed.sourceFiles().size(),
                parsed.csvRecords(),
                parsed.emptyRows(),
                parsed.sectionRows(),
                parsed.skippedRows(),
                parsed.itemRows(),
                parsed.prefixRows(),
                parsed.relatedPowerRows(),
                parsed.shiftedRows(),
                parsed.issues().size(),
                parsed.reportMarkdown()
        );
    }
}
