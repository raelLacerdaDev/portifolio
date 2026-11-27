package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Skill
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface SkillRepository : JpaRepository<Skill, Long> {
    @Query(value = "select e from Skill e", countQuery = "select count(e) from Skill e")
    fun findPage(pageable: Pageable): Page<Skill>

    fun existsByNameIgnoreCase(name: String): Boolean

    fun existsByNameIgnoreCaseAndIdNot(name: String, id: Long): Boolean

    @Query("""
        select case when count(s) > 0 then true else false end
        from Skill s
        where s.id = :id and (
            exists (select 1 from Profile p join p.skillLinks ps where ps.id = s.id)
            or exists (select 1 from Project p join p.skillLinks ps where ps.id = s.id)
            or exists (select 1 from Course c join c.skillLinks cs where cs.id = s.id)
            or exists (select 1 from Experience e join e.skillLinks es where es.id = s.id)
        )
    """)
    fun hasLinks(@Param("id") id: Long): Boolean
}
