package dev.scrollback.core;

import org.springframework.stereotype.Component;

/** Fail-closed mapping from what the extractor reported to a {@link Visibility}. */
@Component
public class VisibilityGate {

  public Visibility decide(String availability) {
    if (availability == null) {
      return Visibility.UNKNOWN;
    }
    return switch (availability.trim().toLowerCase()) {
      case "public" -> Visibility.PUBLIC;
      case "private", "needs_auth", "subscriber_only", "premium_only", "unlisted" ->
          Visibility.NON_PUBLIC;
      default -> Visibility.UNKNOWN;
    };
  }
}
