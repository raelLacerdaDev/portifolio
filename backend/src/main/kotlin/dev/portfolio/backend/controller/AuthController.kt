package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.LoginRequest
import dev.portfolio.backend.dto.response.AuthenticatedUserResponse
import dev.portfolio.backend.dto.response.LoginResponse
import dev.portfolio.backend.security.JwtTokenProvider
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.CacheControl
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration
import java.util.Locale

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val tokens: JwtTokenProvider,
) {
    @PostMapping("/login")
    @Operation(summary = "Autenticar com e-mail e senha e obter um token Bearer")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val credentials = UsernamePasswordAuthenticationToken.unauthenticated(
            request.email.lowercase(Locale.ROOT),
            request.password,
        )
        val token = tokens.issue(authenticationManager.authenticate(credentials))
        val response = LoginResponse(
            accessToken = token.tokenValue,
            tokenType = "Bearer",
            expiresIn = Duration.between(checkNotNull(token.issuedAt), checkNotNull(token.expiresAt)).seconds,
            user = AuthenticatedUserResponse(
                email = checkNotNull(token.subject),
                authorities = token.getClaimAsStringList(JwtTokenProvider.AUTHORITIES_CLAIM).orEmpty(),
            ),
        )
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(response)
    }
}
