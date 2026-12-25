# Phase 11: Testing

## Before you start
- Phase 10 is complete.
- Live tests need a separate test spreadsheet and `GOOGLE_TEST_SHEET_ID`.

## What this phase builds
- Missing tests added and the full suite run.

## Prompt (copy into Copilot Chat)
```text
PHASE 11
Complete the testing only.

Tasks:
1. Fill gaps in LoanServiceTest, PaymentServiceTest, CardServiceTest, DashboardServiceTest and GoogleSheetsServiceTest.
2. Cover frontend rendering, form validation, API errors and empty states.
3. Cover partial payments, duplicates, invalid references, empty sheets, API failures and money calculations.
4. Add opt-in integration tests that refuse to run against GOOGLE_SHEET_ID.
5. Run the full suite and report real results.

Do not run live or destructive tests without my approval. Then stop.
```

## How to check it yourself
- The report should show actual pass and fail counts.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 11 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
