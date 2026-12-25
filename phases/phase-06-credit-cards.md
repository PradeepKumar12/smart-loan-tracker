# Phase 6: Credit Cards

## Before you start
- Phase 5 is complete.

## What this phase builds
- Add, edit and delete credit cards.
- Monthly bills, partial payments and outstanding amounts.
- Credit Cards and Card Payments pages.

## Prompt (copy into Copilot Chat)
```text
PHASE 6
Implement credit card management only.

Tasks:
1. Add CRUD APIs for /api/cards and /api/card-payments.
2. Treat Statement Date and Due Date as day of month (1-31), including short months and next-month due dates.
3. Count Bill Amount once per (Card ID, Month) and support partial payments.
4. Reject negative values, overpayment, duplicates and unknown cards.
5. Reject full card numbers. Never store CVV, PIN or OTP.
6. Block deleting a card that has payments (409). Never treat credit limit as debt.
7. Build the Credit Cards and Card Payments pages with tests.

Then stop.
```

## How to check it yourself
- Add a test card and bill, then pay it in two parts. The bill should be counted once.
- Entering a full card number in Notes should be rejected.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 6 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
