# Smart Loan & Credit Card Tracker

A single-user personal finance application for tracking loans, EMI payments, credit cards, card bills and Indian financial-year summaries. Google Sheets is the only data store.

## Stack

- Java 21
- Spring Boot 4.2.1
- Maven Wrapper
- Spring Security
- Google Sheets API v4 and Google Auth
- React 19
- Vite
- React Router
- Axios
- Material UI
- Recharts
- Vitest and React Testing Library

## Architecture

```text
React -> REST API -> Controller -> Service -> Repository -> Google Sheets API
```

Google credentials and Sheets access exist only in the Spring backend. React never calls Google Sheets or receives credentials.

```text
backend/
  src/main/java/com/loantracker/
    controller/
    service/
    repository/
    model/
    dto/
    config/
    exception/
  src/main/resources/application.properties
  src/test/

frontend/
  src/
    components/
    pages/
    services/
    App.jsx
    main.jsx
```

## Prerequisites

- JDK 21
- Maven 3.9+ or the included Maven Wrapper
- Node.js 24 LTS or a compatible current LTS
- npm
- A Google Cloud project
- A Google service account
- A spreadsheet explicitly shared with the service account
- Git and VS Code for development

Verify local tools:

```powershell
java -version
node -v
npm.cmd -v
git --version
```

## Google Cloud setup

1. Create or select a Google Cloud project.
2. Enable the Google Sheets API.
3. Create a service account.
4. Create a JSON key for the service account.
5. Store the JSON key outside the repository.
6. Create a spreadsheet for application data.
7. Share the spreadsheet with the service account email and grant Editor access.
8. Copy the spreadsheet ID from the URL.
9. Optionally create a separate test spreadsheet for opt-in integration tests.

Never commit the JSON key or place it in `.env`. The application reads it from `GOOGLE_APPLICATION_CREDENTIALS`.

## Spreadsheet schema

The application uses exactly these tabs and headers:

```text
Loans: Loan ID | Loan Name | Bank | Total Amount | Monthly EMI | Start Date | End Date | Interest Rate | Loan Type | Status
Payments: Payment ID | Loan ID | Month | EMI Due | Amount Paid | Status | Payment Date | Notes
Cards: Card ID | Card Name | Bank | Credit Limit | Statement Date | Due Date
Card Payments: Payment ID | Card ID | Month | Bill Amount | Amount Paid | Status | Payment Date | Notes
```

Missing tabs or completely empty header rows may be created. An existing mismatched header row stops initialization and causes no sheet changes. Data is written with `RAW`.

## Environment variables

| Variable | Required | Purpose |
|---|---:|---|
| `GOOGLE_SHEET_ID` | Yes for Sheets | Production or personal spreadsheet ID |
| `GOOGLE_APPLICATION_CREDENTIALS` | Yes for Sheets | Absolute path to service-account JSON outside the repository |
| `GOOGLE_TEST_SHEET_ID` | Opt-in only | Separate spreadsheet for live integration tests |
| `APP_CORS_ALLOWED_ORIGINS` | Recommended | Comma/list-style origins read by Spring, default `http://localhost:5173` |
| `APP_TRACKING_START_MONTH` | Recommended | First tracked month in `YYYY-MM`; omitted months use loan Start Date |
| `APP_USERNAME` | Yes for security | Single local application username |
| `APP_PASSWORD_HASH` | Yes for security | BCrypt hash, never the plain password |
| `APP_SESSION_COOKIE_SECURE` | Recommended | `true` for HTTPS deployment, `false` for local HTTP |
| `VITE_API_BASE_URL` | Recommended | Backend URL, default `http://localhost:8080` |

Spring Boot does not load `.env` files itself. Set variables in the shell or IDE run configuration.

### Windows PowerShell

```powershell
$env:GOOGLE_SHEET_ID="your-spreadsheet-id"
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\secure\location\service-account.json"
$env:APP_CORS_ALLOWED_ORIGINS="http://localhost:5173"
$env:APP_TRACKING_START_MONTH="2026-04"
$env:APP_USERNAME="admin"
$env:APP_PASSWORD_HASH="<bcrypt hash>"
$env:APP_SESSION_COOKIE_SECURE="false"
$env:VITE_API_BASE_URL="http://localhost:8080"
```

### Windows Command Prompt

```bat
set GOOGLE_SHEET_ID=your-spreadsheet-id
set GOOGLE_APPLICATION_CREDENTIALS=C:\secure\location\service-account.json
set APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
set APP_TRACKING_START_MONTH=2026-04
set APP_USERNAME=admin
set APP_PASSWORD_HASH=<bcrypt hash>
set APP_SESSION_COOKIE_SECURE=false
set VITE_API_BASE_URL=http://localhost:8080
```

### macOS/Linux

```bash
export GOOGLE_SHEET_ID="your-spreadsheet-id"
export GOOGLE_APPLICATION_CREDENTIALS="/secure/location/service-account.json"
export APP_CORS_ALLOWED_ORIGINS="http://localhost:5173"
export APP_TRACKING_START_MONTH="2026-04"
export APP_USERNAME="admin"
export APP_PASSWORD_HASH="<bcrypt hash>"
export APP_SESSION_COOKIE_SECURE="false"
export VITE_API_BASE_URL="http://localhost:8080"
```

Generate a BCrypt hash locally without sending the plain password to chat or source control:

```powershell
python -m pip install --user bcrypt
python -c "import bcrypt,getpass; print(bcrypt.hashpw(getpass.getpass('Password: ').encode(), bcrypt.gensalt(rounds=12)).decode())"
```

Copy only the resulting hash into `APP_PASSWORD_HASH`.

## Local setup

From the repository root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend:

- Address: `127.0.0.1`
- Port: `8080`
- Health: `http://127.0.0.1:8080/api/health`

In another terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Frontend: `http://localhost:5173`

The first launch still requires valid `APP_USERNAME` and `APP_PASSWORD_HASH` in Phase 10. Sheets operations also require Google environment variables.

## Authentication

This is a single-user session application.

- Public: `/api/health`, `/api/auth/login`, `/api/auth/csrf`, `/api/auth/logout`
- Protected: all `/api/**` endpoints except the public endpoints
- Session cookie: `SMART_LOAN_SESSION`
- CSRF cookie: `XSRF-TOKEN`
- CSRF header: `X-XSRF-TOKEN`
- Axios uses credentials and the XSRF token header

For an API client, first call `GET /api/auth/csrf` and retain the `XSRF-TOKEN`
cookie. Send that cookie and either its value or the response's `csrfToken` value
in the `X-XSRF-TOKEN` header for login and other mutating requests. Retain the
session cookie after login for authenticated requests. Use the same hostname
for the CSRF request and subsequent requests.

After logout or session expiry, React redirects the expired session to login. Anonymous protected API requests return HTTP 401.

## REST API

| Area | Methods and paths |
|---|---|
| Health | `GET /api/health` |
| Auth | `GET /api/auth/csrf`, `GET /api/auth/me`, `POST /api/auth/login`, `POST /api/auth/logout` |
| Loans | `GET, POST /api/loans`; `GET, PUT, DELETE /api/loans/{id}` |
| EMI payments | `GET, POST /api/payments`; `GET, PUT, DELETE /api/payments/{id}` |
| Cards | `GET, POST /api/cards`; `GET, PUT, DELETE /api/cards/{id}` |
| Card payments | `GET, POST /api/card-payments`; `GET, PUT, DELETE /api/card-payments/{id}` |
| Dashboard | `GET /api/dashboard?month=YYYY-MM` |
| Annual report | `GET /api/reports/annual?fy=2026&loanId=&bank=` |

Loan filters: `search`, `bank`, `status`.

Payment filters: `loanId`, `month`.

Card-payment filters: `cardId`, `month`.

## Calculation rules

- Money is calculated as `BigDecimal` in Java and displayed using INR formatting in React.
- A scheduled EMI obligation exists for each month in the loan Start-to-End schedule.
- EMI Due is counted once per `(Loan ID, Month)`.
- Multiple transactions may exist in a month.
- Monthly status:
  - paid amount 0: `UNPAID`
  - paid amount below due: `PARTIAL`
  - paid amount equal to or above due: `PAID`
- Due 0 is `PAID`.
- Payment amounts cannot be negative or exceed remaining due.
- A positive payment requires a Payment Date. A zero payment has a blank Payment Date.
- The client generates and submits the Payment ID for duplicate protection.
- Card Bill Amount is counted once per `(Card ID, Month)`.
- Credit Limit is never debt.
- Card statements are entered as inclusive of carried-forward unpaid balance.
- Annual reports use the Indian financial year: 1 April to 31 March.
- `fy=2026` means FY 2026-27.
- Annual and dashboard calculations group by obligation month, not Payment Date.
- Outstanding loan principal is not derived from EMI payments and is shown as `Not Available`.
- Unpaid EMI is not remaining principal.

## Tests

Backend:

```powershell
cd backend
.\mvnw.cmd verify
```

Frontend:

```powershell
cd frontend
npm.cmd test -- --run
npm.cmd run build
```

Dependency audit:

```powershell
cd frontend
npm.cmd audit --omit=dev
```

Current local suite status:

- Backend: 41 tests, 40 passed, 1 live integration test skipped
- Frontend: 6 test files and 7 tests passed
- Frontend production build passed
- Production npm audit found 0 vulnerabilities

Live Google Sheets tests are opt-in. Set `GOOGLE_TEST_SHEET_ID` only for a separate approved test spreadsheet. The guard refuses it if it equals `GOOGLE_SHEET_ID`.

## Troubleshooting

### Maven cannot resolve Spring Boot or Google dependencies

- Run `.\mvnw.cmd -U verify`.
- Confirm internet access and Maven Central availability.
- Check that Java 21 is active.

### `APP_USERNAME` or `APP_PASSWORD_HASH` is missing

- Set both variables in the shell or IDE run configuration.
- Restart the backend after changing environment variables.
- Ensure `APP_PASSWORD_HASH` begins with `$2` and contains a BCrypt hash.

### Protected API returns 401

- Log in through the login page.
- Confirm `/api/auth/csrf` can be reached.
- Confirm browser cookies are accepted.
- Confirm `APP_CORS_ALLOWED_ORIGINS` includes `http://localhost:5173`.

### Protected API returns 403

- Reload or fetch a new CSRF token.
- Confirm mutating requests include `X-XSRF-TOKEN`.
- Confirm Axios is using credentials.

### Google credentials error

- Confirm `GOOGLE_APPLICATION_CREDENTIALS` is an absolute path outside the repository.
- Confirm the key file exists and is readable.
- Confirm `GOOGLE_SHEET_ID` is set.
- Confirm the spreadsheet is shared with the service account Editor email.
- Never place the JSON key or hash in the repository.

### Sheet header mismatch

- Restore exact tab names and exact header order.
- Do not silently edit or map a mismatched header.
- The application stops before any writes.

### Wrong date or month

- Use ISO dates `yyyy-MM-dd`.
- Use obligation months `yyyy-MM`.
- Verify Start Date and End Date boundaries.

### Form tests fail to find labels

- Use the browser-visible MUI labels.
- Ensure a test cleans up rendered components between cases.
- Keep test-only credentials separate from real credentials.

## Known limitations

- No live Google Sheets call was used during default testing.
- The live integration guard is opt-in and not a destructive live test.
- The UI was not visually checked in a hosted browser during automated validation.
- Charts, data views and mobile behavior should be manually reviewed in a browser.
- The service account key and spreadsheet credentials remain outside the repository.

## Deployment

Do not deploy with HTTP or without authentication.

Before deployment:

- Use HTTPS for frontend and backend.
- Set `APP_SESSION_COOKIE_SECURE=true`.
- Configure exact production CORS origins.
- Set `APP_USERNAME` and `APP_PASSWORD_HASH` as secure environment variables or a secret manager.
- Set `GOOGLE_SHEET_ID` and `GOOGLE_APPLICATION_CREDENTIALS`.
- Store the service-account JSON outside the application source and restrict file permissions.
- Use HTTPS and persistent session storage appropriate for the deployment platform.
- Restrict backend binding and access to authenticated traffic.
- Back up the spreadsheet through approved Google-owned mechanisms.

Build artifacts:

```powershell
cd backend
.\mvnw.cmd package

cd ../frontend
npm.cmd run build
```

The backend artifact is under `backend/target/`. The frontend static output is under `frontend/dist/`.

## Security review

- No credentials or plaintext password are documented or committed.
- `.env` and credential JSON patterns are ignored.
- BCrypt password hashes are environment configuration only.
- Protected APIs reject anonymous sessions.
- Mutating API requests require CSRF.
- The backend provides secure response headers.
- Application logs must not print credentials or raw Google API errors.
- Dependency and secret scans should be repeated before release.

## Repository

GitHub: https://github.com/PradeepKumar12/smart-loan-tracker

The application workflow uses the `development` branch. Commits and pushes are manual in the documented project workflow.
