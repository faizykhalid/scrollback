# backend/AGENTS.md

Spring Boot 4, Java 21, SQLite, Spring AI, springdoc. Root `AGENTS.md` rules and KPIs apply.

## Map

- `api/`: HTTP only. Validate, call `core`, return. No business rules.
- `core/`: everything that decides something: `UrlPolicy`, `SubmissionService`, `PipelineService`,
  `VisibilityGate`, `NoteDrafter`, `NoteRenderer`, `ItemRepository`. This is the reusable heart. Keep it free of HTTP types.
- `clients/`: thin wrappers over other processes (`SidecarClient`). No decisions. Ollama needs none:
  Spring AI's `ChatClient` is the client.

## Conventions

- Every endpoint has an `@Operation` summary and an `@ApiResponse` for each status it returns.
  Check it at `/api/docs`. Let springdoc infer the schemas; don't describe fields by hand.
- Spring Boot, Spring AI and springdoc versions are a matched set. Upgrade them together.
- Records for data, constructor injection, no Lombok.
- Config lives in `application.yml` and `ScrollbackProperties`. No magic strings in code.
- SQL stays in `ItemRepository`. Schema changes go in `schema.sql` (idempotent `IF NOT EXISTS`).
- Pipeline work is `@Async` and single-threaded on purpose (GPU memory). Do not add parallelism.
- Anything that could leave the device must check `Visibility.mayLeaveDevice()` first.

## Testing

Pure logic (`UrlPolicy`, `VisibilityGate`, `NoteRenderer`) gets plain JUnit tests with no Spring
context. `ApplicationStartsTest` is the one test that boots the app. Run `mvn test`. Add a test whenever you touch a gate or a parser.
