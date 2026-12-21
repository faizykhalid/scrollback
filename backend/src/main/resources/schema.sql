CREATE TABLE IF NOT EXISTS items (
  id          TEXT PRIMARY KEY,
  url         TEXT NOT NULL,
  title       TEXT,
  category    TEXT,
  summary     TEXT,
  checklist   TEXT,
  transcript  TEXT,
  visibility  TEXT NOT NULL DEFAULT 'UNKNOWN',
  status      TEXT NOT NULL DEFAULT 'QUEUED',
  error       TEXT,
  created_at  TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_items_status ON items(status);
CREATE INDEX IF NOT EXISTS idx_items_category ON items(category);
