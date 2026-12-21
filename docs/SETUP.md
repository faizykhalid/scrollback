# Try scrollback on your machine

Written for Ubuntu with an NVIDIA GPU. No GPU? See [CPU only](#cpu-only).

## What you need

| Tool | Version | Check | Used for |
| --- | --- | --- | --- |
| Java JDK | 21 or newer | `java -version` | backend |
| Maven | 3.9 or newer | `mvn -version` | backend |
| Node.js | 22.18 or newer | `node --version` | building and testing the web app |
| Python | 3.10 or newer | `python3 --version` | sidecar |
| ffmpeg | any recent | `ffmpeg -version` | media download |
| Ollama | any recent | `ollama --version` | local LLM |
| NVIDIA driver | CUDA 12 capable | `nvidia-smi` | GPU transcription |

Ports used, all on `127.0.0.1`: 8080 (backend and web app), 8001 (sidecar), 11434 (Ollama).

The first run downloads several GB: the LLM, the Whisper model and the CUDA libraries. After that,
the only site scrollback contacts is the one your link points to.

## 1. Install

Run each block from the repo root.

```bash
sudo apt install openjdk-21-jdk maven python3-venv ffmpeg
ollama pull qwen2.5:7b-instruct
```

```bash
cd ml-sidecar
python3 -m venv .venv && . .venv/bin/activate
pip install -r requirements.txt
pip install nvidia-cublas-cu12 "nvidia-cudnn-cu12==9.*"
```

```bash
cd web
npm ci && npm run build
```

Build the web app before starting the backend, because the backend serves the built files.

## 2. Start

Terminal 1, the sidecar:

```bash
cd ml-sidecar && . .venv/bin/activate
packages=$(python3 -c 'import sysconfig; print(sysconfig.get_path("purelib"))')
export LD_LIBRARY_PATH="$packages/nvidia/cublas/lib:$packages/nvidia/cudnn/lib"
uvicorn main:app --host 127.0.0.1 --port 8001
```

Terminal 2, the backend:

```bash
cd backend && mvn spring-boot:run
```

## 3. Check it

```bash
./scripts/smoke-test.sh
```

This confirms everything is running. It doesn't contact Instagram, Facebook or Ollama.

Then try a real link:

1. Open http://127.0.0.1:8080.
2. Paste a link to one public reel where someone speaks. Photo posts don't work yet.
3. Wait for `done`. The first job is slow because Whisper downloads its model.
4. Compare the checklist with the video. Every step should really be in it.

## Settings

Set these before starting the process they belong to.

| Variable | Default | Process | Meaning |
| --- | --- | --- | --- |
| `SCROLLBACK_WHISPER_MODEL` | `medium` | sidecar | `small` is faster and less accurate |
| `SCROLLBACK_WHISPER_DEVICE` | `cuda` | sidecar | `cuda` or `cpu` |
| `SCROLLBACK_WHISPER_COMPUTE` | `int8_float16` | sidecar | use `int8` on CPU |
| `SCROLLBACK_COOKIES_FROM_BROWSER` | not set | sidecar | `firefox` or `chrome`: download with your logged-in session |
| `SPRING_AI_OLLAMA_CHAT_MODEL` | `qwen2.5:7b-instruct` | backend | any model you have pulled in Ollama |

Leave the cookies setting off until a link fails without it. It makes downloads happen as you, and
Meta can restrict accounts for automated access, so keep the volume low.

### CPU only

Skip the two `nvidia` packages and the `LD_LIBRARY_PATH` lines, then start the sidecar with:

```bash
export SCROLLBACK_WHISPER_DEVICE=cpu SCROLLBACK_WHISPER_COMPUTE=int8 SCROLLBACK_WHISPER_MODEL=small
```

## Run the tests

```bash
(cd backend && mvn test)
(cd ml-sidecar && . .venv/bin/activate && python -m unittest)
(cd web && npm test && npm run build)
```

CI runs the same tests on every push, then starts everything together and runs the smoke test. It
doesn't cover real downloads, Whisper or the LLM. Those need your machine.

## If something goes wrong

| You see | Try |
| --- | --- |
| `Library libcublas.so.12 is not found` | Set `LD_LIBRARY_PATH` in the sidecar's terminal, then restart it |
| `CUDA out of memory` | Close other GPU apps, or use `SCROLLBACK_WHISPER_MODEL=small` |
| `fetch failed` with a login message | The post isn't public, or the site wants a login. See the cookies setting |
| `fetch failed` on every link | `pip install -U yt-dlp`, because sites change often |
| `Connection refused` on 11434 | Start Ollama with `ollama serve` |
| Page not found at port 8080 | Build the web app, then restart the backend |

To retry a failed link, submit it again. To delete all saved data, stop the backend and remove
`backend/data/`.
