package dev.scrollback.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class UrlPolicyTest {

  private final UrlPolicy policy =
      new UrlPolicy(
          new ScrollbackProperties(
              "http://sidecar", List.of("www.instagram.com", "fb.watch"), List.of()));

  @Test
  void acceptsAllowListedHosts() {
    assertTrue(policy.validate("https://www.instagram.com/reel/abc/").isPresent());
    assertTrue(policy.validate("https://fb.watch/xyz").isPresent());
  }

  @Test
  void rejectsEverythingElse() {
    assertFalse(policy.validate("https://evil.example/reel/abc").isPresent());
    assertFalse(policy.validate("file:///etc/passwd").isPresent());
    assertFalse(policy.validate("http://127.0.0.1:8080/api/items").isPresent());
    assertFalse(policy.validate("https://user:pw@www.instagram.com/p/1").isPresent());
    assertFalse(policy.validate("not a url").isPresent());
    assertFalse(policy.validate("").isPresent());
    assertFalse(policy.validate(null).isPresent());
  }
}
