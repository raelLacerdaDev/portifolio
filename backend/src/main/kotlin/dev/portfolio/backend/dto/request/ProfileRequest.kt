package dev.portfolio.backend.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class ProfileRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    val email: String,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val linkedinUrl: String? = null,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val githubUrl: String? = null,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val leetcodeUrl: String? = null,

    @field:Size(max = 20)
    @field:Pattern(regexp = PHONE_NUMBER)
    val phone: String? = null,

    @field:Pattern(regexp = NON_BLANK_TEXT)
    val summary: String? = null,

    val skillIds: Set<@NotNull @Positive Long> = emptySet(),
)
