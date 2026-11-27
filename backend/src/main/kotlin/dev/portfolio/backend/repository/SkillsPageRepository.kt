package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.PortfolioEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

@NoRepositoryBean
interface SkillsPageRepository<T : PortfolioEntity> : JpaRepository<T, Long> {
    @Query(
        value = "select e.id from #{#entityName} e",
        countQuery = "select count(e) from #{#entityName} e",
    )
    fun findPageIds(pageable: Pageable): Page<Long>

    @Query("select distinct e from #{#entityName} e left join fetch e.skillLinks where e.id in :ids")
    fun findWithSkills(@Param("ids") ids: Collection<Long>): List<T>

    @Transactional(readOnly = true)
    fun findPageWithDetails(pageable: Pageable): Page<T> {
        val ids = findPageIds(pageable)
        if (ids.isEmpty) return PageImpl(emptyList(), pageable, ids.totalElements)

        val entities = loadDetails(ids.content).associateBy { it.id }
        return PageImpl(ids.content.mapNotNull(entities::get), pageable, ids.totalElements)
    }

    @Transactional(readOnly = true)
    fun findDetailedById(id: Long): T? = loadDetails(listOf(id)).singleOrNull()

    fun loadDetails(ids: Collection<Long>): List<T> = findWithSkills(ids)
}
