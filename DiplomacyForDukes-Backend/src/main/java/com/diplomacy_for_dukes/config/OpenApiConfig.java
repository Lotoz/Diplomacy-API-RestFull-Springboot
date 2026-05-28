package com.diplomacy_for_dukes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;
import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("Diplomacy - API")
                        .version("1.0.0")
                        .description("Based in the original Diplomacy game. Developed with Spring Boot.")
                        .license(new License() // Preguntar sobre licencia
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))

                // Servidores
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Host")
                ))

                // Token
                .addSecurityItem(new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME))

                // JWT
                .schemaRequirement(
                        SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                );
    }

    @Bean
    public OpenApiCustomizer sortTagsCustomizer() {
        return openApi -> {
            // Orden personalizado
            List<String> order = List.of(
                    "Auth Controller",
                    "Home Controller",
                    "Game Controller",
                    "Player Controller",
                    "Turn Controller",
                    "Map Controller",
                    "Round Controller"
            );

            // Forzamos a Swagger a usar este orden
            if (openApi.getTags() != null) {
                openApi.getTags().sort(Comparator.comparingInt(tag -> {
                    int index = order.indexOf(tag.getName());
                    // Si en un futuro se agrega un controlador y no se controla en la lista, esto lo pondra a final
                    return index == -1 ? 999 : index;
                }));
            }
        };
    }
}