package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Media
import jakarta.persistence.LockModeType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface MediaRepository : JpaRepository<Media, Long> {
    @Query(value = "select m from Media m", countQuery = "select count(m) from Media m")
    fun findPage(pageable: Pageable): Page<Media>

    @Query(
        value = "select m from Media m where m.project.id = :id",
        countQuery = "select count(m) from Media m where m.project.id = :id",
    )
    fun findByProjectId(@Param("id") id: Long, pageable: Pageable): Page<Media>

    @Query(
        value = "select m from Media m where m.experience.id = :id",
        countQuery = "select count(m) from Media m where m.experience.id = :id",
    )
    fun findByExperienceId(@Param("id") id: Long, pageable: Pageable): Page<Media>

    @Query(
        value = "select m from Media m where m.course.id = :id",
        countQuery = "select count(m) from Media m where m.course.id = :id",
    )
    fun findByCourseId(@Param("id") id: Long, pageable: Pageable): Page<Media>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Media m where m.id = :id")
    fun findByIdForUpdate(@Param("id") id: Long): Media?
}
