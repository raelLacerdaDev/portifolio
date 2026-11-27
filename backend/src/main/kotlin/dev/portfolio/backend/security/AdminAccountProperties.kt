package dev.portfolio.backend.security

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties("auth.admin")
@Validated
class AdminAccountProperties(
    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    val email: String,
    val passwordHash: String,
)
