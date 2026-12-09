# Golden Goo$e Angular Application Overview

This document describes the Angular application in `GPU-ui`, how its feature areas fit together, and how its HTTP requests connect to the Spring Boot API and PostgreSQL-backed platform. The UI is a single-page application: Angular Router switches page components while shared services make API requests and shared components provide common navigation and charts.

## At a glance

- **Framework:** Angular 22, standalone components, TypeScript, Angular Router, Angular `HttpClient`, and RxJS.
- **Bootstrap:** [src/main.ts](src/main.ts) starts the application with providers from [src/app/app.config.ts](src/app/app.config.ts).
- **Routing:** [src/app/app.routes.ts](src/app/app.routes.ts) maps paths to page components and guards.
- **Global styling:** [src/styles.css](src/styles.css); most feature-specific styles live beside their component in `.css` files.
- **API base path:** UI services call `/api/...`; local development and deployed containers proxy these requests to Spring Boot.
- **Backend:** The Spring Boot application and database scripts are in the parent repository directories [../src/main/java/com/neueda/leap/src](../src/main/java/com/neueda/leap/src) and [../db](../db).

## Application startup and configuration

1. The browser loads [src/index.html](src/index.html), then [src/main.ts](src/main.ts) bootstraps the root Angular component.
2. [src/app/app.ts](src/app/app.ts) and its template host the routed view and the global session-timeout dialog.
3. [src/app/app.config.ts](src/app/app.config.ts) installs browser error listeners, the router, and `HttpClient`.
4. [src/app/app.routes.ts](src/app/app.routes.ts) selects the page for the current URL and applies authentication/role guards where required.
5. [angular.json](angular.json) identifies the application entry point, global stylesheet, public assets, and build/serve/test targets.

## Pages and feature areas

Pages are implemented as standalone components. A feature folder generally contains its component TypeScript, HTML template, CSS, and (where present) unit tests.

| Feature | What it provides |
| --- | --- |
| [src/app/login-page](src/app/login-page) | Sign-in form; sends credentials to the API and starts the authenticated session after receiving a JWT. |
| [src/app/register-page](src/app/register-page) | Account creation form, client-side field validation, and registration feedback. |
| [src/app/reset-pass](src/app/reset-pass) | Password-reset request and confirmation flow. |
| [src/app/dashboard](src/app/dashboard) | Customer overview: cash, holdings, portfolio change/allocation, instrument search, and links into trading. |
| [src/app/trading-page](src/app/trading-page) | Instrument search, quote and price-history display, order sizing, buy/sell submission, and order preview. |
| [src/app/order-history-page](src/app/order-history-page) | Account order records, status and reason display, and CSV export. |
| [src/app/glossary-page](src/app/glossary-page) | Static glossary of platform and market terminology. |
| [src/app/support-page](src/app/support-page) | Support staff search for customer accounts and inspect a selected account context. |
| [src/app/compliance-page](src/app/compliance-page) | Compliance account search and customer account review entry point. |
| [src/app/commercial-page](src/app/commercial-page) | Commercial analytics and views built from customer, instrument, quote, and order-log data. |

The `login-form` and `register-form` folders are separate form component areas; the active `/login` and `/register` routes currently use the page components above. Route definitions and guard assignment are in [src/app/app.routes.ts](src/app/app.routes.ts).

## Shared UI and infrastructure

- **Authentication and route access — [src/app/auth](src/app/auth):** `auth.guard.ts` contains authentication, role, and workspace landing guards. Guards control navigation in the browser; backend authorization must still protect API operations.
- **Navigation — [src/app/workspace-nav](src/app/workspace-nav):** Shared workspace links, responsive hamburger menu, account access, and development actions.
- **Account identity — [src/app/account-chip](src/app/account-chip):** Displays the signed-in user identity in workspace headers and menus.
- **Charts — [src/app/charts](src/app/charts):** Reusable line and bar chart components used by trading and analytics screens.
- **Formatting — [src/app/format.ts](src/app/format.ts):** Shared formatting helpers used by UI features.
- **Application shell — [src/app/app.html](src/app/app.html), [src/app/app.css](src/app/app.css):** Root template and global timeout/modal styling.

## Angular services

Services under [src/app/services](src/app/services) encapsulate HTTP calls and cross-page behavior:

- **[auth.service.ts](src/app/services/auth.service.ts):** Posts login credentials, stores the returned JWT in `sessionStorage`, and reads the token's email, role, and name claims for UI state.
- **[customer.service.ts](src/app/services/customer.service.ts):** Sends account registration requests.
- **[password-reset.service.ts](src/app/services/password-reset.service.ts):** Starts and confirms password reset operations.
- **[holdings.service.ts](src/app/services/holdings.service.ts):** Defines shared customer, instrument, holding, quote, candle, and order models. Wraps customer/holding/history/instrument/market-data/order endpoints and attaches the JWT bearer header when available.
- **[commercial.service.ts](src/app/services/commercial.service.ts):** Wraps commercial customer/order-log queries, instruments, and batch quote requests.
- **[support-customer.service.ts](src/app/services/support-customer.service.ts):** Wraps customer lookup used by support workflows.
- **[session-timeout.service.ts](src/app/services/session-timeout.service.ts):** Tracks inactivity and coordinates warning/logout behavior.
- **[dev-cash.service.ts](src/app/services/dev-cash.service.ts):** Provides the development cash-credit flow and notifies interested UI components.
- **[market-status.service.ts](src/app/services/market-status.service.ts):** Provides market-hours status for display. It is UI status logic, not server-side trade authorization.
- **[api-contracts.spec.ts](src/app/services/api-contracts.spec.ts):** Tests selected frontend HTTP paths, methods, headers, and request expectations.

## Request proxy and deployment

The Angular UI uses same-origin API URLs such as `/api/instruments`. It does not normally call the backend host directly from feature components.

- During local development, [proxy.conf.json](proxy.conf.json) forwards `/api` requests to `http://localhost:8081` and strips the `/api` prefix before the request reaches Spring.
- In the container deployment, [nginx.conf](nginx.conf) forwards `/api/` to the `backend` service on port `8081`; it also serves the Angular single-page application and routes browser paths back to `index.html`.
- The project-level [../docker-compose.yml](../docker-compose.yml) brings the UI, backend, and PostgreSQL service together.

This means a UI request such as `GET /api/instruments` is received by Spring as `GET /instruments`.

## Local development commands

Run these from the `GPU-ui` directory:

- `npm install` — install dependencies from `package-lock.json`.
- `npm start` — run Angular's development server with the configured API proxy.
- `npm run build` — create an optimized production build in `dist/`.
- `npm test` — run the Angular unit tests.

See [package.json](package.json) and [README.md](README.md) for the available project scripts and Angular CLI notes.

## Detailed data transport: Fauxnance market data to Angular

Fauxnance is an external market-data provider. The Spring Boot service acts as the server-side API wrapper so the browser does not need the provider's API key and Angular has a same-origin API surface to call.

### Quote and candle request path

1. **A page requests data through an Angular service.** The dashboard and trading page use `HoldingsService` methods such as `getQuote(symbol)`, `getQuotes(symbols)`, and `getCandles(symbol)`. Commercial analytics can use the batch quote operation through `CommercialService`. These methods use `HttpClient` and `/api/fauxnance/...` URLs.
2. **The browser sends the request to the UI origin.** For example, a quote request is sent as `GET /api/fauxnance/quote/{symbol}`. Protected calls include `Authorization: Bearer <JWT>` when a token exists.
3. **The proxy routes it to Spring Boot.** The development proxy or Nginx removes the `/api` prefix and forwards the request to the backend on port `8081`; Spring receives `/fauxnance/quote/{symbol}`.
4. **Spring maps the route in `FauxnanceController`.** [../src/main/java/com/neueda/leap/src/Controllers/FauxnanceController.java](../src/main/java/com/neueda/leap/src/Controllers/FauxnanceController.java) exposes health, single-quote, batch-quotes, and candle routes and delegates them to `FauxnanceService`.
5. **`FauxnanceService` calls the upstream provider.** [../src/main/java/com/neueda/leap/src/Service/FauxnanceService.java](../src/main/java/com/neueda/leap/src/Service/FauxnanceService.java) builds requests against `https://api.fauxnance.neueda.com/v1`, adds the configured `X-API-KEY` header for quote/candle requests, and uses `RestTemplate` to call the provider. The key is read from Spring configuration; it should remain server-side.
6. **The upstream response returns through Spring and the proxy.** The service/controller returns the provider response body and status to the Angular client. Quote and candle bodies are passed through as JSON text rather than normalized into a stable internal market-data DTO.
7. **The page parses and displays it.** Angular interprets the returned JSON, formats quote values, computes derived portfolio display values, and renders chart series. Candle timeframe selection currently filters the returned candle history in the UI. For Indian-market instruments, the trading/dashboard flows may fetch USD/INR separately and convert display prices client-side.

### Relevant endpoints exposed to the UI

- `GET /api/fauxnance/quote/{symbol}` — single-symbol quote.
- `GET /api/fauxnance/quotes/{symbols}` — batch quotes, where symbols are comma-separated in the path.
- `GET /api/fauxnance/candles/{symbol}` — candle/history data.
- `GET /api/fauxnance/health` — provider health check.

### Market-data boundaries and caveats

- Fauxnance data is proxied, not stored as platform customer/order data in PostgreSQL.
- The wrapper currently passes through upstream response bodies. Different UI features parse the response differently, so a change in upstream JSON can affect pages inconsistently.
- The frontend performs some derivation and currency conversion; those are display calculations and should not be treated as authoritative execution prices.
- Trading orders are currently simulated by the platform backend using the price sent in the order request; fetching a Fauxnance quote for display does not mean Fauxnance executes the order.

## Detailed data transport: Angular customer/platform data to Spring Boot and persistence

Customer and platform state follows the application API rather than the Fauxnance provider. Angular serializes form values or identifiers into HTTP requests; Spring controllers bind them to DTOs, services apply application logic, and repositories/mappers or JDBC issue database operations. Responses are serialized back as JSON and consumed by the page components.

### Authentication and protected request headers

1. The login page passes the email and password to `AuthService.login()`.
2. Angular sends `POST /api/auth/login` with JSON shaped like `{ "email": "...", "password": "..." }`.
3. Spring's authentication endpoint verifies the credentials and returns a JWT token. `AuthService` stores it in `sessionStorage` and reads its claims to provide the current email, role, and display name to the UI.
4. Services such as `HoldingsService` and `CommercialService` attach the token as `Authorization: Bearer <JWT>` for protected API requests.
5. Spring Security validates bearer tokens for protected API routes. The Angular route guards improve navigation and user experience, but API access control must be enforced by Spring, not trusted to the client.

Login and other unauthenticated operations are configured in [../src/main/java/com/neueda/leap/src/Security/SecurityConfig.java](../src/main/java/com/neueda/leap/src/Security/SecurityConfig.java). Registration and password-reset endpoints are intentionally reachable without a prior token; most account, holdings, instrument, order, and admin requests require authentication.

### Representative platform data flows

| Operation | Angular request and service | Spring/backend behavior |
| --- | --- | --- |
| Register account | `CustomerService` posts first name, last name, email, password, and role to `/api/customer`. | `CustomersController` binds the request and delegates to `UsersService`; service validation/password encoding and repository persistence create the customer. The response is a customer DTO. |
| Read customer/balance | `HoldingsService.getCustomerByEmail()` or `getCustomerById()` sends a `GET /api/customer/...` request. | `CustomersController` delegates lookup to `UsersService` and the repository; the customer response contains account identity/status and cash data as supported by its DTO. |
| List instruments | `HoldingsService.getInstruments()` requests `GET /api/instruments`. | The instrument controller/service/repository return records such as instrument ID, ticker, company name, exchange, currency, and asset class. |
| Read holdings | `HoldingsService.getHoldings(userId)` requests `GET /api/holdings/{userId}`. | `HoldingsController` and `HoldingsService` obtain holding rows via the repository; the current holding model includes user ID, instrument ID, and quantity. |
| Submit buy/sell | `HoldingsService.placeOrder()` posts `{ userId, instrumentId, side, quantity, price }` to `/api/holdings/buy` or `/api/holdings/sell`. | `HoldingsController` validates/binds the DTO and calls `HoldingsService`, which performs account/order checks and delegates mutations/logging to the repository. The returned order log contains the status and execution/rejection details. |
| Read order history | `HoldingsService.getOrderHistory(userId)` requests `GET /api/logs/history/{userId}`. | The backend returns order-log entries. The order-history page joins instrument IDs to the instrument list in the browser to display ticker/company names. |
| Support customer search | `SupportCustomerService` calls `/api/customer/search?query=...`. | `CustomersController` queries matching customer data and returns a restricted search-result DTO. |
| Commercial overview | `CommercialService` retrieves customer records, order logs, instruments, and batch quotes. | Admin/controller and market-data endpoints provide source data; the commercial page calculates its analytics/display summaries. |

### Persistence and payload details

- Database tables are defined in [../db/updatedSchema.sql](../db/updatedSchema.sql): `users` holds customer/account records, `instruments` defines tradable instruments, `holdings` stores positions, and `order_log` stores order status and details.
- The Spring application is organized into controllers, services, DTOs, and repositories under [../src/main/java/com/neueda/leap/src](../src/main/java/com/neueda/leap/src). MyBatis mapper SQL handles much of the trading/holdings persistence; selected customer-search and password-reset operations use JDBC directly.
- DTOs are the network boundary: JSON bodies are deserialized by Spring into request DTOs; service results are serialized into JSON responses for Angular's typed `HttpClient` calls.
- The current frontend interfaces type quantities and money as JavaScript `number`; backend order DTOs use integer quantity and `Double` price, while schema holdings and order quantity columns are integers. The schema stores cash/prices in numeric columns. This type design is suitable only for the current simulated whole-unit trading path, not precise fractional crypto accounting.
- Customer registration/login/password reset, customer profile, cash, holdings, instrument metadata, order records, and balances are platform data. They are handled by Spring and the application's database, unlike ephemeral market quote/candle responses fetched from Fauxnance.

### Operational notes

- The backend datasource and Fauxnance key are configured through Spring properties/environment; do not put provider credentials in Angular source or document secret values.
- The checked-in SQL initialization script drops and recreates core tables. Review the backend's initialization configuration before starting it against a database with data.
- API payloads and market-data response formats should be kept in sync between Angular interfaces, Spring DTOs/controllers, and API contract documentation.
