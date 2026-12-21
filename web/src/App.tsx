import { useCallback, useEffect, useState } from "react";
import { addLink, firstUrl, listItems, type Item } from "./api";

export default function App() {
  const [items, setItems] = useState<Item[]>([]);
  const [url, setUrl] = useState("");
  const [message, setMessage] = useState<string | null>(null);

  const hasUnfinished = items.some((i) => i.status === "QUEUED" || i.status === "PROCESSING");

  const refresh = useCallback(async () => {
    try {
      setItems(await listItems());
    } catch (e) {
      setMessage((e as Error).message);
    }
  }, []);

  const save = useCallback(
    async (link: string) => {
      setMessage(null);
      try {
        await addLink(link);
        setUrl("");
        await refresh();
      } catch (e) {
        setMessage((e as Error).message);
      }
    },
    [refresh],
  );

  useEffect(() => {
    if (window.location.pathname !== "/share") return;
    const q = new URLSearchParams(window.location.search);
    const shared = firstUrl(q.get("url"), q.get("text"), q.get("title"));
    window.history.replaceState(null, "", "/");
    if (shared) void save(shared);
    else setMessage("No link found in what was shared.");
  }, [save]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  useEffect(() => {
    if (!hasUnfinished) return;
    const timer = setInterval(() => void refresh(), 4000);
    return () => clearInterval(timer);
  }, [hasUnfinished, refresh]);

  return (
    <main>
      <h1>scrollback</h1>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (url.trim()) void save(url.trim());
        }}
      >
        <input
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="Paste an Instagram or Facebook link"
          inputMode="url"
          aria-label="Link to save"
        />
        <button type="submit">Save</button>
      </form>
      {message && <p className="error">{message}</p>}

      <ul>
        {items.map((i) => (
          <li key={i.id}>
            <div className="row">
              <strong>{i.title ?? i.url}</strong>
              <span className={`pill ${i.status.toLowerCase()}`}>{i.status.toLowerCase()}</span>
            </div>
            {i.category && <small>{i.category}</small>}
            {i.summary && <p>{i.summary}</p>}
            {i.checklist && <pre>{i.checklist}</pre>}
            {i.error && <p className="error">{i.error}</p>}
            {i.status === "DONE" && (
              <a href={`/api/items/${i.id}/markdown`} target="_blank" rel="noreferrer">
                Open as Markdown
              </a>
            )}
          </li>
        ))}
      </ul>
    </main>
  );
}
