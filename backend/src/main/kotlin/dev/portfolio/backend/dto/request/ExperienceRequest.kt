package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class ExperienceRequest(
    @param:JsonProperty(required = true)
    @param:JsonSetter(nulls = Nulls.FAIL)
    @field:Positive
    val profileId: Long,

    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:NotBlank
    val description: String,

    @field:PastOrPresent
    val startDate: LocalDate,

    @field:PastOrPresent
    val endDate: LocalDate? = null,

    val skillIds: Set<@NotNull @Positive Long> = emptySet(),
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "A data de fim deve ser igual ou posterior à data de início.")
    val dateRangeValid: Boolean
        get() {
            val start = startDate
            val end = endDate
            return end == null || !end.isBefore(start)
        }
}
