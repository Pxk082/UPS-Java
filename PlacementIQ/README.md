# PlacementIQ

PlacementIQ compares a student's resume with a job description. It scores placement readiness out of 100,
lists matched and missing skills, and suggests what to learn next. Every analysis is saved in MySQL.

## Architecture

```
PlacementIQ/
  frontend/   React + Vite (UI only, talks to the backend over HTTP)
  backend/    Spring Boot 3 (all business logic, validation, scoring, database)
```

The two apps run separately and only share the REST API.

**Backend layers** (`com.placementiq`): `controller` (HTTP) → `service` (logic) → `repository` (database) → `entity`.
`dto` holds request and response objects, `exception` has the global error handler, `config` has CORS.

**Frontend layers:** `pages` (screens), `components` (reusable UI), `services` (Axios calls and display helpers).
There is no scoring or validation logic in React.

### Skill analysis engine

`SkillAnalysisService` implements the `ResumeEvaluator` interface. A future LLM-based evaluator can implement the
same interface and replace it without changing controllers or storage.

```
readiness = 0.70 x weighted skill match + 0.20 x resume evidence + 0.10 x resume structure
```

- **Weighted skill match:** each skill the job needs weighs 1.0, plus 0.5 for each extra mention in the job
  description (max +1.0). Score = weight of matched skills / total weight.
- **Resume evidence:** share of matched skills that appear on 2+ resume lines, or on a line describing real work
  (built, developed, project, internship...).
- **Resume structure:** share of 4 sections found (education, projects, experience, skills).
- **Skill match %** = matched skills / required skills.

Supported skills: Java, Python, SQL, React, JavaScript, TypeScript, Node.js, Spring Boot, MySQL, MongoDB, HTML, CSS,
Git, Docker, Kubernetes, Machine Learning, Data Structures, REST APIs, AWS.

## Requirements

- Java 23 (JDK) and Maven 3.9+
- Node.js 18+ and npm
- MySQL 8 running on port 3306

## Run the backend

```bash
cd backend
export DB_USERNAME=root          # Windows PowerShell: $env:DB_USERNAME="root"
export DB_PASSWORD=your_password
mvn clean test
mvn spring-boot:run
```

The `placementiq` database is created automatically (`createDatabaseIfNotExist=true`) and Hibernate creates the
tables (`ddl-auto=update`). To use a different database URL, set `DB_URL`.
The API runs on http://localhost:8080.

## Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. To point at a different backend, copy `.env.example` to `.env` and set `VITE_API_URL`.
Production build: `npm run build`.

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/analysis/analyze` | Analyze and save. Body: `studentName`, `resumeText`, `jobDescription`, optional `email`. Returns `201` with the full analysis. |
| GET | `/api/analysis/history` | All saved analyses, newest first. |
| GET | `/api/analysis/{id}` | One analysis. `404` if it does not exist. |
| GET | `/api/analysis/dashboard` | Totals, averages, skill distribution and the 5 most recent analyses. |

Analysis response fields: `id, studentName, jobRole, readinessScore, readinessLevel, skillMatchPercentage,
matchedSkills, missingSkills, strengths, improvements, recommendations, createdAt`.

Errors use one format: `{ timestamp, status, error, message, fieldErrors }`. Validation problems return `400` with
`fieldErrors` keyed by field name. A job description with no supported skills also returns `400`.

## How the two apps communicate

1. The user fills in the form. React sends `POST /api/analysis/analyze` with Axios (`frontend/src/services/api.js`).
2. The backend validates the input, runs the engine, saves the result and returns it with its `id`.
3. React opens `/results/{id}`, which loads the saved record from `GET /api/analysis/{id}`.
4. Dashboard and History load live data from the database through their own endpoints.

CORS allows `http://localhost:5173` by default. Change it with the `CORS_ORIGINS` environment variable.

## Quick manual check

```bash
curl -X POST http://localhost:8080/api/analysis/analyze -H "Content-Type: application/json" -d '{
  "studentName": "Test Student",
  "resumeText": "Education: B.Tech. Skills: Java, Git. Projects: Built an API using Java and Spring Boot.",
  "jobDescription": "Job Title: Java Developer. Needs Java, Spring Boot, MySQL, Docker and Git."
}'
```
