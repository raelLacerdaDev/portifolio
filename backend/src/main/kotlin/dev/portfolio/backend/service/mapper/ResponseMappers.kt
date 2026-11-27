package dev.portfolio.backend.service.mapper

import dev.portfolio.backend.domain.entity.Course
import dev.portfolio.backend.domain.entity.Experience
import dev.portfolio.backend.domain.entity.Media
import dev.portfolio.backend.domain.entity.PortfolioEntity
import dev.portfolio.backend.domain.entity.Profile
import dev.portfolio.backend.domain.entity.Project
import dev.portfolio.backend.domain.entity.Skill
import dev.portfolio.backend.dto.response.CourseResponse
import dev.portfolio.backend.dto.response.ExperienceResponse
import dev.portfolio.backend.dto.response.MediaResponse
import dev.portfolio.backend.dto.response.ProfileResponse
import dev.portfolio.backend.dto.response.ProjectResponse
import dev.portfolio.backend.dto.response.SkillResponse

internal fun PortfolioEntity.persistedId(): Long = checkNotNull(persistenceId()) { "Entidade ainda sem ID." }

internal fun Profile.toResponse() = ProfileResponse(
    id = persistedId(),
    name = name,
    email = email,
    linkedinUrl = linkedinUrl,
    githubUrl = githubUrl,
    leetcodeUrl = leetcodeUrl,
    phone = phone,
    summary = summary,
    skills = skills.toResponses(),
)

internal fun Project.toResponse() = ProjectResponse(
    id = persistedId(),
    profileId = profile.persistedId(),
    name = name,
    description = description,
    url = url,
    skills = skills.toResponses(),
    media = media.map(Media::toResponse).sortedBy { it.id },
)

internal fun Course.toResponse() = CourseResponse(
    id = persistedId(),
    profileId = profile.persistedId(),
    name = name,
    duration = duration,
    sourceUrl = sourceUrl,
    certificateUrl = certificateUrl,
    skills = skills.toResponses(),
    media = media.map(Media::toResponse).sortedBy { it.id },
)

internal fun Experience.toResponse() = ExperienceResponse(
    id = persistedId(),
    profileId = profile.persistedId(),
    name = name,
    description = description,
    startDate = startDate,
    endDate = endDate,
    skills = skills.toResponses(),
    media = media.map(Media::toResponse).sortedBy { it.id },
)

internal fun Skill.toResponse() = SkillResponse(id = persistedId(), name = name)

internal fun Media.toResponse() = MediaResponse(
    id = persistedId(),
    url = url,
    type = type,
    caption = caption,
    projectId = project?.persistedId(),
    experienceId = experience?.persistedId(),
    courseId = course?.persistedId(),
)

private fun Set<Skill>.toResponses(): List<SkillResponse> = map(Skill::toResponse).sortedBy { it.id }
