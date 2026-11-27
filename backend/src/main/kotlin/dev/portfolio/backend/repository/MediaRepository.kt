package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Media
import org.springframework.data.jpa.repository.JpaRepository

interface MediaRepository : JpaRepository<Media, Long> {
    // TODO: fun findAllByProject_Id(projectId: Long): List<Media>
    // TODO: fun findAllByExperience_Id(experienceId: Long): List<Media>
    // TODO: fun findAllByCourse_Id(courseId: Long): List<Media>
}
