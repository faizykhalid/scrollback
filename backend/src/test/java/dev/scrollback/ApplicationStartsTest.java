package dev.scrollback;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.web.client.RestClient;

@SpringBootTest(
    webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:sqlite::memory:")
class ApplicationStartsTest {

  @Value("${local.server.port}")
  int port;

  @Test
  void servesOpenApiDocument() {
    String document =
        RestClient.create("http://127.0.0.1:" + port)
            .get()
            .uri("/api/openapi")
            .retrieve()
            .body(String.class);

    assertTrue(document.contains("Save a link"));
  }
}
