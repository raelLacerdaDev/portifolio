package dev.portfolio.backend.config

import dev.portfolio.backend.service.PortfolioWriteAuthorization
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class PortfolioAuthorizationConfig {
    @Bean
    @ConditionalOnMissingBean(PortfolioWriteAuthorization::class)
    fun portfolioWriteAuthorization(): PortfolioWriteAuthorization {
        // Ponto de integração para escopos e propriedade quando OAuth2 for conectado.
        return PortfolioWriteAuthorization { _, _ -> }
    }
}
