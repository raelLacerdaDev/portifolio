package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import dev.portfolio.backend.domain.entity.MediaType
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import org.hibernate.validator.constraints.URL

data class MediaPatchRequest(
    @field:NotBlank
    @field:Size(max = 2048)
    @field:URL(regexp = HTTP_URL)
    val url: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    val type: PatchField<MediaType> = PatchField.Omitted,

    @field:Size(max = 255)
    @field:Pattern(regexp = NON_BLANK_TEXT)
    val caption: PatchField<String> = PatchField.Omitted,

    @field:Positive
    val projectId: PatchField<Long> = PatchField.Omitted,

    @field:Positive
    val experienceId: PatchField<Long> = PatchField.Omitted,

    @field:Positive
    val courseId: PatchField<Long> = PatchField.Omitted,
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "Informe no máximo um dono para a mídia.")
    val ownerValid: Boolean
        get() = listOfNotNull(projectId.suppliedValue(), experienceId.suppliedValue(), courseId.suppliedValue()).size <= 1
}
