package dev.portfolio.backend.service.impl

import dev.portfolio.backend.domain.entity.Skill
import dev.portfolio.backend.dto.request.SkillPatchRequest
import dev.portfolio.backend.dto.request.SkillRequest
import dev.portfolio.backend.dto.response.SkillResponse
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.PortfolioResource.SKILL
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.SkillService
import dev.portfolio.backend.service.WriteAction
import dev.portfolio.backend.service.WriteTarget
import dev.portfolio.backend.service.mapper.requireValueOr
import dev.portfolio.backend.service.mapper.toResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
@Transactional(readOnly = true)
class SkillServiceImpl(
    private val repository: SkillRepository,
    private val authorization: PortfolioWriteAuthorization,
) : SkillService {
    override fun findAll(pageable: Pageable): Page<SkillResponse> =
        repository.findPage(pageable.stableBy("name")).map { it.toResponse() }

    override fun findById(id: Long): SkillResponse = repository.requireById("Skill", id).toResponse()

    @Transactional
    override fun create(request: SkillRequest): SkillResponse {
        authorization.check(WriteAction.CREATE, WriteTarget(SKILL))
        val name = request.name.trim()
        if (repository.existsByNameIgnoreCase(name)) throw DuplicateResourceException(DUPLICATE_NAME)
        return translateDuplicate(DUPLICATE_NAME, "uk_skill_name_ci") {
            repository.saveAndFlush(Skill(name)).toResponse()
        }
    }

    @Transactional
    override fun update(id: Long, request: SkillRequest): SkillResponse {
        authorization.check(WriteAction.UPDATE, WriteTarget(SKILL, id))
        return rename(repository.requireById("Skill", id), id, request.name.trim())
    }

    @Transactional
    override fun patch(id: Long, request: SkillPatchRequest): SkillResponse {
        authorization.check(WriteAction.UPDATE, WriteTarget(SKILL, id))
        val skill = repository.requireById("Skill", id)
        return rename(skill, id, request.name.requireValueOr(skill.name, "name").trim())
    }

    @Transactional
    override fun delete(id: Long) {
        authorization.check(WriteAction.DELETE, WriteTarget(SKILL, id))
        val skill = repository.requireById("Skill", id)
        if (repository.hasLinks(id)) throw BusinessRuleException(SKILL_IN_USE)
        translateReferencedDelete(SKILL_IN_USE) {
            repository.delete(skill)
            repository.flush()
        }
    }

    private fun rename(skill: Skill, id: Long, name: String): SkillResponse {
        if (skill.name == name) return skill.toResponse()
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) throw DuplicateResourceException(DUPLICATE_NAME)
        skill.name = name
        translateDuplicate(DUPLICATE_NAME, "uk_skill_name_ci", action = repository::flush)
        return skill.toResponse()
    }

    private companion object {
        const val DUPLICATE_NAME = "Já existe uma skill com esse nome."
        const val SKILL_IN_USE = "Desvincule a skill dos registros antes de excluí-la."
    }
}
