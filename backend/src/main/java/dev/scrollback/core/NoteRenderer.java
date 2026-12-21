package dev.scrollback.core;

import org.springframework.stereotype.Component;

@Component
public class NoteRenderer {

  public String render(Item item) {
    StringBuilder sb = new StringBuilder();
    sb.append("---\n");
    sb.append("source: ").append(item.url()).append('\n');
    sb.append("category: ").append(nz(item.category())).append('\n');
    sb.append("visibility: ").append(item.visibility()).append('\n');
    sb.append("saved: ").append(item.createdAt()).append('\n');
    sb.append("---\n\n");
    sb.append("# ").append(item.title() == null || item.title().isBlank() ? "Untitled" : item.title()).append("\n\n");
    if (item.summary() != null && !item.summary().isBlank()) {
      sb.append(item.summary()).append("\n\n");
    }
    if (item.checklist() != null && !item.checklist().isBlank()) {
      sb.append("## Checklist\n\n").append(item.checklist()).append("\n");
    }
    return sb.toString();
  }

  private static String nz(String s) {
    return s == null ? "" : s;
  }
}
