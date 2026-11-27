package dev.portfolio.backend.service.impl

import dev.portfolio.backend.dto.request.ProjectPatchRequest
import dev.portfolio.backend.dto.request.ProjectRequest
import dev.portfolio.backend.dto.response.ProjectResponse
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.ProjectRepository
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.PortfolioResource.PROJECT
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.ProjectService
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
class ProjectServiceImpl(
    private val repository: ProjectRepository,
    private val profiles: ProfileRepository,
    private val skills: SkillRepository,
    private val authorization: PortfolioWriteAuthorization,
) : ProjectService {
    override fun findAll(pageable: Pageable): Page<ProjectResponse> =
        repository.findPageWithDetails(pageable.stableBy("name")).map { it.toResponse() }

    override fun findById(id: Long): ProjectResponse =
        repository.findDetailedById(id)?.toResponse() ?: throw ResourceNotFoundException("Projeto", id)

    @Transactional
    override fun create(request: ProjectRequest): ProjectResponse {
        authorization.check(WriteAction.CREATE, WriteTarget(PROJECT, profileId = request.profileId))
        val profile = profiles.requireById("Perfil", request.profileId)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        val entity = request.toEntity(profile)
        resolvedSkills.forEach(entity::addSkill)
        profile.addProject(entity)
        return repository.save(entity).toResponse()
    }

    @Transactional
    override fun update(id: Long, request: ProjectRequest): ProjectResponse {
        val entity = repository.requireById("Projeto", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(PROJECT, id, entity.profile.persistedId()))
        entity.profile.requireSameProfile(request.profileId)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        entity.apply(request)
        replaceSkills(entity.skills, resolvedSkills, entity::addSkill, entity::removeSkill)
        return entity.toResponse()
    }

    @Transactional
    override fun patch(id: Long, request: ProjectPatchRequest): ProjectResponse {
        val entity = repository.requireById("Projeto", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(PROJECT, id, entity.profile.persistedId()))
        val resolvedSkills = skills.resolveSkillPatch(request.skillIds)
        entity.apply(request)
        resolvedSkills?.let { replaceSkills(entity.skills, it, entity::addSkill, entity::removeSkill) }
        return entity.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = repository.requireById("Projeto", id)
        authorization.check(WriteAction.DELETE, WriteTarget(PROJECT, id, entity.profile.persistedId()))
        repository.delete(entity)
    }
}
