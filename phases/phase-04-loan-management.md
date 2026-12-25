# Phase 4: Loan Management

## Before you start
- Phase 3 is complete.

## What this phase builds
- Add, view, edit, delete, search and filter loans.
- Loans, Add Loan and Loan Details pages.

## Prompt (copy into Copilot Chat)
```text
PHASE 4
Implement loan management only.

Tasks:
1. Add GET, POST /api/loans and GET, PUT, DELETE /api/loans/{id}, with search, bank and status filters.
2. Apply all loan rules: positive total amount, non-negative EMI and interest, valid dates, valid status.
3. Block deleting a loan that has payments (409).
4. Block date changes that leave a payment month outside the schedule (409).
5. Require End Date confirmation when marking PRECLOSED or COMPLETED.
6. Build the Loans, Add Loan and Loan Details pages with validation, confirmation dialogs, notifications, loading, error and empty states.
7. Add backend and frontend tests.

Then stop.
```

## How to check it yourself
- Add, edit and delete a test loan.
- A negative amount, or an End Date before the Start Date, should be rejected.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 4 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
