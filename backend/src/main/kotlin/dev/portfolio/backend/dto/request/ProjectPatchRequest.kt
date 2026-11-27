package dev.portfolio.backend.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class ProjectPatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    val description: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val url: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
)
