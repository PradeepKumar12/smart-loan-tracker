# Phase 2: Google Sheets Integration

## Before you start
- Create a Google Cloud project and enable the Google Sheets API.
- Create a service account and keep its JSON key **outside** the project folder.
- Create a **test** spreadsheet and give the service account email Editor access.

## What this phase builds
- The backend can read from and write to Google Sheets.
- Error, timeout and retry handling.

## Prompt (copy into Copilot Chat)
```text
PHASE 2
Implement Google Sheets integration only.

Tasks:
1. Create GoogleSheetsConfig, GoogleSheetsService and GoogleSheetsRepository.
2. Authenticate with the service account from GOOGLE_APPLICATION_CREDENTIALS and use GOOGLE_SHEET_ID.
3. Support read, append, update by ID and delete by ID. Write with valueInputOption=RAW.
4. Add connect and read timeouts, and bounded exponential backoff with jitter for transient errors only.
5. After an append or delete with an unknown outcome, verify by ID before retrying.
6. Validate configuration with clear errors that expose no secrets.
7. Write mocked tests for success, rate limit, timeout and unknown write outcome.

Tell me how to set the environment variables on my OS. Never print the key file. Ask before any live call. Then stop.
```

## How to check it yourself
- Set the environment variables and start the app.
- A wrong Sheet ID should give a clear error, and the key must not appear in logs.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 2 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
