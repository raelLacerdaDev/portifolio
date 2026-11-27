package dev.portfolio.backend.security

import dev.portfolio.backend.exception.ApiError
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
class SecurityErrors(private val mapper: JsonMapper) : AuthenticationEntryPoint, AccessDeniedHandler {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BEARER_CHALLENGE)
        write(request, response, HttpStatus.UNAUTHORIZED, AUTHENTICATION_REQUIRED)
    }

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException,
    ) {
        write(request, response, HttpStatus.FORBIDDEN, ACCESS_DENIED)
    }

    private fun write(
        request: HttpServletRequest,
        response: HttpServletResponse,
        status: HttpStatus,
        message: String,
    ) {
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        mapper.writeValue(response.outputStream, ApiError.of(status, message, request.requestURI))
    }

    companion object {
        internal const val BEARER_CHALLENGE = "Bearer"
        internal const val AUTHENTICATION_REQUIRED = "Autenticação necessária."
        internal const val INVALID_CREDENTIALS = "Credenciais inválidas."
        internal const val ACCESS_DENIED = "Acesso negado."
    }
}
