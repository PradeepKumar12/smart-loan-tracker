# Phase 5: EMI Payments

## Before you start
- Phase 4 is complete.
- Set `APP_TRACKING_START_MONTH` to the first month you keep records for, for example 2026-04.

## What this phase builds
- Add, edit, delete and view EMI payment history.
- Several partial payments per month with correct PAID, PARTIAL and UNPAID status.
- EMI Payments page.

## Prompt (copy into Copilot Chat)
```text
PHASE 5
Implement EMI payments only.

Tasks:
1. Add GET, POST /api/payments and GET, PUT, DELETE /api/payments/{id}, with loanId and month filters.
2. Count EMI Due once per (Loan ID, Month) and support multiple transactions.
3. Calculate status and unpaid amount as defined in the agent, and update the stored status of all rows of the pair.
4. Reject negative amounts, overpayment, unknown loans and months outside the schedule.
5. Use the client-generated Payment ID to stop duplicate submissions.
6. Treat months before APP_TRACKING_START_MONTH without rows as Not tracked.
7. Build the EMI Payments page and show history on Loan Details.

Test this example: EMI 10000, pay 4000 then 6000, resend the last request, then try one more rupee.
Then stop.
```

## How to check it yourself
- On a loan with an EMI of 10000, pay 4000 (PARTIAL), then 6000 (PAID).
- Any further payment for that month should be rejected.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 5 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
