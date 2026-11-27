package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

class LoginRequest(
    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    val email: String,

    @get:JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @field:NotBlank
    @field:Size(max = 72)
    val password: String,
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "A senha deve ter no máximo 72 bytes em UTF-8.")
    val passwordLengthValid: Boolean
        get() = password.toByteArray(Charsets.UTF_8).size <= 72
}
