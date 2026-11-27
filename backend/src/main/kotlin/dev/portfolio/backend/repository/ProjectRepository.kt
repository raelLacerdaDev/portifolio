package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Project
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectRepository : JpaRepository<Project, Long> {
    // TODO: Adicionar operações de persistência quando necessário.
}
