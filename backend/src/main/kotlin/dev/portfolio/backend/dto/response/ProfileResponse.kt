package dev.portfolio.backend.dto.response

data class ProfileResponse(
    val id: Long,
    val name: String,
    val email: String,
    val linkedinUrl: String?,
    val githubUrl: String?,
    val leetcodeUrl: String?,
    val phone: String?,
    val summary: String?,
    val skills: List<SkillResponse> = emptyList(),
)
