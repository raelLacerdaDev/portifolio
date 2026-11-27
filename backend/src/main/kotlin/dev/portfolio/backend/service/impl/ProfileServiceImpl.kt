package dev.portfolio.backend.service.impl

import dev.portfolio.backend.dto.request.ProfilePatchRequest
import dev.portfolio.backend.dto.request.ProfileRequest
import dev.portfolio.backend.dto.response.ProfileResponse
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.PortfolioResource.PROFILE
import dev.portfolio.backend.service.PortfolioWriteAuthorization
import dev.portfolio.backend.service.ProfileService
import dev.portfolio.backend.service.WriteAction
import dev.portfolio.backend.service.WriteTarget
import dev.portfolio.backend.service.mapper.apply
import dev.portfolio.backend.service.mapper.requireValueOr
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
class ProfileServiceImpl(
    private val repository: ProfileRepository,
    private val skills: SkillRepository,
    private val authorization: PortfolioWriteAuthorization,
) : ProfileService {
    override fun findAll(pageable: Pageable): Page<ProfileResponse> =
        repository.findPageWithDetails(pageable.stableBy("name", "email")).map { it.toResponse() }

    override fun findById(id: Long): ProfileResponse =
        repository.findDetailedById(id)?.toResponse() ?: throw ResourceNotFoundException("Perfil", id)

    @Transactional
    override fun create(request: ProfileRequest): ProfileResponse {
        authorization.check(WriteAction.CREATE, WriteTarget(PROFILE))
        if (repository.existsByEmailIgnoreCase(request.email)) throw DuplicateResourceException(DUPLICATE_EMAIL)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        val profile = request.toEntity()
        resolvedSkills.forEach(profile::addSkill)
        return translateDuplicate(DUPLICATE_EMAIL, "uk_profile_email_ci", "uk_profile_email") {
            repository.saveAndFlush(profile).toResponse()
        }
    }

    @Transactional
    override fun update(id: Long, request: ProfileRequest): ProfileResponse {
        authorization.check(WriteAction.UPDATE, WriteTarget(PROFILE, id, id))
        val profile = repository.requireById("Perfil", id)
        checkEmailChange(id, profile.email, request.email)
        val resolvedSkills = skills.resolveSkills(request.skillIds)
        profile.apply(request)
        replaceSkills(profile.skills, resolvedSkills, profile::addSkill, profile::removeSkill)
        flushEmailChange()
        return profile.toResponse()
    }

    @Transactional
    override fun patch(id: Long, request: ProfilePatchRequest): ProfileResponse {
        authorization.check(WriteAction.UPDATE, WriteTarget(PROFILE, id, id))
        val profile = repository.requireById("Perfil", id)
        checkEmailChange(id, profile.email, request.email.requireValueOr(profile.email, "email"))
        val resolvedSkills = skills.resolveSkillPatch(request.skillIds)
        profile.apply(request)
        resolvedSkills?.let { replaceSkills(profile.skills, it, profile::addSkill, profile::removeSkill) }
        flushEmailChange()
        return profile.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        authorization.check(WriteAction.DELETE, WriteTarget(PROFILE, id, id))
        val profile = repository.requireById("Perfil", id)
        if (repository.hasChildren(id)) throw BusinessRuleException(PROFILE_IN_USE)
        translateReferencedDelete(PROFILE_IN_USE) {
            repository.delete(profile)
            repository.flush()
        }
    }

    private fun checkEmailChange(id: Long, current: String, requested: String) {
        if (current != requested && repository.existsByEmailIgnoreCaseAndIdNot(requested, id)) {
            throw DuplicateResourceException(DUPLICATE_EMAIL)
        }
    }

    private fun flushEmailChange() =
        translateDuplicate(DUPLICATE_EMAIL, "uk_profile_email_ci", "uk_profile_email", action = repository::flush)

    private companion object {
        const val DUPLICATE_EMAIL = "Já existe um perfil com esse e-mail."
        const val PROFILE_IN_USE = "Exclua os projetos, cursos e experiências antes de remover o perfil."
    }
}
