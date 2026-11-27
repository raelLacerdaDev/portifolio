package dev.portfolio.backend.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class CoursePatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    @field:PositiveOrZero
    val duration: PatchField<Long> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val sourceUrl: PatchField<String> = PatchField.Omitted,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val certificateUrl: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
)
