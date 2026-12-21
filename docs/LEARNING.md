# Learning log

One entry per change: what, why, and what to study. Newest at the bottom. Keep each entry short.

## Initial scaffold

- What: three modules (Spring Boot backend, Python sidecar, React PWA) joined by plain HTTP and JSON.
- Why: each module does one job. Java decides, Python extracts, React displays.
- Study:
  - Spring Boot: constructor injection, `@ConfigurationProperties`, `@Async` with a single-thread pool
  - Java records as simple immutable data
  - Fail-closed design: unknown is treated as private (`VisibilityGate`)
  - Allow-listing input instead of block-listing (`UrlPolicy`)
  - PWA basics: web app manifest, service worker, share target

## Spring AI, OpenAPI docs and first review

- What: Spring AI replaced the hand-written Ollama client, and springdoc now generates API docs.
  Both need Spring Boot 4, so Boot moved from 3.5 to 4.2.
- Bugs fixed:
  - Java's HTTP client tried to upgrade to HTTP/2 and uvicorn dropped the body, so every job failed.
  - The web app refetched in an endless loop, because an effect changed the state it depended on.
  - Failed links could never be retried, and a restart stranded queued links.
- Study:
  - Structured output: a JSON schema built from a Java record (`NoteDrafter`)
  - Bill of materials (BOM) imports in Maven
  - Code-first OpenAPI: `@Operation`, `@ApiResponse`
  - React effect dependencies (`App.tsx`)
  - Recovering an in-memory queue from the database (`SubmissionService`)

## Sidecar API docs and CI

- What: the sidecar's generated docs now describe its fields and errors, and GitHub Actions checks
  all three modules on every push.
- Why: the sidecar contract is what the backend depends on, and CI catches what one machine misses.
- Tests use what each language ships with (`unittest`, Node's test runner), so there is no new
  dependency. A smoke test then checks the three services running together.
- Study: Pydantic models as API schema, mocking, GitHub Actions jobs, unit tests vs smoke tests
