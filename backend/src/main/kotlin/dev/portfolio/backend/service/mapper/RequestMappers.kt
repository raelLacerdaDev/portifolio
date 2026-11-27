package dev.portfolio.backend.service.mapper

import dev.portfolio.backend.domain.entity.Course
import dev.portfolio.backend.domain.entity.Experience
import dev.portfolio.backend.domain.entity.Media
import dev.portfolio.backend.domain.entity.Profile
import dev.portfolio.backend.domain.entity.Project
import dev.portfolio.backend.dto.request.CoursePatchRequest
import dev.portfolio.backend.dto.request.CourseRequest
import dev.portfolio.backend.dto.request.ExperiencePatchRequest
import dev.portfolio.backend.dto.request.ExperienceRequest
import dev.portfolio.backend.dto.request.MediaPatchRequest
import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.request.PatchField
import dev.portfolio.backend.dto.request.ProfilePatchRequest
import dev.portfolio.backend.dto.request.ProfileRequest
import dev.portfolio.backend.dto.request.ProjectPatchRequest
import dev.portfolio.backend.dto.request.ProjectRequest
import dev.portfolio.backend.exception.BusinessRuleException

internal fun ProfileRequest.toEntity() = Profile(name, email, linkedinUrl, githubUrl, leetcodeUrl, phone, summary)

internal fun ProjectRequest.toEntity(profile: Profile) = Project(profile, name, description, url)

internal fun CourseRequest.toEntity(profile: Profile) = Course(profile, name, duration, sourceUrl, certificateUrl)

internal fun ExperienceRequest.toEntity(profile: Profile) = Experience(profile, name, description, startDate, endDate)

internal fun Profile.apply(request: ProfileRequest) {
    name = request.name
    email = request.email
    linkedinUrl = request.linkedinUrl
    githubUrl = request.githubUrl
    leetcodeUrl = request.leetcodeUrl
    phone = request.phone
    summary = request.summary
}

internal fun Profile.apply(request: ProfilePatchRequest) {
    name = request.name.requireValueOr(name, "name")
    email = request.email.requireValueOr(email, "email")
    linkedinUrl = request.linkedinUrl.valueOr(linkedinUrl)
    githubUrl = request.githubUrl.valueOr(githubUrl)
    leetcodeUrl = request.leetcodeUrl.valueOr(leetcodeUrl)
    phone = request.phone.valueOr(phone)
    summary = request.summary.valueOr(summary)
}

internal fun Project.apply(request: ProjectRequest) {
    name = request.name
    description = request.description
    url = request.url
}

internal fun Project.apply(request: ProjectPatchRequest) {
    name = request.name.requireValueOr(name, "name")
    description = request.description.requireValueOr(description, "description")
    url = request.url.requireValueOr(url, "url")
}

internal fun Course.apply(request: CourseRequest) {
    name = request.name
    duration = request.duration
    sourceUrl = request.sourceUrl
    certificateUrl = request.certificateUrl
}

internal fun Course.apply(request: CoursePatchRequest) {
    name = request.name.requireValueOr(name, "name")
    duration = request.duration.requireValueOr(duration, "duration")
    sourceUrl = request.sourceUrl.valueOr(sourceUrl)
    certificateUrl = request.certificateUrl.valueOr(certificateUrl)
}

internal fun Experience.apply(request: ExperienceRequest) {
    name = request.name
    description = request.description
    startDate = request.startDate
    endDate = request.endDate
}

internal fun Experience.apply(request: ExperiencePatchRequest) {
    name = request.name.requireValueOr(name, "name")
    description = request.description.requireValueOr(description, "description")
    startDate = request.startDate.requireValueOr(startDate, "startDate")
    endDate = request.endDate.valueOr(endDate)
}

internal fun Media.apply(request: MediaRequest) {
    url = request.url
    type = request.type
    caption = request.caption
}

internal fun Media.apply(request: MediaPatchRequest) {
    url = request.url.requireValueOr(url, "url")
    type = request.type.requireValueOr(type, "type")
    caption = request.caption.valueOr(caption)
}

internal fun <T : Any> PatchField<T>.valueOr(current: T?): T? = when (this) {
    PatchField.Omitted -> current
    PatchField.Clear -> null
    is PatchField.Value -> value
}

internal fun <T : Any> PatchField<T>.requireValueOr(current: T, field: String): T =
    valueOr(current) ?: throw BusinessRuleException("O campo $field é obrigatório.")
