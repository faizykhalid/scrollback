package dev.scrollback.api;

import dev.scrollback.core.Item;
import dev.scrollback.core.ItemRepository;
import dev.scrollback.core.NoteRenderer;
import dev.scrollback.core.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@Tag(name = "Saved items", description = "Submit links and read the notes made from them")
public class ItemController {

  public record LinkRequest(@NotBlank String url) {}

  private final SubmissionService submissions;
  private final ItemRepository repo;
  private final NoteRenderer renderer;

  public ItemController(
      SubmissionService submissions, ItemRepository repo, NoteRenderer renderer) {
    this.submissions = submissions;
    this.repo = repo;
    this.renderer = renderer;
  }

  @PostMapping("/links")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(
      summary = "Save a link",
      description = "Queues the link. A known link returns its existing item; a failed one retries.")
  @ApiResponse(responseCode = "202", description = "Saved", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Unsupported link", content = @Content)
  public Item add(@Valid @RequestBody LinkRequest request) {
    return submissions
        .submit(request.url())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link is not supported"));
  }

  @GetMapping("/items")
  @Operation(summary = "List the 500 newest items")
  public List<Item> list() {
    return repo.list();
  }

  @GetMapping("/items/{id}")
  @Operation(summary = "Get one item")
  @ApiResponse(responseCode = "200", description = "Found", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "No such item", content = @Content)
  public Item get(@PathVariable String id) {
    return repo.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @GetMapping(value = "/items/{id}/markdown", produces = MediaType.TEXT_MARKDOWN_VALUE)
  @Operation(summary = "Get one item as a Markdown note")
  @ApiResponse(responseCode = "200", description = "Found", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "No such item", content = @Content)
  public String markdown(@PathVariable String id) {
    return renderer.render(get(id));
  }
}
