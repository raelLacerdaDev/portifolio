package dev.portfolio.backend.dto.request

import io.swagger.v3.oas.annotations.media.Schema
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
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val email: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val linkedinUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val githubUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val leetcodeUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 20)
    @field:Pattern(regexp = PHONE_NUMBER)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val phone: PatchField<String> = PatchField.Omitted,

    @field:Pattern(regexp = NON_BLANK_TEXT)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val summary: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    @field:Schema(implementation = LongArray::class, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
)
