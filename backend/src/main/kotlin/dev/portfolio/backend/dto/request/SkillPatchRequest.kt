package dev.portfolio.backend.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SkillPatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val name: PatchField<String> = PatchField.Omitted,
)
