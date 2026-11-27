package dev.portfolio.backend.service.impl

import dev.portfolio.backend.dto.request.CoursePatchRequest
import dev.portfolio.backend.dto.request.CourseRequest
import dev.portfolio.backend.dto.response.CourseResponse
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.CourseRepository
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.PortfolioResource.COURSE
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.CourseService
import dev.portfolio.backend.service.WriteAction
import dev.portfolio.backend.service.WriteTarget
import dev.portfolio.backend.service.mapper.apply
import dev.portfolio.backend.service.mapper.persistedId
import dev.portfolio.backend.service.mapper.toEntity
import dev.portfolio.backend.service.mapper.toResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
@Transactional(readOnly = true)
class CourseServiceImpl(
    private val repository: CourseRepository,
    private val profiles: ProfileRepository,
    private val skills: SkillRepository,
    private val authorization: PortfolioWriteAuthorization,
) : CourseService {
    override fun findAll(pageable: Pageable): Page<CourseResponse> =
        repository.findPageWithDetails(pageable.stableBy("name", "duration")).map { it.toResponse() }

    override fun findById(id: Long): CourseResponse =
        repository.findDetailedById(id)?.toResponse() ?: throw ResourceNotFoundException("Curso", id)

    @Transactional
    override fun create(request: CourseRequest): CourseResponse {
        authorization.check(WriteAction.CREATE, WriteTarget(COURSE, profileId = request.profileId))
        val profile = profiles.requireById("Perfil", request.profileId)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        val entity = request.toEntity(profile)
        resolvedSkills.forEach(entity::addSkill)
        profile.addCourse(entity)
        return repository.save(entity).toResponse()
    }

    @Transactional
    override fun update(id: Long, request: CourseRequest): CourseResponse {
        val entity = repository.requireById("Curso", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(COURSE, id, entity.profile.persistedId()))
        entity.profile.requireSameProfile(request.profileId)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        entity.apply(request)
        replaceSkills(entity.skills, resolvedSkills, entity::addSkill, entity::removeSkill)
        return entity.toResponse()
    }

    @Transactional
    override fun patch(id: Long, request: CoursePatchRequest): CourseResponse {
        val entity = repository.requireById("Curso", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(COURSE, id, entity.profile.persistedId()))
        val resolvedSkills = skills.resolveSkillPatch(request.skillIds)
        entity.apply(request)
        resolvedSkills?.let { replaceSkills(entity.skills, it, entity::addSkill, entity::removeSkill) }
        return entity.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = repository.requireById("Curso", id)
        authorization.check(WriteAction.DELETE, WriteTarget(COURSE, id, entity.profile.persistedId()))
        repository.delete(entity)
    }
}
