START PROJECT
Perform Phase 1 only.

Tasks:

1. Inspect the repository and verify that the current Git branch is development.
   If the current branch is not development, stop and ask me to switch manually.
   Never create or switch Git branches.

2. Create the backend (Java 21, Spring Boot 4.2.x, Maven wrapper)
   with the package structure from the agent.

3. Create the React + Vite frontend with React Router, Axios,
   Material UI and Recharts.

4. Add the Material UI theme and responsive app shell with
   sidebar, mobile drawer and placeholder pages.

5. Add GET /api/health and bind the backend to 127.0.0.1.

6. Configure CORS from APP_CORS_ALLOWED_ORIGINS and
   the API URL from VITE_API_BASE_URL.

7. Create .gitignore, .env.example and README.

8. Add first backend and frontend tests.

Done when:
- Backend tests pass.
- Frontend tests pass.
- Frontend build passes.

Do not connect to any spreadsheet.

After completing Phase 1:
- Verify the current Git branch is development.
- Show Git status and diff summary.
- Suggest a professional Git commit message.
- Provide backend and frontend run commands.
- Do not execute git add, git commit, git push or git merge.
- Do not create or switch branches.
- Do not create pull requests.
- Stop and wait for my next instruction.