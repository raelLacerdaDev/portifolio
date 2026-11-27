package dev.portfolio.backend.security

import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwtIssuerValidator
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

@Component
class JwtTokenProvider(private val properties: JwtProperties) : JwtDecoder {
    init {
        require(properties.expiration >= Duration.ofSeconds(1)) { "jwt.expiration deve ser de pelo menos um segundo." }
        require(properties.issuer.isNotBlank() && properties.audience.isNotBlank()) {
            "Configure jwt.issuer e jwt.audience."
        }
    }

    private val key = signingKey(properties.secret)
    private val encoder = NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build()
    private val decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build().apply {
        setJwtValidator(
            DelegatingOAuth2TokenValidator(
                JwtTimestampValidator(Duration.ZERO),
                JwtIssuerValidator(properties.issuer),
                OAuth2TokenValidator<Jwt> { jwt ->
                    if (!jwt.subject.isNullOrBlank() && jwt.expiresAt != null &&
                        properties.audience in jwt.audience.orEmpty()
                    ) {
                        OAuth2TokenValidatorResult.success()
                    } else {
                        OAuth2TokenValidatorResult.failure(OAuth2Error("invalid_token"))
                    }
                },
            ),
        )
    }

    fun issue(authentication: Authentication): Jwt {
        require(authentication.isAuthenticated && authentication !is AnonymousAuthenticationToken) {
            "A emissão do token exige uma identidade autenticada."
        }
        val now = Instant.now().truncatedTo(ChronoUnit.SECONDS)
        val roles = authentication.authorities.mapNotNull { it.authority }
            .filter { it.startsWith("ROLE_") }
            .distinct()
            .sorted()
        val claims = JwtClaimsSet.builder()
            .id(UUID.randomUUID().toString())
            .issuer(properties.issuer)
            .audience(listOf(properties.audience))
            .subject(authentication.name)
            .issuedAt(now)
            .notBefore(now)
            .expiresAt(now.plusSeconds(properties.expiration.seconds))
            .claim(AUTHORITIES_CLAIM, roles)
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build()
        return encoder.encode(JwtEncoderParameters.from(header, claims))
    }

    override fun decode(token: String): Jwt = decoder.decode(token)

    private fun signingKey(encoded: String): SecretKeySpec {
        val bytes = try {
            Base64.getDecoder().decode(encoded)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException(KEY_ERROR)
        }
        require(bytes.size >= 32) { KEY_ERROR }
        return SecretKeySpec(bytes, "HmacSHA256")
    }

    companion object {
        internal const val AUTHORITIES_CLAIM = "authorities"
        private const val KEY_ERROR = "Configure JWT_SECRET em Base64 com pelo menos 32 bytes aleatórios."
    }
}
