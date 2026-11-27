package dev.portfolio.backend.config

import dev.portfolio.backend.security.BEARER_SCHEME
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class OpenApiConfig {
    @Bean
    fun portfolioOpenApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("API do Portfólio Dinâmico")
                .description("Recursos públicos do portfólio e operações de gerenciamento.")
                .version("1.0"),
        )
        .components(
            Components().addSecuritySchemes(
                BEARER_SCHEME,
                SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"),
            ),
        )
}
