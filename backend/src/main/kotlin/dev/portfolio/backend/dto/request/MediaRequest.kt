package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import dev.portfolio.backend.domain.entity.MediaType
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class MediaRequest(
    @field:NotBlank
    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val url: String,

    val type: MediaType,

    @field:Size(max = 255)
    @field:Pattern(regexp = NON_BLANK_TEXT)
    val caption: String? = null,

    @field:Positive
    val projectId: Long? = null,

    @field:Positive
    val experienceId: Long? = null,

    @field:Positive
    val courseId: Long? = null,
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "Informe no máximo um dono para a mídia.")
    val ownerValid: Boolean
        get() = listOfNotNull(projectId, experienceId, courseId).size <= 1
}
