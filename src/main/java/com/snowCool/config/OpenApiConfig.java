package com.snowCool.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;

@Configuration
@OpenAPIDefinition(
    info = @Info(title = "SnowCool API", version = "v1", description = "SnowCool Inventory APIs"),
    servers = {@Server(url = "/", description = "Default Server")}
//    security = {@SecurityRequirement(name = "bearerAuth")}
    
)

public class OpenApiConfig {
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
            .group("v1")
            .packagesToScan("com.snowCool.controller")
            .pathsToMatch("/api/**")
            .build();
    }
}
