package dev.portfolio.backend.repository

import dev.portfolio.backend.domain.entity.Profile
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ProfileRepository : SkillsPageRepository<Profile> {
    fun existsByEmailIgnoreCase(email: String): Boolean

    fun existsByEmailIgnoreCaseAndIdNot(email: String, id: Long): Boolean

    @Query("""
        select case when count(p) > 0 then true else false end
        from Profile p
        where p.id = :id and (
            p.projectLinks is not empty or p.courseLinks is not empty or p.experienceLinks is not empty
        )
    """)
    fun hasChildren(@Param("id") id: Long): Boolean
}
