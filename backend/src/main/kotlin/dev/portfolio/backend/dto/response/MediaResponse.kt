package dev.portfolio.backend.dto.response

import dev.portfolio.backend.domain.entity.MediaType

data class MediaResponse(
    val id: Long,
    val url: String,
    val type: MediaType,
    val caption: String?,
    val projectId: Long?,
    val experienceId: Long?,
    val courseId: Long?,
)
