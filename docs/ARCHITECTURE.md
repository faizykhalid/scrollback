# Architecture

```
 share sheet / paste / (later) export import / extension
                      |
                      v
        POST /api/links  (UrlPolicy: http(s) + allow-listed host only)
                      |
                      v
              SQLite  items  (QUEUED)
                      |
        PipelineService (one job at a time)
                      |
      +---------------+----------------+
      v                                v
 ml-sidecar /extract              NoteDrafter (Spring AI -> Ollama)
 yt-dlp -> faster-whisper         category + summary + checklist
 (media deleted after)            (JSON, grounded in the transcript)
      |                                ^
      +--> VisibilityGate --> stored --+
                      |
                      v
        NoteRenderer -> Markdown note with `- [ ]` checklist
```

## Design choices

- Spring AI talks to Ollama and maps the reply onto a record. The prompt, the categories and the
  fallback stay in `NoteDrafter`, because they are business logic.
- springdoc generates the OpenAPI document from the controllers, so docs can't drift from code.
- The queue is in memory. SQLite is the source of truth, and unfinished items resume on startup.
- Java owns orchestration, storage and the API. Python is only for what Java can't do well:
  yt-dlp, Whisper and OCR.
- The PWA is built into the backend's static folder, so there is one process to run and no
  third-party host. PWAs need HTTPS to install, which `tailscale serve` provides.
- A single-thread executor serializes jobs so Whisper and the LLM don't compete for VRAM.
- Checklist items carry transcript timestamps so wrong or invented steps are easy to spot.
