package dev.portfolio.backend.service.impl

import dev.portfolio.backend.dto.request.ExperiencePatchRequest
import dev.portfolio.backend.dto.request.ExperienceRequest
import dev.portfolio.backend.dto.response.ExperienceResponse
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.ExperienceRepository
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.PortfolioResource.EXPERIENCE
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.ExperienceService
import dev.portfolio.backend.service.WriteAction
import dev.portfolio.backend.service.WriteTarget
import dev.portfolio.backend.service.mapper.apply
import dev.portfolio.backend.service.mapper.persistedId
import dev.portfolio.backend.service.mapper.requireValueOr
import dev.portfolio.backend.service.mapper.valueOr
import dev.portfolio.backend.service.mapper.toEntity
import dev.portfolio.backend.service.mapper.toResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import java.time.LocalDate

@Service
@Validated
@Transactional(readOnly = true)
class ExperienceServiceImpl(
    private val repository: ExperienceRepository,
    private val profiles: ProfileRepository,
    private val skills: SkillRepository,
    private val authorization: PortfolioWriteAuthorization,
) : ExperienceService {
    override fun findAll(pageable: Pageable): Page<ExperienceResponse> =
        repository.findPageWithDetails(pageable.stableBy("name", "startDate", "endDate")).map { it.toResponse() }

    override fun findById(id: Long): ExperienceResponse =
        repository.findDetailedById(id)?.toResponse() ?: throw ResourceNotFoundException("Experiência", id)

    @Transactional
    override fun create(request: ExperienceRequest): ExperienceResponse {
        authorization.check(WriteAction.CREATE, WriteTarget(EXPERIENCE, profileId = request.profileId))
        checkDates(request.startDate, request.endDate)
        val profile = profiles.requireById("Perfil", request.profileId)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        val entity = request.toEntity(profile)
        resolvedSkills.forEach(entity::addSkill)
        profile.addExperience(entity)
        return repository.save(entity).toResponse()
    }

    @Transactional
    override fun update(id: Long, request: ExperienceRequest): ExperienceResponse {
        val entity = repository.requireById("Experiência", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(EXPERIENCE, id, entity.profile.persistedId()))
        entity.profile.requireSameProfile(request.profileId)
        checkDates(request.startDate, request.endDate)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        entity.apply(request)
        replaceSkills(entity.skills, resolvedSkills, entity::addSkill, entity::removeSkill)
        return entity.toResponse()
    }

    @Transactional
    override fun patch(id: Long, request: ExperiencePatchRequest): ExperienceResponse {
        val entity = repository.requireById("Experiência", id)
        authorization.check(WriteAction.UPDATE, WriteTarget(EXPERIENCE, id, entity.profile.persistedId()))
        val startDate = request.startDate.requireValueOr(entity.startDate, "startDate")
        val endDate = request.endDate.valueOr(entity.endDate)
        checkDates(startDate, endDate)
        val resolvedSkills = skills.resolveSkillPatch(request.skillIds)
        entity.apply(request)
        resolvedSkills?.let { replaceSkills(entity.skills, it, entity::addSkill, entity::removeSkill) }
        return entity.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = repository.requireById("Experiência", id)
        authorization.check(WriteAction.DELETE, WriteTarget(EXPERIENCE, id, entity.profile.persistedId()))
        repository.delete(entity)
    }

    private fun checkDates(startDate: LocalDate, endDate: LocalDate?) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw BusinessRuleException("A data de fim deve ser igual ou posterior à data de início.")
        }
    }
}
