# SearchHub — Product Search API & React UI

A focused Java (Spring Boot) + React (Vite + Bootstrap) product search implementation built against the Greenfield product search specification (`GET /api/products/search`, literal prefix matching, category filtering, deterministic sorting, database-level pagination, and debounced React UI).

> Scope per instructions: search functionality only (login, admin visibility controls, and deployment are intentionally omitted).

## Architecture

- **Backend (`backend/`)**: Spring Boot 3.3 + Spring Data JPA + in-memory H2 database.
  - Composite indexes on `(active, name_key, id)` and `(active, category, name_key, id)`.
  - `GET /api/products/search` validates `q` (max 80 chars, trimmed, lowercased with `Locale.ROOT`, SQL `LIKE` wildcards escaped so regex/special characters like `A+B` and `.*` are treated literally), `category` (`TOOLS`, `OFFICE`, `ELECTRONICS`), `page` (`0–1000`), and `size` (`1–100`).
  - Seeds the 7 spec fixtures (`FIX-001`–`FIX-007`, including inactive `FIX-004`) plus 5,000 generated catalog items on startup.
- **Frontend (`frontend/`)**: React 18 + Vite + Bootstrap 5.
  - Proxies `/api` requests to `http://localhost:8080`.
  - Debounces text input (300 ms), resets to page `0` on query/category/size changes, uses `AbortController` + request sequence tracking so stale responses never overwrite newer results, formats prices in USD, and surfaces loading/empty/error states.

## Prerequisites

- Java 17+
- Node.js 18+ and npm

## Running Locally

### 1. Start the Spring Boot API
From `backend/`:
```powershell
.\mvnw.cmd spring-boot:run
```
(Or `mvn spring-boot:run` if Maven is installed globally.)
The API starts on `http://localhost:8080`.

Try a sample query:
```powershell
Invoke-RestMethod "http://localhost:8080/api/products/search?q=alpha&category=TOOLS&page=0&size=2"
```

### 2. Start the React UI
From `frontend/`:
```powershell
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

## Running Tests

- **Backend unit & integration tests** (from `backend/`):
  ```powershell
  .\mvnw.cmd test
  ```
- **Frontend tests** (from `frontend/`):
  ```powershell
  npm test
  ```

## Verification

- Verified spec compliance: literal prefix escaping, `active = true` enforcement, deterministic `nameKey` + `id` ordering, `400` validation errors, 300 ms debouncing, and stale-response cancellation.
- Ran backend unit and MockMvc integration tests covering fixtures `FIX-001`–`FIX-007`, regex-literal queries (`A+B`, `.*`), pagination bounds, and `400` validation responses.
- Ran Vitest + React Testing Library tests covering USD price formatting, 300 ms debouncing, stale response ignoring, and API error display.

