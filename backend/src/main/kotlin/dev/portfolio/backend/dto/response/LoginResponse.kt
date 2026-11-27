package dev.portfolio.backend.dto.response

data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Long,
    val user: AuthenticatedUserResponse,
) {
    override fun toString(): String = "LoginResponse(tokenType=$tokenType, expiresIn=$expiresIn)"
}

data class AuthenticatedUserResponse(val email: String, val authorities: List<String>)
