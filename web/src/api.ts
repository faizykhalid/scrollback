export type Item = {
  id: string;
  url: string;
  title: string | null;
  category: string | null;
  summary: string | null;
  checklist: string | null;
  visibility: "PUBLIC" | "NON_PUBLIC" | "UNKNOWN";
  status: "QUEUED" | "PROCESSING" | "DONE" | "FAILED";
  error: string | null;
  createdAt: string;
};

export async function listItems(): Promise<Item[]> {
  const res = await fetch("/api/items");
  if (!res.ok) throw new Error(`Could not load items (${res.status})`);
  return res.json();
}

export async function addLink(url: string): Promise<Item> {
  const res = await fetch("/api/links", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ url }),
  });
  if (!res.ok) {
    throw new Error(res.status === 400 ? "That link isn't supported yet." : `Save failed (${res.status})`);
  }
  return res.json();
}

/** Share sheets often put the link inside free text, so pull the first URL out. */
export function firstUrl(...parts: (string | null)[]): string | null {
  for (const p of parts) {
    const m = p?.match(/https?:\/\/[^\s]+/);
    if (m) return m[0];
  }
  return null;
}
