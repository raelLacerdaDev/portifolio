package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Experience
import org.springframework.data.jpa.repository.JpaRepository

interface ExperienceRepository : JpaRepository<Experience, Long> {
    // TODO: Adicionar operações de persistência quando necessário.
}
