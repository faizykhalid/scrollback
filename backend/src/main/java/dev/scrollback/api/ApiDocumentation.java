package dev.scrollback.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/** The relative server URL keeps "Try it out" working on both localhost and Tailscale. */
@Configuration
@OpenAPIDefinition(
    info = @Info(title = "scrollback API", version = "0.1.0"),
    servers = @Server(url = "/"))
public class ApiDocumentation {}
