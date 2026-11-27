package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Experience
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ExperienceRepository : SkillsPageRepository<Experience> {
    @Query("select distinct e from Experience e left join fetch e.mediaLinks where e.id in :ids")
    fun findWithMedia(@Param("ids") ids: Collection<Long>): List<Experience>

    override fun loadDetails(ids: Collection<Long>): List<Experience> {
        if (ids.isEmpty()) return emptyList()
        // Cada fetch inicializa uma coleção no mesmo contexto de persistência.
        findWithSkills(ids)
        return findWithMedia(ids)
    }
}
