package dev.portfolio.backend.dto.response

import java.time.LocalDate

data class ExperienceResponse(
    val id: Long,
    val profileId: Long,
    val name: String,
    val description: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val skills: List<SkillResponse> = emptyList(),
    val media: List<MediaResponse> = emptyList(),
)
