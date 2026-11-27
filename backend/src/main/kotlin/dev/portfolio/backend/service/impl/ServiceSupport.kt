package dev.portfolio.backend.service.impl

import dev.portfolio.backend.domain.entity.Profile
import dev.portfolio.backend.domain.entity.Skill
import dev.portfolio.backend.dto.request.PatchField
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.mapper.persistedId
import org.hibernate.exception.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository

internal fun Pageable.stableBy(vararg sortable: String): Pageable {
    if (isPaged && offset !in 0L..Int.MAX_VALUE.toLong()) {
        throw BusinessRuleException("A página solicitada excede o limite de paginação.")
    }

    val unknown = sort.firstOrNull { it.property != "id" && it.property !in sortable }
    if (unknown != null) throw BusinessRuleException("Campo de ordenação inválido: ${unknown.property}.")

    val stableSort = if (sort.getOrderFor("id") == null) sort.and(Sort.by("id")) else sort
    return if (isPaged) PageRequest.of(pageNumber, pageSize, stableSort) else Pageable.unpaged(stableSort)
}

internal fun <T : Any> JpaRepository<T, Long>.requireById(resource: String, id: Long): T =
    findById(id).orElseThrow { ResourceNotFoundException(resource, id) }

internal fun SkillRepository.resolveSkills(ids: Set<Long>): Set<Skill> {
    if (ids.isEmpty()) return emptySet()
    val skills = findAllById(ids).associateBy { it.persistedId() }
    val missing = ids.firstOrNull { it !in skills }
    if (missing != null) throw ResourceNotFoundException("Skill", missing)
    return skills.values.toSet()
}

internal fun SkillRepository.resolveSkillPatch(ids: PatchField<Set<Long>>): Set<Skill>? = when (ids) {
    PatchField.Omitted -> null
    PatchField.Clear -> throw BusinessRuleException("Use uma lista vazia para remover os vínculos com skills.")
    is PatchField.Value -> resolveSkills(ids.value)
}

internal fun replaceSkills(
    current: Set<Skill>,
    desired: Set<Skill>,
    add: (Skill) -> Unit,
    remove: (Skill) -> Unit,
) {
    (current - desired).forEach(remove)
    (desired - current).forEach(add)
}

internal fun Profile.requireSameProfile(requestedId: Long) {
    if (persistedId() != requestedId) throw BusinessRuleException("O perfil do registro é definido na criação.")
}

internal fun <T> translateDuplicate(
    message: String,
    vararg constraints: String,
    action: () -> T,
): T = try {
    action()
} catch (error: DataIntegrityViolationException) {
    val actual = error.hibernateConstraint()?.constraintName?.substringAfterLast('.')?.trim('"')
    if (constraints.any { it.equals(actual, ignoreCase = true) }) {
        throw DuplicateResourceException(message, error)
    }
    throw error
}

internal fun translateReferencedDelete(message: String, action: () -> Unit) {
    try {
        action()
    } catch (error: DataIntegrityViolationException) {
        if (error.hibernateConstraint()?.sqlState == "23503") throw BusinessRuleException(message, error)
        throw error
    }
}

private fun Throwable.hibernateConstraint(): ConstraintViolationException? =
    generateSequence(this) { it.cause }.filterIsInstance<ConstraintViolationException>().firstOrNull()
