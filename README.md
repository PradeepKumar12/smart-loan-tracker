# Smart Loan & Credit Card Tracker

Phase 1 provides the local Spring Boot backend, React/Vite frontend, app shell and health endpoint. It does not connect to Google Sheets or store financial records.

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 24 LTS or compatible current LTS
- npm 10+

## Project structure

```text
backend/
  src/main/java/com/loantracker/
  src/main/resources/
  src/test/java/com/loantracker/
frontend/
  src/
  package.json
```

## Windows environment variables

PowerShell:

```powershell
$env:APP_CORS_ALLOWED_ORIGINS="http://localhost:5173"
$env:VITE_API_BASE_URL="http://localhost:8080"
```

Command Prompt:

```bat
set APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
set VITE_API_BASE_URL=http://localhost:8080
```

macOS/Linux:

```bash
export APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
export VITE_API_BASE_URL=http://localhost:8080
```

Spring Boot does not load `.env` files itself. Copy `.env.example` for documentation, but set variables in the shell or IDE run configuration.

## Google Sheets integration

Phase 2 is implemented but makes no live Google API call during tests or normal health startup.

Set these variables before using the Sheets integration:

```powershell
$env:GOOGLE_SHEET_ID="your-spreadsheet-id"
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\secure\location\service-account.json"
```

macOS/Linux:

```bash
export GOOGLE_SHEET_ID="your-spreadsheet-id"
export GOOGLE_APPLICATION_CREDENTIALS="/secure/location/service-account.json"
```

- Keep the service-account JSON outside the repository.
- Share the spreadsheet with the service account email and grant Editor access.
- Never print or commit the key file.
- Live spreadsheet calls require separate approval.

## Spreadsheet schema

Phase 3 defines these tabs and exact header order:

- `Loans`: Loan ID, Loan Name, Bank, Total Amount, Monthly EMI, Start Date, End Date, Interest Rate, Loan Type, Status
- `Payments`: Payment ID, Loan ID, Month, EMI Due, Amount Paid, Status, Payment Date, Notes
- `Cards`: Card ID, Card Name, Bank, Credit Limit, Statement Date, Due Date
- `Card Payments`: Payment ID, Card ID, Month, Bill Amount, Amount Paid, Status, Payment Date, Notes

Schema initialization creates only missing tabs and missing/empty header rows. It does not create sample records. If an existing header differs, initialization stops before any write. Row mapping reports tab and row number for malformed rows, and text beginning with `=`, `+`, `-`, `@`, tab or carriage return is neutralized before spreadsheet export.

## Loan API

Phase 4 provides `GET`, `POST`, `PUT` and `DELETE` operations for `/api/loans` and `/api/loans/{id}`. The list endpoint supports `search`, `bank` and `status` filters. Loan validation requires positive total amount, non-negative EMI and interest, valid dates and status, confirmation for COMPLETED or PRECLOSED, and protection against deleting loans with payment records or changing schedules outside existing payment months.

## EMI payment API

Phase 5 provides `GET`, `POST`, `PUT` and `DELETE` operations for `/api/payments` and `/api/payments/{id}`. Payments are reconciled once per `(loanId, month)` obligation, with multiple partial transactions. Stored pair status is recalculated after each change. Negative values, overpayment and out-of-schedule months are rejected, and repeated Payment IDs with identical data are idempotent.

## Credit card API

Phase 6 provides `GET`, `POST`, `PUT` and `DELETE` operations for `/api/cards` and `/api/cards/{id}`, plus matching operations for `/api/card-payments`. Statement and Due Dates are day-of-month values from 1 to 31. Bill amounts are reconciled once per `(cardId, month)` and support partial payments. Full card numbers are rejected in card names and notes, while credit limit is not treated as debt.

## Dashboard

Phase 7 provides `GET /api/dashboard?month=YYYY-MM`. The dashboard reports all eight KPI values, four charts and four tables. The selected month defaults to the Asia/Kolkata current month. EMI and card calculated values are labeled in the UI. Outstanding principal is shown as Not Available. Card bills are entered as inclusive of carried-forward unpaid balance.

## Annual summary API

Phase 8 provides `GET /api/reports/annual?fy=2026&loanId=&bank=`. FY 2026 covers 1 April 2026 through 31 March 2027. The report groups loan and card activity by obligation month, shows future months as scheduled, and excludes pre-tracking unpaid obligations.

## UI polish

Phase 9 provides the Settings page, shared loading/error/empty components, responsive navigation, keyboard skip navigation and accessible page labels. Settings shows only connection status and non-secret preferences; credentials remain hidden.

## Authentication

Set `APP_USERNAME` and `APP_PASSWORD_HASH` in the backend environment. `APP_PASSWORD_HASH` must be a BCrypt hash, not the plain password. Generate the hash locally without sending the password to chat:

```powershell
python -m pip install --user bcrypt
python -c "import bcrypt,getpass; print(bcrypt.hashpw(getpass.getpass('Password: ').encode(), bcrypt.gensalt(rounds=12)).decode())"
```

Then set only the hash:

```powershell
$env:APP_USERNAME="admin"
$env:APP_PASSWORD_HASH="<bcrypt hash>"
$env:APP_SESSION_COOKIE_SECURE="false"
```

Protected `/api/**` endpoints require a session. The frontend sends cookies and the `X-XSRF-TOKEN` header through the local cross-origin setup. Use HTTPS and set `APP_SESSION_COOKIE_SECURE=true` for deployment.

## Testing

Run the complete local suites:

```powershell
cd backend
.\mvnw.cmd verify

cd ../frontend
npm.cmd test -- --run
npm.cmd run build
npm.cmd audit --omit=dev
```

Live Google Sheets integration tests are disabled by default. Set `GOOGLE_TEST_SHEET_ID` only for an explicitly approved separate test spreadsheet. The test guard refuses to run if `GOOGLE_TEST_SHEET_ID` equals `GOOGLE_SHEET_ID`, and it performs no live call unless the integration test is explicitly implemented and approved.

## Run the backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend: `http://localhost:8080`
Health check: `http://localhost:8080/api/health`

## Run the frontend

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Frontend: `http://localhost:5173`

## Test and build

Backend:

```powershell
cd backend
.\mvnw.cmd verify
```

Frontend test and build:

```powershell
cd frontend
npm.cmd test -- --run
npm.cmd run build
```
