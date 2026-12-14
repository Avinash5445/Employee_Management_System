# Employee Management System (EMS)

Spring Boot 3.3 · Java 17 · MySQL 8 · Spring Security 6 + JWT · springdoc OpenAPI · React 18 (Vite)

```
backend/    Spring Boot API (+ schema.sql, Dockerfile)
frontend/   React SPA (Dockerfile → Nginx, vercel.json)
docker-compose.yml   mysql + backend + frontend with health checks
render.yaml          Render blueprint for the backend
```

## Run locally with Docker
```bash
docker compose up --build
```
- UI: http://localhost:3000 · API: http://localhost:8080 · Swagger: http://localhost:8080/swagger-ui/index.html
- Seeded accounts (when `SEED_DEMO_DATA=true`): `admin@ems.local / Admin@12345`, `manager@ems.local / Manager@123`, `employee@ems.local / Employee@123`.

## Run without Docker
```bash
# backend (needs a local MySQL with a database/user, Java 17, Maven)
cd backend
export JWT_SECRET="$(openssl rand -base64 48)" DB_URL="jdbc:mysql://localhost:3306/ems?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" DB_USERNAME=root DB_PASSWORD=root
mvn spring-boot:run

# frontend
cd frontend && cp .env.example .env && npm install && npm run dev   # http://localhost:5173
```

## Using Swagger
1. `POST /api/auth/login` → copy `accessToken`. 2. Click **Authorize**, paste the token (no `Bearer ` prefix). 3. Try any endpoint.

## Deploy
### Backend → Render
1. Provision an external MySQL 8 (Render has no managed MySQL). Run `backend/schema.sql` or let Hibernate create tables (`DDL_AUTO=update`, default).
2. Render → New → Blueprint (uses `render.yaml`) **or** New Web Service → Docker, Dockerfile path `backend/Dockerfile`, context `backend`. Health check path `/actuator/health`.
3. Environment variables:

| Variable | Required | Notes |
|---|---|---|
| `DB_URL` | yes | `jdbc:mysql://HOST:PORT/ems?useSSL=true&serverTimezone=UTC` |
| `DB_USERNAME`, `DB_PASSWORD` | yes | |
| `JWT_SECRET` | yes | ≥ 32 bytes; app refuses to start otherwise. Render can generate it. |
| `CORS_ALLOWED_ORIGINS` | yes | Your Vercel origin, e.g. `https://ems.vercel.app` (comma-separated; wildcards like `https://*.vercel.app` allowed for previews) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | yes (first boot) | Seeds the first admin on an empty DB |
| `SEED_DEMO_DATA` | no | Set `false` in production |
| `APP_TIMEZONE` | no | e.g. `Asia/Kolkata`; drives "today" for attendance/due dates |
| `JWT_EXPIRATION_MINUTES` | no | default 60 |
| `REGISTRATION_ENABLED` | no | `false` to disable public sign-up |
| `DDL_AUTO` | no | `update` (default) or `none` |

`PORT` is injected by Render automatically. Free instances sleep; the first request after idle is slow.

### Frontend → Vercel
1. Import the repo, set **Root Directory** to `frontend` (framework preset: Vite; build `npm run build`; output `dist`).
2. Environment variable: `VITE_API_URL=https://<your-render-service>.onrender.com` (build-time; redeploy after changing).
3. `vercel.json` already provides SPA rewrites and basic security headers.
4. Put the resulting Vercel URL into the backend's `CORS_ALLOWED_ORIGINS` and redeploy the backend.

## Roles
| | ADMIN | MANAGER | EMPLOYEE |
|---|---|---|---|
| Users CRUD (soft delete) | ✔ | list employees | own profile |
| Create/assign/edit/delete tasks | all | own | – |
| View tasks | all | created by them | assigned to them |
| Update status / post comments | ✔ | ✔ | ✔ (own tasks) |
| Approve leave | any | direct reports | – |
| Clock in/out, apply leave, own payslip | ✔ | ✔ | ✔ |

## Security notes
- Stateless JWT (HS256), BCrypt passwords, CSRF disabled (no cookies), 401s carry `WWW-Authenticate: Bearer`, role checks in the filter chain **and** `@PreAuthorize`.
- The SPA keeps the token in `localStorage` (survives refresh, readable by XSS). For stricter setups move to httpOnly cookies on a shared parent domain, or short tokens + refresh tokens.
- Public sign-up only creates EMPLOYEEs. Change the seeded admin password immediately.
- Not included: refresh tokens, rate limiting/lockout on login, social OAuth2 login, automated tests. Add before real production use.
