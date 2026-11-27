package dev.portfolio.backend.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SkillPatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: PatchField<String> = PatchField.Omitted,
)
