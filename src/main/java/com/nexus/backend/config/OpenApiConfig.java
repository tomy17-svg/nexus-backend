package com.nexus.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos de Swagger y esquema "bearerAuth" para probar endpoints protegidos con el botón Authorize. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI nexusOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Nexus Store API")
                        .version("1.0.0")
                        .description("API REST de Nexus Store (DSY1104 - Desarrollo Fullstack II). "
                                + "Autenticación JWT con roles ADMIN, VENDEDOR y CLIENTE. "
                                + "API v1: /api/v1. Para probar endpoints protegidos: POST /api/v1/auth/login, copia el accessToken "
                                + "y pégalo en el botón Authorize.")
                        .contact(new Contact().name("Equipo Nexus Store")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pega solo el accessToken (sin la palabra Bearer).")));
    }
}
