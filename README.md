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
