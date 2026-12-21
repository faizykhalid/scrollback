# AGENTS.md

Instructions for any coding agent or human contributor (Claude, Codex, Cursor, Aider, local
models via Ollama, people). Read this file first, then the `AGENTS.md` in the folder you are
changing. Nearer files win.

## What this project is

scrollback turns saved Instagram and Facebook posts into local Markdown notes with checklists.
Everything runs on the user's machine. Product background: `README.md`, `docs/ARCHITECTURE.md`.

## Hard rules (a change that breaks one is rejected, whatever the KPIs say)

1. Local by default. Do not add any cloud API, analytics, telemetry or remote model call.
2. Logins, cookies, profile data, screen frames and non-public posts never leave the device.
3. Visibility fails closed: anything not explicitly `public` is private. Only
   `Visibility.mayLeaveDevice()` may gate a data path out of the device.
4. Never store or log credentials, cookies or downloaded media. Delete media after transcription.
5. Fetch only allow-listed hosts (`scrollback.allowed-hosts`). Never fetch a user-supplied host.
6. Bind servers to `127.0.0.1`. Remote access is Tailscale's job, not an open port.

## Quality KPIs

Every change is judged on these two. State your numbers in the PR or commit message.

### KPI 1: Less code

The best change is the smallest one that meets the requirement.

- Delete or reuse before you add. Prefer changing existing code to writing new files.
- Do not hand-write what a standard library already does well (see Dependencies).
- No speculative abstraction. Extract a shared helper on the third real use, not the second.
- Budgets: function <= 30 lines, file <= 200 lines, class has one reason to change.
- Measure: net lines added per feature (`git diff --shortstat`) and dependency count. Both
  should stay flat or fall when you refactor.

### KPI 2: Readable and reusable

A new contributor should find where to change something in two hops from this file.

- Names say intent (`VisibilityGate.decide`, not `Helper.process`). No abbreviations.
- The code explains itself. Fix unclear code by renaming or splitting, not by commenting.
  Comments are allowed only for a non-obvious why: a platform quirk, a privacy reason, a
  deliberate trade-off. If you need a comment to say what a line does, rewrite the line.
- Plain, idiomatic code that a learner can read top to bottom. No clever one-liners, no
  metaprogramming, no deep generics, no framework tricks the owner hasn't seen before.
- Each piece lives in exactly one place. Duplicated logic is a defect.
- Modules talk through small, typed boundaries (HTTP JSON between backend and sidecar, records
  in Java). No module reaches into another's internals.
- Each module runs and tests on its own (see the commands below).
- Measure: a rename or behaviour change touches one file; tests read like documentation.

## Dependencies

Business logic stays in this repo, written by hand and easy to read. That means: who may be
fetched, what counts as public, the pipeline order, how notes and checklists are built, the
categories, and the privacy gates. Never hand these to a library.

Auxiliary work goes to a standard, well-known library or the language's own standard library.
That means: HTTP clients, JSON, URL parsing, database access, validation, retries, scheduling,
Markdown, media download, speech, OCR, embeddings. Do not rewrite these yourself.

Before adding any dependency, stop and ask the owner. Propose it in four lines:

1. What it is and what it replaces (say how many lines of our code it removes).
2. Why it is the standard choice (usage, maintainer, last release, licence).
3. Cost: transitive dependencies, size, and whether it makes any network call of its own.
4. The alternative of writing it ourselves, and why not.

A dependency is acceptable only if it is widely used and maintained, has a permissive licence,
solves one problem, pulls few transitive packages, and never phones home. Prefer one focused
library over a framework or a "utility box". If the JDK, Python standard library or an
already-present dependency does the job, use that and don't ask.

## Learning and ownership

The owner is learning from this code and will present it as their own work, so every change must
be understandable and reviewable by them.

- Keep changes small, one idea each, so each can be read and understood in one sitting.
- With each change, give a short plain-language note: what changed, why this approach, and the
  named concept or pattern to study (for example "constructor injection", "fail-closed gate").
- Append that note to `docs/LEARNING.md`.
- Prefer the common, documented way over the novel way, so the owner can find tutorials for it.
- Never add code the owner would not be able to explain. If a part is hard, say so and simplify.

## Layout

| Path | Owns | Does not own |
| --- | --- | --- |
| `backend/` | API, storage, pipeline order, visibility, notes | Media download, speech, OCR |
| `ml-sidecar/` | yt-dlp, Whisper, OCR | Storage, privacy decisions, LLM prompts |
| `web/` | PWA UI, share target | Business rules |
| `docs/` | Architecture and privacy model | Code |

Rule of thumb: Java decides, Python extracts, React displays.

## Commands

```bash
cd backend && mvn test                      # backend unit tests
cd backend && mvn spring-boot:run           # API on 127.0.0.1:8080
cd ml-sidecar && uvicorn main:app --host 127.0.0.1 --port 8001
cd ml-sidecar && python -m unittest         # sidecar unit tests
cd web && npm ci && npm test                # web unit tests
cd web && npm run build                     # type-checks, builds into backend static/
./scripts/smoke-test.sh                     # checks all running services together
```

## How to add a feature

1. Check the roadmap in `README.md`. Match its scope; do not widen it.
2. Put the logic in the module that owns it (table above). Reuse existing classes first.
3. Add or update a test for any rule, parser or gate. UI-only changes need none.
4. Update `docs/` only if a boundary or privacy tier changed.
5. Run the commands for every module you touched.

## Definition of done

- Hard rules still hold.
- Tests and the web build pass for touched modules.
- KPI 1 and KPI 2 numbers stated, and neither got worse without a reason.
- No unrelated formatting churn, no commented-out code, no TODO without a roadmap line.

## When unsure

Ask, or choose the smaller, more private option and say so. Do not guess on anything that could
move user data off the device.
