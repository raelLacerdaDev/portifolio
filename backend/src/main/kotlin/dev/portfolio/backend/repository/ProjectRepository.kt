package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Project
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ProjectRepository : SkillsPageRepository<Project> {
    @Query("select distinct e from Project e left join fetch e.mediaLinks where e.id in :ids")
    fun findWithMedia(@Param("ids") ids: Collection<Long>): List<Project>

    override fun loadDetails(ids: Collection<Long>): List<Project> {
        if (ids.isEmpty()) return emptyList()
        // Cada fetch inicializa uma coleção no mesmo contexto de persistência.
        findWithSkills(ids)
        return findWithMedia(ids)
    }
}
