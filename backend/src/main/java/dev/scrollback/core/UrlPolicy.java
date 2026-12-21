package dev.scrollback.core;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Only http(s) links on the allow-list are accepted, so the fetcher can't be pointed elsewhere. */
@Component
public class UrlPolicy {

  private final ScrollbackProperties props;

  public UrlPolicy(ScrollbackProperties props) {
    this.props = props;
  }

  public Optional<String> validate(String raw) {
    if (raw == null || raw.isBlank()) {
      return Optional.empty();
    }
    try {
      URI uri = URI.create(raw.trim());
      String scheme = uri.getScheme();
      String host = uri.getHost();
      if (scheme == null || host == null) {
        return Optional.empty();
      }
      if (!scheme.equalsIgnoreCase("https") && !scheme.equalsIgnoreCase("http")) {
        return Optional.empty();
      }
      if (uri.getUserInfo() != null) {
        return Optional.empty();
      }
      boolean allowed =
          props.allowedHosts().stream().anyMatch(h -> h.equalsIgnoreCase(host.toLowerCase(Locale.ROOT)));
      return allowed ? Optional.of(uri.toString()) : Optional.empty();
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }
}
