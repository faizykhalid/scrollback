package dev.scrollback.core;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ItemRepository {

  private final JdbcClient jdbc;

  public ItemRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public Optional<Item> findByUrl(String url) {
    return jdbc.sql("SELECT * FROM items WHERE url = :url LIMIT 1")
        .param("url", url)
        .query(this::map)
        .optional();
  }

  public String insert(String url) {
    String id = UUID.randomUUID().toString();
    jdbc.sql(
            "INSERT INTO items(id, url, visibility, status, created_at)"
                + " VALUES(:id, :url, 'UNKNOWN', 'QUEUED', :ts)")
        .param("id", id)
        .param("url", url)
        .param("ts", Instant.now().toString())
        .update();
    return id;
  }

  public Optional<Item> find(String id) {
    return jdbc.sql("SELECT * FROM items WHERE id = :id")
        .param("id", id)
        .query(this::map)
        .optional();
  }

  public List<Item> list() {
    return jdbc.sql("SELECT * FROM items ORDER BY created_at DESC LIMIT 500")
        .query(this::map)
        .list();
  }

  public List<String> findUnfinishedIds() {
    return jdbc.sql(
            "SELECT id FROM items WHERE status IN ('QUEUED', 'PROCESSING') ORDER BY created_at")
        .query(String.class)
        .list();
  }

  public void markQueued(String id) {
    jdbc.sql("UPDATE items SET status = 'QUEUED', error = NULL WHERE id = :id")
        .param("id", id)
        .update();
  }

  public void markProcessing(String id) {
    jdbc.sql("UPDATE items SET status = 'PROCESSING', error = NULL WHERE id = :id")
        .param("id", id)
        .update();
  }

  public void saveResult(
      String id,
      String title,
      String category,
      String summary,
      String checklist,
      String transcript,
      Visibility visibility) {
    jdbc.sql(
            "UPDATE items SET title = :title, category = :category, summary = :summary,"
                + " checklist = :checklist, transcript = :transcript, visibility = :vis,"
                + " status = 'DONE', error = NULL WHERE id = :id")
        .param("id", id)
        .param("title", title)
        .param("category", category)
        .param("summary", summary)
        .param("checklist", checklist)
        .param("transcript", transcript)
        .param("vis", visibility.name())
        .update();
  }

  public void markFailed(String id, String error) {
    jdbc.sql("UPDATE items SET status = 'FAILED', error = :error WHERE id = :id")
        .param("id", id)
        .param("error", error)
        .update();
  }

  private Item map(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
    return new Item(
        rs.getString("id"),
        rs.getString("url"),
        rs.getString("title"),
        rs.getString("category"),
        rs.getString("summary"),
        rs.getString("checklist"),
        rs.getString("transcript"),
        Visibility.valueOf(rs.getString("visibility")),
        ItemStatus.valueOf(rs.getString("status")),
        rs.getString("error"),
        rs.getString("created_at"));
  }
}
