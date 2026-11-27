package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class CourseRequest(
    @param:JsonProperty(required = true)
    @param:JsonSetter(nulls = Nulls.FAIL)
    @field:Positive
    val profileId: Long,

    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @param:JsonProperty(required = true)
    @param:JsonSetter(nulls = Nulls.FAIL)
    @field:PositiveOrZero
    val duration: Long,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val sourceUrl: String? = null,

    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val certificateUrl: String? = null,

    val skillIds: Set<@NotNull @Positive Long> = emptySet(),
)
