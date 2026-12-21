package dev.scrollback.core;

import java.util.Optional;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class SubmissionService {

  private final UrlPolicy urlPolicy;
  private final ItemRepository repo;
  private final PipelineService pipeline;

  public SubmissionService(UrlPolicy urlPolicy, ItemRepository repo, PipelineService pipeline) {
    this.urlPolicy = urlPolicy;
    this.repo = repo;
    this.pipeline = pipeline;
  }

  public Optional<Item> submit(String rawUrl) {
    return urlPolicy.validate(rawUrl).map(this::saveOnce);
  }

  private Item saveOnce(String url) {
    Optional<Item> existing = repo.findByUrl(url);
    if (existing.isPresent() && existing.get().status() != ItemStatus.FAILED) {
      return existing.get();
    }
    String id = existing.map(Item::id).orElseGet(() -> repo.insert(url));
    repo.markQueued(id);
    Item queued = repo.find(id).orElseThrow();
    pipeline.process(id);
    return queued;
  }

  /** The job queue lives in memory, so a restart would otherwise strand these items forever. */
  @EventListener(ApplicationReadyEvent.class)
  public void resumeUnfinished() {
    repo.findUnfinishedIds().forEach(pipeline::process);
  }
}
