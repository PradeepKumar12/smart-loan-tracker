# Phase 1: Project Setup

## Before you start
- Install JDK 21, Node.js (current LTS), Git and VS Code with GitHub Copilot.
- Confirm with `java -version`, `node -v` and `git --version`.

## What this phase builds
- Basic structure of the Spring Boot backend and React (Vite) frontend.
- An empty app with sidebar navigation, and a backend health check.
- No spreadsheet connection yet.

## Prompt (copy into Copilot Chat)
```text
START PROJECT
Perform Phase 1 only.

Tasks:
1. Inspect the repository. If Git or the development branch is missing, ask me before creating it.
2. Create the backend (Java 21, Spring Boot 4.2.x, Maven wrapper) with the package structure from the agent.
3. Create the React + Vite frontend with React Router, Axios, Material UI and Recharts.
4. Add the Material UI theme and responsive app shell with sidebar, mobile drawer and placeholder pages.
5. Add GET /api/health and bind the backend to 127.0.0.1.
6. Configure CORS from APP_CORS_ALLOWED_ORIGINS and the API URL from VITE_API_BASE_URL.
7. Create .gitignore, .env.example and README.
8. Add first backend and frontend tests.

Done when: backend tests, frontend tests and the frontend build pass.
Do not connect to any spreadsheet. Give me the run commands, then stop.
```

## How to check it yourself
- Start the backend and open `http://localhost:8080/api/health`.
- Start the frontend, open `http://localhost:5173` and check the menu and mobile view.

## Commit when everything works
```text
Show me git status and a diff summary. Then commit Phase 1 on its feature branch. Do not push or merge.
```
After committing, if you are satisfied:
```text
Merge this feature branch into development. Do not push.
```
