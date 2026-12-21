package dev.scrollback.core;

import dev.scrollback.clients.SidecarClient;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/** Any future relay step must be gated by {@code visibility.mayLeaveDevice()}. */
@Service
public class PipelineService {

  private static final Logger log = LoggerFactory.getLogger(PipelineService.class);

  private final ItemRepository repo;
  private final SidecarClient sidecar;
  private final NoteDrafter drafter;
  private final VisibilityGate gate;

  public PipelineService(
      ItemRepository repo, SidecarClient sidecar, NoteDrafter drafter, VisibilityGate gate) {
    this.repo = repo;
    this.sidecar = sidecar;
    this.drafter = drafter;
    this.gate = gate;
  }

  @Async
  public void process(String id) {
    try {
      Item item = repo.find(id).orElseThrow();
      repo.markProcessing(id);

      var extracted = sidecar.extract(item.url());
      Visibility visibility = gate.decide(extracted.availability());

      var draft = drafter.draft(extracted);

      String checklist =
          draft.checklist().stream().map(s -> "- [ ] " + s).collect(Collectors.joining("\n"));

      repo.saveResult(
          id,
          extracted.title(),
          draft.category(),
          draft.summary(),
          checklist,
          extracted.transcript(),
          visibility);
    } catch (Exception e) {
      log.warn("Processing failed for item {}", id, e);
      repo.markFailed(id, e.getMessage());
    }
  }
}
