# Privacy model

Three tiers. Code must not move data to a lower-trust tier.

| Tier | What | Rule |
| --- | --- | --- |
| Never leaves the device | Credentials, cookies, profile data, screen frames, private or friends-only posts, anything with unknown visibility | No network path out. Not even to the relay. |
| On device | Public posts, transcripts, summaries, checklists, embeddings | Default. Stored in local SQLite and Markdown. |
| Anonymized relay (optional, not built) | Public text only, from devices too weak to run the models | No account IDs, no URLs from the user's session, batched, behind a proxy, payload shown to the user first, can be switched off |

## Rules for contributors

- `Visibility.mayLeaveDevice()` is the only gate for anything that could leave the device.
- Unknown is private. New availability values from the extractor map to `UNKNOWN`.
- The saved list is itself personal data. Never send URLs from a user's saved list to a server.
- Delete downloaded media as soon as it has been transcribed.
- The backend binds to loopback. Expose it with Tailscale, not by opening a port.
- Only allow-listed hosts are accepted for fetching (`scrollback.allowed-hosts`).
