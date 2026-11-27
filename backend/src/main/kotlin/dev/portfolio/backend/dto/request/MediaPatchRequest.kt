package dev.portfolio.backend.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import dev.portfolio.backend.domain.entity.MediaType
import io.swagger.v3.oas.annotations.media.Schema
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
    @field:Schema(type = "string", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val url: PatchField<String> = PatchField.Omitted,

    @field:NotNull
    @field:Schema(implementation = MediaType::class, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val type: PatchField<MediaType> = PatchField.Omitted,

    @field:Size(max = 255)
    @field:Pattern(regexp = NON_BLANK_TEXT)
    @field:Schema(type = "string", nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val caption: PatchField<String> = PatchField.Omitted,

    @field:Positive
    @field:Schema(implementation = Long::class, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val projectId: PatchField<Long> = PatchField.Omitted,

    @field:Positive
    @field:Schema(implementation = Long::class, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val experienceId: PatchField<Long> = PatchField.Omitted,

    @field:Positive
    @field:Schema(implementation = Long::class, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val courseId: PatchField<Long> = PatchField.Omitted,
) {
    @get:JsonIgnore
    @get:AssertTrue(message = "Informe no máximo um dono para a mídia.")
    val ownerValid: Boolean
        get() = listOfNotNull(projectId.suppliedValue(), experienceId.suppliedValue(), courseId.suppliedValue()).size <= 1
}
