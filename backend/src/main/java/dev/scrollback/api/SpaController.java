package dev.scrollback.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** The PWA share target opens /share?url=... ; serve the single-page app for it. */
@Controller
public class SpaController {

  @GetMapping("/share")
  public String share() {
    return "forward:/index.html";
  }
}
