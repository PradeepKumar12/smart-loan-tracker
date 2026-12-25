# Phase 8: Annual Summary

## Before you start
- Phase 7 is complete.

## What this phase builds
- April to March financial year report.
- Loan and bank filters.

## Prompt (copy into Copilot Chat)
```text
PHASE 8
Implement the annual summary only.

Tasks:
1. Add GET /api/reports/annual?fy=2026&loanId=&bank=.
2. Show monthly loan and card payments, annual EMI due, paid and unpaid.
3. Group by obligation month, not Payment Date.
4. Show future months as scheduled, not unpaid, and untracked months as Not tracked.
5. Build the Annual Summary page with year, loan and bank filters.
6. Test financial year boundaries and loans starting or ending mid-year.

Then stop.
```

## How to check it yourself
- Entries for 31 March and 1 April should appear in the correct financial year.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 8 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
