package dev.portfolio.backend.service.impl

import dev.portfolio.backend.domain.entity.Media
import dev.portfolio.backend.dto.request.MediaPatchRequest
import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.response.MediaResponse
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.CourseRepository
import dev.portfolio.backend.repository.ExperienceRepository
import dev.portfolio.backend.repository.MediaRepository
import dev.portfolio.backend.repository.ProjectRepository
import dev.portfolio.backend.service.MediaService
import dev.portfolio.backend.service.PortfolioResource.MEDIA
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.WriteAction
import dev.portfolio.backend.service.WriteTarget
import dev.portfolio.backend.service.mapper.apply
import dev.portfolio.backend.service.mapper.persistedId
import dev.portfolio.backend.service.mapper.toResponse
import dev.portfolio.backend.service.mapper.valueOr
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
@Transactional(readOnly = true)
class MediaServiceImpl(
    private val repository: MediaRepository,
    private val projects: ProjectRepository,
    private val experiences: ExperienceRepository,
    private val courses: CourseRepository,
    private val authorization: PortfolioWriteAuthorization,
) : MediaService {
    override fun findAll(pageable: Pageable): Page<MediaResponse> =
        repository.findPage(pageable.stableBy("type", "caption")).map { it.toResponse() }

    override fun findById(id: Long): MediaResponse = repository.requireById("Mídia", id).toResponse()

    @Transactional
    override fun create(request: MediaRequest): MediaResponse {
        val owner = resolveOwner(OwnerIds(request.projectId, request.experienceId, request.courseId))
        authorization.check(WriteAction.CREATE, WriteTarget(MEDIA, profileId = owner?.profileId))
        val media = Media(request.url, request.type, request.caption)
        owner?.attach?.invoke(media)
        return repository.save(media).toResponse()
    }

    @Transactional
    override fun update(id: Long, request: MediaRequest): MediaResponse {
        val media = requireForUpdate(id)
        val owner = checkOwnerChange(media, OwnerIds(request.projectId, request.experienceId, request.courseId))
        media.apply(request)
        owner?.attach?.invoke(media)
        return media.toResponse()
    }

    @Transactional
    override fun patch(id: Long, request: MediaPatchRequest): MediaResponse {
        val media = requireForUpdate(id)
        val requested = OwnerIds(
            request.projectId.valueOr(media.project?.persistedId()),
            request.experienceId.valueOr(media.experience?.persistedId()),
            request.courseId.valueOr(media.course?.persistedId()),
        )
        val owner = checkOwnerChange(media, requested)
        media.apply(request)
        owner?.attach?.invoke(media)
        return media.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        val media = requireForUpdate(id)
        authorization.check(WriteAction.DELETE, WriteTarget(MEDIA, id, media.ownerProfileId()))
        val project = media.project
        val experience = media.experience
        val course = media.course
        when {
            project != null -> project.removeMedia(media)
            experience != null -> experience.removeMedia(media)
            course != null -> course.removeMedia(media)
            else -> repository.delete(media)
        }
    }

    private fun requireForUpdate(id: Long): Media =
        repository.findByIdForUpdate(id) ?: throw ResourceNotFoundException("Mídia", id)

    private fun checkOwnerChange(media: Media, requested: OwnerIds): Owner? {
        val id = media.persistedId()
        authorization.check(WriteAction.UPDATE, WriteTarget(MEDIA, id, media.ownerProfileId()))
        requested.checkSingleOwner()

        val current = OwnerIds(media.project?.persistedId(), media.experience?.persistedId(), media.course?.persistedId())
        if (current == requested) return null
        if (current.hasOwner) {
            throw BusinessRuleException("O dono de uma mídia vinculada é fixo. Exclua o registro para remover o vínculo.")
        }

        val owner = resolveOwner(requested)
        if (owner != null) authorization.check(WriteAction.UPDATE, WriteTarget(MEDIA, id, owner.profileId))
        return owner
    }

    private fun resolveOwner(ids: OwnerIds): Owner? {
        ids.checkSingleOwner()
        ids.projectId?.let {
            val project = projects.requireById("Projeto", it)
            return Owner(project.profile.persistedId(), project::addMedia)
        }
        ids.experienceId?.let {
            val experience = experiences.requireById("Experiência", it)
            return Owner(experience.profile.persistedId(), experience::addMedia)
        }
        ids.courseId?.let {
            val course = courses.requireById("Curso", it)
            return Owner(course.profile.persistedId(), course::addMedia)
        }
        return null
    }

    private fun Media.ownerProfileId(): Long? =
        project?.profile?.persistedId() ?: experience?.profile?.persistedId() ?: course?.profile?.persistedId()

    private data class Owner(val profileId: Long, val attach: (Media) -> Unit)

    private data class OwnerIds(val projectId: Long?, val experienceId: Long?, val courseId: Long?) {
        val hasOwner: Boolean get() = projectId != null || experienceId != null || courseId != null

        fun checkSingleOwner() {
            if (listOfNotNull(projectId, experienceId, courseId).size > 1) {
                throw BusinessRuleException("Informe no máximo um dono para a mídia.")
            }
        }
    }
}
