package com.loho.trpgconsole.talent.presentation;

import com.loho.trpgconsole.talent.importer.TalentCsvDryRunReporter.DryRunResult;

public record TalentImportResultResponse(
        int csvRecords,
        int talentRows,
        int exPowerRows,
        int propRows,
        int issueCount,
        int createdTalents,
        int updatedTalents,
        int createdProps,
        int updatedProps,
        int propRelationRows,
        int grantedExPowerLinks,
        String reportMarkdown
) {

    public static TalentImportResultResponse from(
            DryRunResult dryRun,
            int createdTalents,
            int updatedTalents,
            int createdProps,
            int updatedProps,
            int propRelationRows,
            int grantedExPowerLinks
    ) {
        return new TalentImportResultResponse(
                dryRun.csvRecords(),
                dryRun.talentRows(),
                dryRun.exPowerRows(),
                dryRun.propRows(),
                dryRun.issueCount(),
                createdTalents,
                updatedTalents,
                createdProps,
                updatedProps,
                propRelationRows,
                grantedExPowerLinks,
                dryRun.reportMarkdown()
        );
    }
}
