# Local Angular → Spring Boot Authentication Test Guide

This guide covers local public customer registration, database-backed email/password login, and JWT-protected Angular pages.

## What was implemented

- Angular `provideHttpClient()` is registered in `GPU-ui/src/app/app.config.ts`.
- `AuthService` posts email/password credentials to `POST http://localhost:8081/auth/login` and stores the returned JWT in browser `sessionStorage`.
- `CustomerService` posts customer JSON to `http://localhost:8081/customer` without requiring a JWT.
- Spring Security permits only `POST /customer` anonymously; the other API requests still require a valid JWT.
- The new Spring Boot login endpoint uses the existing database email lookup, checks that the account is active and the submitted password matches, and signs a one-hour HS256 JWT with the same secret used by the JWT decoder.
- The existing `/login` page sends email/password to Spring Boot, stores its JWT in `sessionStorage`, and sends you to `/dashboard` after successful login.
- The existing `/register` page submits first name, last name, email, password, and the `CUSTOMER` role. On success it redirects to `/login` with the email prefilled; on failure it stays on the form and displays an error.
- The Angular route guard leaves `/login` and `/register` public and redirects unauthenticated visits to `/dashboard`, `/trade`, or `/order-history` to `/login`.
- Spring Security CORS allows browser requests from `http://localhost:4200` and the authorization/content-type headers.
- `CustomerRequest` has a no-argument constructor so Spring/Jackson can bind the submitted JSON through its setters.

## Prerequisites

- Node.js and npm for Angular.
- Java 25 and Maven for the Spring Boot backend.
- Docker Desktop with Docker Compose for PostgreSQL, or a PostgreSQL server configured to match the backend settings.

Open three terminal sessions from the repository root. Start the services in this order.

## 1. Start PostgreSQL

In terminal 1, from the repository root:

```powershell
docker compose up -d postgres
```

The Compose database exposes port `5432`, database `goldenGooseDb`, user `postgres`, and the repository's local default password. If your local configuration overrides these values, use matching `DB_HOST`, `DB_USER`, and `DB_PASSWORD` values for the backend.

## 2. Start the Spring Boot API

In terminal 2, from the repository root:

```powershell
mvn spring-boot:run
```

The API listens on `http://localhost:8081`. The default `JWT_SHARED_SECRET` in `config/application.properties` is used both to sign and verify tokens. If you override it, restart the backend before testing login.

**Database warning:** `spring.sql.init.mode=always` is enabled and `db/updatedSchema.sql` drops/recreates tables during backend startup. Use only a disposable local database for this test; do not point this setup at data you need to keep.

## 3. Start Angular

In terminal 3:

```powershell
Set-Location GPU-ui
npm install
npm start
```

Open `http://localhost:4200`. Use that exact host and port during local testing; the configured CORS origin is `http://localhost:4200` (not `http://127.0.0.1:4200`).

## Run the browser test

1. Open `http://localhost:4200/register` directly while logged out. The page should load without redirecting.
2. Enter a new first name, last name, email, and a disposable customer password, then submit **Create account**.
3. A successful response redirects to `/login` and prefills the registered email. The API returns HTTP `201 Created`.
4. To test registration failure, try registering the same email again. The page should remain on the form and show an error.
5. While logged out, navigate to `http://localhost:4200/dashboard`; the route guard should redirect to `/login`.
6. Log in with the email and password registered above. A successful login stores the token in session storage and navigates to `/dashboard`; `/trade` and `/order-history` should now be accessible too.
7. Try an incorrect password. The login page should show a generic failure message and must not grant access.

The customer call is `POST http://localhost:8081/customer` and does not use a JWT. The login call is `POST http://localhost:8081/auth/login`; Spring Boot checks the user's email/password against PostgreSQL and returns a signed token that Angular stores in session storage.

## Optional API checks

From PowerShell, check that valid database credentials return a token (use an email/password you registered):

```powershell
curl.exe -i -X POST http://localhost:8081/auth/login `
  -H "Content-Type: application/json" `
  -d '{"email":"you@example.com","password":"your-test-password"}'
```

Check the Spring Boot CORS preflight (replace `/customer` only if you are testing a different route):

```powershell
curl.exe -i -X OPTIONS http://localhost:8081/customer `
  -H "Origin: http://localhost:4200" `
  -H "Access-Control-Request-Method: POST" `
  -H "Access-Control-Request-Headers: authorization,content-type"
```

The preflight should include `Access-Control-Allow-Origin: http://localhost:4200`. A valid body sent to `POST /customer` without a bearer token should be accepted with `201 Created`; requests to other protected backend routes should still require a valid token.

## Troubleshooting

- **Login returns `401`:** confirm the email exists, the password exactly matches the registration value, and the account status is `ACTIVE`.
- **Customer request returns `401`:** verify the running backend has the updated security configuration permitting anonymous `POST /customer`.
- **Protected page redirects to login after successful sign-in:** check that the browser's session storage contains `northstar.jwt`, and that the backend is using the configured JWT shared secret.
- **Request reports a CORS error:** verify the relevant service is running and allows `http://localhost:4200`. CORS preflight is handled without authentication; customer registration itself is also anonymous.
- **Customer request fails with a database or server error:** verify PostgreSQL is ready on port `5432`, backend database credentials match, and the submitted email is not already in use.

## Safety note

This is a local integration/demo flow. The current backend stores the submitted customer password without hashing and its response DTO appears to include that password. Use only disposable test data and do not expose this setup publicly until password hashing and response sanitization are implemented.
