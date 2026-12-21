package dev.scrollback.clients;

import dev.scrollback.core.ScrollbackProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SidecarClient {

  public record ExtractResult(
      String title, String caption, String availability, String transcript) {}

  private final RestClient rest;

  public SidecarClient(ScrollbackProperties props) {
    // Java offers an HTTP/2 upgrade by default, and uvicorn then drops the request body.
    var httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    var factory = new JdkClientHttpRequestFactory(httpClient);
    factory.setReadTimeout(Duration.ofMinutes(15));
    this.rest = RestClient.builder().baseUrl(props.sidecarUrl()).requestFactory(factory).build();
  }

  public ExtractResult extract(String url) {
    return rest.post()
        .uri("/extract")
        .body(new ExtractRequest(url))
        .retrieve()
        .body(ExtractResult.class);
  }

  public record ExtractRequest(String url) {}
}
