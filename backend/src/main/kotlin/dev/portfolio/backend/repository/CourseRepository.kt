package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Course
import org.springframework.data.jpa.repository.JpaRepository

interface CourseRepository : JpaRepository<Course, Long> {
    // TODO: Adicionar operações de persistência quando necessário.
}
