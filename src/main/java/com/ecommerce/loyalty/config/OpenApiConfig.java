package com.ecommerce.loyalty.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Loyalty Point Redemption API")
                        .version("1.0.0")
                        .description("API specification for the E-Commerce Loyalty Points Redemption system. " +
                                "Feature ID: REQ-LR-2026")
                        .contact(new Contact()
                                .name("E-Commerce Platform Team")
                                .email("ecommerce-api@example.com"))
                        .license(new License()
                                .name("Proprietary")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/v1").description("Local Development"),
                        new Server().url("https://api-dev.ecommerce.example.com/v1").description("Development"),
                        new Server().url("https://api-staging.ecommerce.example.com/v1").description("Staging"),
                        new Server().url("https://api.ecommerce.example.com/v1").description("Production")
                ))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token obtained from authentication endpoint"))
                        .addSecuritySchemes("AdminApiKey",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-Admin-API-Key")
                                        .description("Admin API key for privileged operations")));
    }
}