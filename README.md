# scrollback

Turn the posts and videos you saved into searchable notes and checklists, on your own machine.

Share a link, and scrollback fetches it with your own session, transcribes it locally, drafts a
summary and a checklist with a local model, and writes a Markdown note you can open in Obsidian.

Status: early scaffold. The pipeline shape is in place; most steps are minimal.

## Privacy rules (not negotiable)

1. Everything runs locally by default. No cloud calls exist in this code.
2. Logins, profile data, screen frames and non-public posts never leave the device.
3. Visibility fails closed: anything not explicitly `public` is treated as private.
4. The optional anonymized relay is not built yet. When it is, it may only receive public text.
5. Downloaded media is deleted right after transcription.

See [docs/PRIVACY.md](docs/PRIVACY.md) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Layout

| Folder | What it is |
| --- | --- |
| `backend/` | Spring Boot 4 (Java 21). API, SQLite, pipeline, local LLM through Spring AI |
| `ml-sidecar/` | Python FastAPI. yt-dlp, faster-whisper (OCR is a TODO) |
| `web/` | React + Vite PWA with an OS share target. Built output is served by the backend |

## Run it (Ubuntu, NVIDIA GPU, Ollama)

Run each step from the repo root. Steps 2 and 4 keep running, so give them their own terminals.

```bash
# 1. model
ollama pull qwen2.5:7b-instruct

# 2. sidecar
cd ml-sidecar
python3 -m venv .venv && . .venv/bin/activate
pip install -r requirements.txt
# optional: use your own logged-in browser session for yt-dlp
# export SCROLLBACK_COOKIES_FROM_BROWSER=firefox
uvicorn main:app --host 127.0.0.1 --port 8001

# 3. web (builds into backend/src/main/resources/static)
cd web && npm install && npm run build

# 4. backend
cd backend && mvn spring-boot:run
```

Open http://127.0.0.1:8080, paste an Instagram or Facebook link, and wait for the note.

API docs (Swagger UI and raw OpenAPI):

- Backend: http://127.0.0.1:8080/api/docs and `/api/openapi`
- Sidecar: http://127.0.0.1:8001/docs and `/openapi.json`. This page loads its scripts from a public
  CDN, so it needs internet. The API itself doesn't.

Phone access without opening any port: `tailscale serve --bg 8080`, then install the PWA from the
HTTPS address Tailscale prints. On Android it appears in the share sheet. On iOS, use a Shortcut
that POSTs the shared URL to `/api/links`.

Memory note for 8 GB VRAM: jobs run one at a time, Whisper is released after each job, and Ollama
is told `keep_alive: 0`, so the two models never sit in VRAM together.

## Roadmap

- [ ] Photo and carousel posts (only posts with audio or video work today)
- [ ] OCR for on-screen text (frame sampling with ffmpeg)
- [ ] Embeddings and semantic search (sqlite-vec)
- [ ] Per-category Markdown "books" and an export folder for Obsidian
- [ ] MCP server so AI clients can query the library
- [ ] Official data-export import (Instagram and Facebook ZIP)
- [ ] Desktop browser extension that walks the Saved page in view of the user
- [ ] Optional anonymized relay for weak devices, public text only
- [x] Licence: MIT (see LICENSE)

## Platform terms

Automated access to Instagram and Facebook can break their terms and can get an account
restricted. Use your own account, low volume, and prefer the official export and one-link-at-a-time
sharing. Have this reviewed before offering it to anyone else.
