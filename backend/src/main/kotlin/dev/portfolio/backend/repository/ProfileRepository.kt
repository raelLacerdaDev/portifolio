package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Profile
import org.springframework.data.jpa.repository.JpaRepository

interface ProfileRepository : JpaRepository<Profile, Long> {
    // TODO: Adicionar operações de persistência quando necessário.
}
