package dev.portfolio.backend.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class ProfilePatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    val email: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val linkedinUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val githubUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val leetcodeUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 20)
    @field:Pattern(regexp = PHONE_NUMBER)
    val phone: PatchField<String> = PatchField.Omitted,

    @field:Pattern(regexp = NON_BLANK_TEXT)
    val summary: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
)
