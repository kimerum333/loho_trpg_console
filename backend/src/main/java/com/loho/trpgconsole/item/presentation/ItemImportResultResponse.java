package com.loho.trpgconsole.item.presentation;

import com.loho.trpgconsole.item.importer.ItemCsvParser.ParsedItemCsv;

public record ItemImportResultResponse(
        int sourceFiles,
        int csvRecords,
        int itemRows,
        int prefixRows,
        int relatedPowerRows,
        int shiftedRows,
        int issueCount,
        int createdItems,
        int updatedItems,
        int createdPrefixEffects,
        int updatedPrefixEffects,
        String reportMarkdown
) {

    public static ItemImportResultResponse from(
            ParsedItemCsv parsed,
            int createdItems,
            int updatedItems,
            int createdPrefixEffects,
            int updatedPrefixEffects
    ) {
        return new ItemImportResultResponse(
                parsed.sourceFiles().size(),
                parsed.csvRecords(),
                parsed.itemRows(),
                parsed.prefixRows(),
                parsed.relatedPowerRows(),
                parsed.shiftedRows(),
                parsed.issues().size(),
                createdItems,
                updatedItems,
                createdPrefixEffects,
                updatedPrefixEffects,
                parsed.reportMarkdown()
        );
    }
}
