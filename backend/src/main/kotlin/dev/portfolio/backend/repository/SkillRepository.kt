package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Skill
import org.springframework.data.jpa.repository.JpaRepository

interface SkillRepository : JpaRepository<Skill, Long> {
    // TODO: Adicionar operações de persistência quando necessário.
}
