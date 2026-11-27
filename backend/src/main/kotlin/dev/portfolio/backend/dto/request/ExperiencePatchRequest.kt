package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class ExperiencePatchRequest(
    @field:NotBlank
    @field:Size(max = 150)
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val name: PatchField<String> = PatchField.Omitted,

    @field:NotBlank
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val description: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    @field:PastOrPresent
    @field:Schema(implementation = LocalDate::class, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val startDate: PatchField<LocalDate> = PatchField.Omitted,

    @field:PastOrPresent
    @field:Schema(implementation = LocalDate::class, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val endDate: PatchField<LocalDate> = PatchField.Omitted,

    @field:NotNull
    @field:Schema(implementation = LongArray::class, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val skillIds: PatchField<Set<@NotNull @Positive Long>> = PatchField.Omitted,
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "A data de fim deve ser igual ou posterior à data de início.")
    val dateRangeValid: Boolean
        get() {
            val start = startDate.suppliedValue()
            val end = endDate.suppliedValue()
            return start == null || end == null || !end.isBefore(start)
        }
}
