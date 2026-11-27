package dev.portfolio.backend.config

import dev.portfolio.backend.security.ADMIN_AUTHORITY
import dev.portfolio.backend.security.SecurityErrors
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.security.core.context.SecurityContextHolder

@Configuration(proxyBeanMethods = false)
class PortfolioAuthorizationConfig {
    @Bean
    @ConditionalOnMissingBean(PortfolioWriteAuthorization::class)
    fun portfolioWriteAuthorization(): PortfolioWriteAuthorization = PortfolioWriteAuthorization { _, _ ->
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication == null || !authentication.isAuthenticated || authentication is AnonymousAuthenticationToken) {
            throw InsufficientAuthenticationException(SecurityErrors.AUTHENTICATION_REQUIRED)
        }
        if (authentication.authorities.none { it.authority == ADMIN_AUTHORITY }) {
            throw AccessDeniedException(SecurityErrors.ACCESS_DENIED)
        }
    }
}
