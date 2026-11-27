package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Course
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CourseRepository : SkillsPageRepository<Course> {
    @Query("select distinct e from Course e left join fetch e.mediaLinks where e.id in :ids")
    fun findWithMedia(@Param("ids") ids: Collection<Long>): List<Course>

    override fun loadDetails(ids: Collection<Long>): List<Course> {
        if (ids.isEmpty()) return emptyList()
        // Cada fetch inicializa uma coleção no mesmo contexto de persistência.
        findWithSkills(ids)
        return findWithMedia(ids)
    }
}
