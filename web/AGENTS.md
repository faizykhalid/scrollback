# web/AGENTS.md

React 19, Vite, TypeScript, installable PWA. Root rules and KPIs apply.

## Rules

- Display and capture only. No business rules; the backend decides.
- All server calls go through `src/api.ts`. Components never call `fetch` directly.
- No UI framework or state library until the app needs one. Plain React state first.
- No third-party scripts, fonts, analytics or CDNs. The app must work fully offline-first from
  its own origin.
- The share target is declared in `public/manifest.webmanifest` and handled at `/share` in
  `App.tsx`. Keep both in sync.
- Built output goes to `backend/src/main/resources/static/` and is git-ignored. Never commit it.

## Checks

`npm test` runs Node's built-in test runner on `src/*.test.ts`. `npm run build` type-checks and builds. Keep it passing with zero warnings you introduced.
