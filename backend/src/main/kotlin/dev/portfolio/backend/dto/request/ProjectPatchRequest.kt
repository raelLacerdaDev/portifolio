package dev.portfolio.backend.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class ProjectPatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val description: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val url: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    @field:Schema(implementation = LongArray::class, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
)
