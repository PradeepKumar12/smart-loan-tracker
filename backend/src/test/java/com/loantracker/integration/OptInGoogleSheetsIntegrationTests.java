package com.loantracker.integration;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

class OptInGoogleSheetsIntegrationTests {

    @Test
    void liveTestSpreadsheetIsSeparateAndEnabled() {
        String testSheetId = System.getenv("GOOGLE_TEST_SHEET_ID");
        String productionSheetId = System.getenv("GOOGLE_SHEET_ID");

        assumeTrue(testSheetId != null && !testSheetId.isBlank(),
                "Live integration test is disabled; GOOGLE_TEST_SHEET_ID is not set.");
        assumeTrue(productionSheetId == null
                        || productionSheetId.isBlank()
                        || !testSheetId.equals(productionSheetId),
                "Live integration test refused: GOOGLE_TEST_SHEET_ID matches GOOGLE_SHEET_ID.");
    }
}
