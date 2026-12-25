# Phase 3: Sheet Structure

## Before you start
- Phase 2 is complete and the test spreadsheet is ready.

## What this phase builds
- Four tabs (Loans, Payments, Cards, Card Payments) with exact columns.
- Data validation and protection against formula injection.

## Prompt (copy into Copilot Chat)
```text
PHASE 3
Implement the spreadsheet schema only.

Tasks:
1. Implement the four tabs with the exact column names and order in the agent.
2. Create a tab or header row only when it is missing or completely empty.
3. If headers do not match, stop with a clear error and change nothing.
4. Create models, DTOs and row mappers. Use BigDecimal, ISO dates, YYYY-MM months and UUID IDs.
5. Validate mandatory fields, numbers, dates and references.
6. Report malformed rows with tab and row number.
7. Test empty, matching and mismatched sheets, malformed rows and formula-like input.

Never create sample records. Then stop.
```

## How to check it yourself
- Check the tabs and header order in the test spreadsheet.
- Change one header on purpose. The app should show an error and leave the data unchanged.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 3 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
