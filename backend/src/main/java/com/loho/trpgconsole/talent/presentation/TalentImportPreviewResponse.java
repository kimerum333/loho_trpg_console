package com.loho.trpgconsole.talent.presentation;

import com.loho.trpgconsole.talent.importer.TalentCsvDryRunReporter.DryRunResult;

public record TalentImportPreviewResponse(
        int csvRecords,
        int emptyRows,
        int sectionRows,
        int talentRows,
        int exPowerRows,
        int propRows,
        int issueCount,
        int propRelationRows,
        int exPowerRelationRows,
        String reportMarkdown
) {

    public static TalentImportPreviewResponse from(DryRunResult result) {
        return new TalentImportPreviewResponse(
                result.csvRecords(),
                result.emptyRows(),
                result.sectionRows(),
                result.talentRows(),
                result.exPowerRows(),
                result.propRows(),
                result.issueCount(),
                result.propRelationRows(),
                result.exPowerRelationRows(),
                result.reportMarkdown()
        );
    }
}
