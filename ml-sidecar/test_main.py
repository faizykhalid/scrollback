import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import MagicMock, patch

from fastapi import HTTPException

import main

REQUEST = main.ExtractRequest(url="https://www.instagram.com/reel/abc/")


class TimestampTest(unittest.TestCase):
    def test_formats_minutes_and_seconds(self):
        self.assertEqual(main._timestamp(65.9), "01:05")


class ExtractTest(unittest.TestCase):
    @patch("main._whisper")
    @patch("main._download")
    def test_returns_transcript_and_deletes_media(self, download, whisper):
        def fake_download(url: str, workdir: Path) -> dict:
            self.media = workdir / "video.mp4"
            self.media.touch()
            return {"info": {"title": "Soup", "availability": "public"}, "path": self.media}

        download.side_effect = fake_download
        segments = [SimpleNamespace(start=5, text=" Chop onions ")]
        whisper.return_value.transcribe.return_value = (segments, MagicMock())

        result = main.extract(REQUEST)

        self.assertEqual(result.transcript, "[00:05] Chop onions")
        self.assertEqual(result.availability, "public")
        self.assertFalse(self.media.exists())

    @patch("main._download", side_effect=RuntimeError("login required"))
    def test_reports_failed_download_as_502(self, download):
        with self.assertRaises(HTTPException) as raised:
            main.extract(REQUEST)
        self.assertEqual(raised.exception.status_code, 502)


if __name__ == "__main__":
    unittest.main()
