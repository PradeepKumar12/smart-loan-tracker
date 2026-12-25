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
