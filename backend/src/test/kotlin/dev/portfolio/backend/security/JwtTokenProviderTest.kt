package dev.portfolio.backend.security

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.time.Duration
import java.time.Instant
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

class JwtTokenProviderTest {
    private val secret = ByteArray(64) { (it + 1).toByte() }
    private val ttl = Duration.ofMinutes(15)
    private val issuer = "portfolio-test"
    private val audience = "portfolio-test-api"
    private val provider = JwtTokenProvider(JwtProperties(Base64.getEncoder().encodeToString(secret), ttl, issuer, audience))

    @Test
    fun `token preserva identidade autoridades e prazo e pode ser validado pelo resource server`() {
        val authentication = UsernamePasswordAuthenticationToken.authenticated(
            "admin@example.com", null, listOf(
                SimpleGrantedAuthority(ADMIN_AUTHORITY),
                SimpleGrantedAuthority("FACTOR_PASSWORD"),
            ),
        )

        val issued = provider.issue(authentication)
        val decoded = provider.decode(issued.tokenValue)

        assertThat(decoded.subject).isEqualTo("admin@example.com")
        assertThat(decoded.claims["iss"].toString()).isEqualTo(issuer)
        assertThat(decoded.audience).containsExactly(audience)
        assertThat(decoded.getClaimAsStringList(JwtTokenProvider.AUTHORITIES_CLAIM)).containsExactly(ADMIN_AUTHORITY)
        assertThat(decoded.id).isNotBlank()
        assertThat(Duration.between(decoded.issuedAt, decoded.expiresAt)).isEqualTo(ttl)
        assertThat(decoded.headers["alg"]).isEqualTo("HS256")
        assertThat(decoded.claims).doesNotContainKeys("password", "credentials")
    }

    @Test
    fun `token expirado e token ainda nao valido sao rejeitados`() {
        val now = Instant.now()
        assertRejected(signed { issuedAt(now.minusSeconds(90)); expiresAt(now.minusSeconds(10)) })
        assertRejected(signed { notBefore(now.plusSeconds(90)); expiresAt(now.plusSeconds(120)) })
    }

    @Test
    fun `assinatura de outra chave e algoritmo diferente sao rejeitados`() {
        assertRejected(signed(key = ByteArray(64) { 42 }))
        assertRejected(signed(algorithm = MacAlgorithm.HS512))
    }

    @Test
    fun `emissor audiencia e claims obrigatorios sao validados`() {
        assertRejected(signed { issuer("outro-emissor") })
        assertRejected(signed { audience(listOf("outra-api")) })
        assertRejected(signed { subject("") })
        assertRejected(signed { claims { it.remove("exp") } })
    }

    @Test
    fun `configuracao invalida falha e identidades nao autenticadas nao emitem token`() {
        listOf("não é Base64", Base64.getEncoder().encodeToString(ByteArray(31))).forEach { invalid ->
            assertThatThrownBy { JwtTokenProvider(JwtProperties(invalid, ttl, issuer, audience)) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("JWT_SECRET")
        }
        assertThatThrownBy { provider.issue(UsernamePasswordAuthenticationToken.unauthenticated("user", "senha")) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    private fun signed(
        key: ByteArray = secret,
        algorithm: MacAlgorithm = MacAlgorithm.HS256,
        customize: JwtClaimsSet.Builder.() -> Unit = {},
    ): String {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .audience(listOf(audience))
            .subject("admin@example.com")
            .issuedAt(now.minusSeconds(30))
            .expiresAt(now.plusSeconds(60))
            .apply(customize)
            .build()
        val hmac = if (algorithm == MacAlgorithm.HS512) "HmacSHA512" else "HmacSHA256"
        val encoder = NimbusJwtEncoder.withSecretKey(SecretKeySpec(key, hmac)).algorithm(algorithm).build()
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(algorithm).type("JWT").build(), claims)).tokenValue
    }

    private fun assertRejected(token: String) {
        assertThatThrownBy { provider.decode(token) }.isInstanceOf(JwtException::class.java)
    }
}
