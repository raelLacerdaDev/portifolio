package dev.portfolio.backend.dto.response

data class ProjectResponse(
    val id: Long,
    val profileId: Long,
    val name: String,
    val description: String,
    val url: String,
    val skills: List<SkillResponse> = emptyList(),
    val media: List<MediaResponse> = emptyList(),
)
