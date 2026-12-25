# Phase 7: Dashboard

## Before you start
- Phase 6 is complete.
- Find out whether your card bill includes the previous unpaid balance. The agent will ask.

## What this phase builds
- 8 KPI cards, 4 charts and 4 tables.
- Refresh button and INR formatting.

## Prompt (copy into Copilot Chat)
```text
PHASE 7
Implement the dashboard only.

First ask me whether my card bill includes the previous unpaid balance, and wait for my answer.

Tasks:
1. Add GET /api/dashboard?month=YYYY-MM with every KPI exactly as defined in the agent.
2. Build the KPI cards, month selector, four charts and four tables.
3. Add refresh, automatic refresh after changes, loading, error and empty states, and INR formatting.
4. Show Not Available for outstanding principal. Label calculated values.
5. Write calculation tests with partial payments, untracked months and empty sheets.

Then stop.
```

## How to check it yourself
- Total 2 or 3 entries by hand and compare with the dashboard.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 7 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
