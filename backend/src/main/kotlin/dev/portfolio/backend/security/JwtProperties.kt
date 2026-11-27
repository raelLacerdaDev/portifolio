package dev.portfolio.backend.security

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("jwt")
class JwtProperties(
    val secret: String,
    val expiration: Duration,
    val issuer: String,
    val audience: String,
)
