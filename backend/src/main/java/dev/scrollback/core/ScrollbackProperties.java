package dev.scrollback.core;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("scrollback")
public record ScrollbackProperties(
    String sidecarUrl,
    List<String> allowedHosts,
    List<String> categories) {}
