package dev.portfolio.backend.dto.request

import dev.portfolio.backend.domain.entity.MediaType

data class MediaRequest(
    val url: String,
    val type: MediaType,
    val caption: String? = null,
    val projectId: Long? = null,
    val experienceId: Long? = null,
    val courseId: Long? = null,
)
