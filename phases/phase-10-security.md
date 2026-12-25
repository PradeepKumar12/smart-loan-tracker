# Phase 10: Security

## Before you start
- Phase 9 is complete.
- Choose a username and a strong password. Do **not** type the password in chat.

## What this phase builds
- Login, session, CSRF protection and safe error messages.

## Prompt (copy into Copilot Chat)
```text
PHASE 10
Implement security only.

Tasks:
1. Add Spring Security single-user login using APP_USERNAME and APP_PASSWORD_HASH (BCrypt).
2. Protect all APIs except login, the CSRF token and health.
3. Add session cookies and CSRF protection that work between the two local origins.
4. Add the login page, logout and expired-session handling.
5. Add secure headers and safe errors, and review logs for secrets and financial data.
6. Check dependencies, the repository and Git history for secrets.
7. Add security tests and document authentication and authorization.

Tell me how to generate the password hash without sharing the password. Then stop.
```

## How to check it yourself
- After logout, protected pages and APIs should not be accessible.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 10 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
