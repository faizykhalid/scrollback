"""scrollback ML sidecar: yt-dlp fetch, faster-whisper transcription, OCR.

Only the Spring Boot backend should call this. It binds to loopback by default.
Heavy imports are lazy so the service starts (and /health works) before models are installed.
"""

import os
import shutil
import tempfile
from functools import lru_cache
from pathlib import Path

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(
    title="scrollback sidecar API",
    version="0.1.0",
    description="Internal API. Only the scrollback backend should call it.",
)

WHISPER_MODEL = os.getenv("SCROLLBACK_WHISPER_MODEL", "medium")
WHISPER_DEVICE = os.getenv("SCROLLBACK_WHISPER_DEVICE", "cuda")
WHISPER_COMPUTE = os.getenv("SCROLLBACK_WHISPER_COMPUTE", "int8_float16")
COOKIES_BROWSER = os.getenv("SCROLLBACK_COOKIES_FROM_BROWSER")


class ExtractRequest(BaseModel):
    url: str = Field(examples=["https://www.instagram.com/reel/abc/"])


class Health(BaseModel):
    ok: bool
    whisper_model: str
    device: str


class ExtractResponse(BaseModel):
    title: str | None = None
    caption: str | None = None
    availability: str | None = Field(
        default=None,
        description="Who can see the post, as reported by yt-dlp: public, private, needs_auth, "
        "subscriber_only, premium_only or unlisted. Null means unknown; treat it as private.",
    )
    transcript: str = Field(default="", description="One `[mm:ss] text` line per spoken segment")


@lru_cache(maxsize=1)
def _whisper():
    from faster_whisper import WhisperModel

    return WhisperModel(WHISPER_MODEL, device=WHISPER_DEVICE, compute_type=WHISPER_COMPUTE)


def _release_whisper() -> None:
    """Free VRAM so Ollama can load its model next."""
    _whisper.cache_clear()
    try:
        import gc

        gc.collect()
        import torch  # optional

        torch.cuda.empty_cache()
    except Exception:
        pass


def _timestamp(seconds: float) -> str:
    s = int(seconds)
    return f"{s // 60:02d}:{s % 60:02d}"


def _download(url: str, workdir: Path) -> dict:
    from yt_dlp import YoutubeDL

    opts = {
        "format": "bestaudio/best",
        "outtmpl": str(workdir / "%(id)s.%(ext)s"),
        "quiet": True,
        "noplaylist": True,
        "retries": 2,
        # Be gentle with the platform: one request stream, small sleeps.
        "sleep_interval": 2,
        "max_sleep_interval": 6,
    }
    if COOKIES_BROWSER:
        opts["cookiesfrombrowser"] = (COOKIES_BROWSER,)
    with YoutubeDL(opts) as ydl:
        info = ydl.extract_info(url, download=True)
        path = Path(ydl.prepare_filename(info))
    return {"info": info, "path": path}


@app.get("/health", summary="Check that the sidecar is running")
def health() -> Health:
    return Health(ok=True, whisper_model=WHISPER_MODEL, device=WHISPER_DEVICE)


@app.post(
    "/extract",
    summary="Download a post and transcribe its audio",
    description="Can take minutes. The downloaded media is deleted before the response is sent.",
    responses={502: {"description": "The post could not be downloaded"}},
)
def extract(req: ExtractRequest) -> ExtractResponse:
    workdir = Path(tempfile.mkdtemp(prefix="scrollback-"))
    try:
        try:
            result = _download(req.url, workdir)
        except Exception as exc:  # yt-dlp raises many types
            raise HTTPException(status_code=502, detail=f"fetch failed: {exc}") from exc

        info = result["info"]
        segments, _ = _whisper().transcribe(str(result["path"]), vad_filter=True)
        lines = [f"[{_timestamp(s.start)}] {s.text.strip()}" for s in segments]

        # TODO: sample frames with ffmpeg and OCR on-screen text (many reels have no speech).
        return ExtractResponse(
            title=info.get("title"),
            caption=info.get("description"),
            availability=info.get("availability"),
            transcript="\n".join(lines),
        )
    finally:
        # Never keep downloaded media.
        shutil.rmtree(workdir, ignore_errors=True)
        _release_whisper()
