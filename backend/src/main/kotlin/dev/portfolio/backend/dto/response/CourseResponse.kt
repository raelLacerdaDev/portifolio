package dev.portfolio.backend.dto.response

data class CourseResponse(
    val id: Long,
    val profileId: Long,
    val name: String,
    val duration: Long,
    val sourceUrl: String?,
    val certificateUrl: String?,
    val skills: List<SkillResponse> = emptyList(),
    val media: List<MediaResponse> = emptyList(),
)
