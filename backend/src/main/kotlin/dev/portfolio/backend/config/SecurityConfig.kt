package dev.portfolio.backend.config

import dev.portfolio.backend.security.AdminAccountProperties
import dev.portfolio.backend.security.JwtProperties
import dev.portfolio.backend.security.JwtTokenProvider
import dev.portfolio.backend.security.SecurityErrors
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import java.util.Locale

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(JwtProperties::class, AdminAccountProperties::class)
class SecurityConfig {
    @Bean
    fun passwordEncoder(properties: AdminAccountProperties): PasswordEncoder {
        val match = requireNotNull(BCRYPT_HASH.matchEntire(properties.passwordHash)) {
            "Configure ADMIN_PASSWORD_HASH com um hash BCrypt válido."
        }
        // O hash usado pelo provider para e-mails desconhecidos tem o mesmo custo do hash do administrador.
        return BCryptPasswordEncoder(match.groupValues[1].toInt())
    }

    @Bean
    fun userDetailsService(properties: AdminAccountProperties): UserDetailsService {
        val admin = User.withUsername(properties.email.lowercase(Locale.ROOT))
            .password(properties.passwordHash)
            .roles("ADMIN")
            .build()
        return InMemoryUserDetailsManager(admin)
    }

    @Bean
    fun authenticationManager(users: UserDetailsService, passwordEncoder: PasswordEncoder): AuthenticationManager {
        val provider = DaoAuthenticationProvider(users)
        provider.setPasswordEncoder(passwordEncoder)
        return ProviderManager(provider)
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity, tokens: JwtTokenProvider, errors: SecurityErrors): SecurityFilterChain {
        val authorities = JwtGrantedAuthoritiesConverter().apply {
            setAuthoritiesClaimName(JwtTokenProvider.AUTHORITIES_CLAIM)
            setAuthorityPrefix("")
        }
        val converter = JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter(authorities)
        }

        return http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .requestCache { it.disable() }
            .logout { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                    .anyRequest().authenticated()
            }
            .exceptionHandling {
                it.authenticationEntryPoint(errors).accessDeniedHandler(errors)
            }
            .oauth2ResourceServer {
                it.authenticationEntryPoint(errors)
                    .accessDeniedHandler(errors)
                    .jwt { jwt -> jwt.decoder(tokens).jwtAuthenticationConverter(converter) }
            }
            .build()
    }

    private companion object {
        val BCRYPT_HASH = Regex("""\$2[aby]\$(0[4-9]|[12][0-9]|3[01])\$[./A-Za-z0-9]{53}""")
    }
}
