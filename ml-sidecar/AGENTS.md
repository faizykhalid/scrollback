# ml-sidecar/AGENTS.md

Python FastAPI that does only what Java can't: yt-dlp, Whisper, OCR. Root rules and KPIs apply.

## Rules

- Stateless. No database, no files kept between requests. Delete temp media in `finally`.
- Never decide privacy. Report what the site said (`availability`, may be `null`) and let the
  backend's `VisibilityGate` decide.
- Never call any network service except the media site being fetched. No model downloads at
  request time; models load lazily and are released after each job to free VRAM.
- Bind to `127.0.0.1`. No auth is needed because nothing else can reach it.
- Keep it one small module until a second endpoint needs shared code. Then split by capability
  (`fetch.py`, `transcribe.py`, `ocr.py`), not by layer.

## Contract with the backend

`POST /extract {url}` returns `{title, caption, availability, transcript}`. Transcript lines are
`[mm:ss] text`. Changing this shape means changing `SidecarClient.ExtractResult` in the same
commit.

## API docs

FastAPI generates them: Swagger UI at `/docs`, raw OpenAPI at `/openapi.json`. Every endpoint has a
`summary`, a typed return model, and a `responses` entry for each error it raises.

## Checks

`python -m unittest` runs `test_main.py`. Downloads and Whisper are mocked, so it needs no network or
GPU. Never write a test that contacts Instagram or Facebook.
