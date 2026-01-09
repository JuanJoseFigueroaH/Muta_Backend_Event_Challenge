package com.muta.eventchallenge.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mutaEventChallengeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Muta Backend Event Challenge API")
                        .description("API for managing operational events in a recyclable materials logistics traceability platform. " +
                                   "Implements hexagonal architecture, CQRS, reactive programming, and circuit breaker patterns.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Muta Development Team")
                                .email("dev@muta.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server"),
                        new Server()
                                .url("http://localhost:8080")
                                .description("Docker container server")
                ));
    }
}
