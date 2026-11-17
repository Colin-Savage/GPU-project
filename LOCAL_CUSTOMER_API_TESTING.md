# Local Angular → JWT Stub → Spring Boot Test Guide

This guide covers local public customer registration, followed by authentication with the development JWT stub to access protected Angular pages.

## What was implemented

- Angular `provideHttpClient()` is registered in `GPU-ui/src/app/app.config.ts`.
- `AuthService` posts login credentials to `http://localhost:4000/login` and stores the returned JWT in browser `sessionStorage`.
- `CustomerService` posts customer JSON to `http://localhost:8081/customer` without requiring a JWT.
- Spring Security permits only `POST /customer` anonymously; the other API requests still require a valid JWT.
- The existing `/login` page signs in with the auth stub, stores its JWT in `sessionStorage`, and sends you to `/dashboard` after successful login.
- The existing `/register` page submits first name, last name, email, password, and the `CUSTOMER` role. It displays the created customer ID on success and an error on failure.
- The Angular route guard leaves `/login` and `/register` public and redirects unauthenticated visits to `/dashboard`, `/trade`, or `/order-history` to `/login`.
- The auth stub allows browser requests from `http://localhost:4200`. Spring Security CORS is configured to allow that Angular origin and the authorization/content-type headers.
- `CustomerRequest` has a no-argument constructor so Spring/Jackson can bind the submitted JSON through its setters.

## Prerequisites

- Node.js and npm for Angular and the auth stub.
- Java 25 and Maven for the Spring Boot backend.
- Docker Desktop with Docker Compose for PostgreSQL, or a PostgreSQL server configured to match the backend settings.

Open four terminal sessions from the repository root. Start the services in this order.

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

The API listens on `http://localhost:8081`. The default `JWT_SHARED_SECRET` in `config/application.properties` matches the auth stub's default secret. If you override one, set both `JWT_SHARED_SECRET` and `JWT_SECRET` to the same value.

**Database warning:** `spring.sql.init.mode=always` is enabled and `db/updatedSchema.sql` drops/recreates tables during backend startup. Use only a disposable local database for this test; do not point this setup at data you need to keep.

## 3. Start the JWT auth stub

In terminal 3:

```powershell
Set-Location auth-stub
npm install
npm start
```

The stub listens on `http://localhost:4000`. Its development account is `alice` / `mission123`.

## 4. Start Angular

In terminal 4:

```powershell
Set-Location GPU-ui
npm install
npm start
```

Open `http://localhost:4200`. Use that exact host and port during local testing; the configured CORS origin is `http://localhost:4200` (not `http://127.0.0.1:4200`).

## Run the browser test

1. Open `http://localhost:4200/register` directly while logged out. The page should load without redirecting.
2. Enter a new first name, last name, email, and a disposable customer password, then submit **Create customer**.
3. A successful response displays the new customer ID. The backend responds with HTTP `201 Created`.
4. Open browser Developer Tools → **Network**, select the `customer` request, and confirm it succeeds without an `Authorization` header.
5. While still logged out, navigate to `http://localhost:4200/dashboard`; the route guard should redirect to `/login`.
6. Log in with username `alice` and password `mission123`. A successful login stores the token in session storage and navigates to `/dashboard`; `/trade` and `/order-history` should now be accessible too.
7. Try invalid credentials. The login page should show an error and should not grant access based on that attempt.

The customer call is `POST http://localhost:8081/customer` and does not use a JWT. The login call is `POST http://localhost:4000/login`; the stub returns a signed token that Angular stores in session storage. The current stub uses fixed development accounts, so creating a customer in PostgreSQL does not add that customer's credentials to the auth stub. Use `alice` / `mission123` to test protected-page login.

## Optional API checks

From PowerShell, check that the auth stub returns a token:

```powershell
curl.exe -i -X POST http://localhost:4000/login `
  -H "Content-Type: application/json" `
  -d '{"username":"alice","password":"mission123"}'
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

- **Auth login fails or the browser reports a CORS error:** verify the auth stub is running on port `4000`, the Angular page is at exactly `http://localhost:4200`, and the credentials are correct.
- **Customer request returns `401`:** verify the running backend has the updated security configuration permitting anonymous `POST /customer`.
- **Protected page redirects to login after successful sign-in:** confirm the auth stub returned a token and check the browser's session storage for `northstar.jwt`. If secrets were customized, make `JWT_SECRET` and `JWT_SHARED_SECRET` identical, then restart both services.
- **Request reports a CORS error:** verify the relevant service is running and allows `http://localhost:4200`. CORS preflight is handled without authentication; customer registration itself is also anonymous.
- **Customer request fails with a database or server error:** verify PostgreSQL is ready on port `5432`, backend database credentials match, and the submitted email is not already in use.

## Safety note

This is a local integration/demo flow. The current backend stores the submitted customer password without hashing and its response DTO appears to include that password. Use only disposable test data and do not expose this setup publicly until password hashing and response sanitization are implemented.
