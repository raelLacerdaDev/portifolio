package dev.portfolio.backend.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.Collections

@Entity
@Table(name = "tb_project", indexes = [Index(name = "ix_project_profile", columnList = "profile_id")])
class Project(
    profile: Profile,
    @field:Column(length = 150, nullable = false)
    var name: String,
    @field:Column(columnDefinition = "text", nullable = false)
    var description: String,
    @field:Column(length = 2048, nullable = false)
    var url: String,
) : PortfolioEntity() {
    @field:ManyToOne(fetch = FetchType.LAZY, optional = false)
    @field:JoinColumn(name = "profile_id", nullable = false)
    var profile: Profile = profile
        protected set

    @field:ManyToMany(fetch = FetchType.LAZY)
    @field:JoinTable(
        name = "tb_project_skills",
        joinColumns = [JoinColumn(name = "project_id", nullable = false)],
        inverseJoinColumns = [JoinColumn(name = "skill_id", nullable = false)],
        uniqueConstraints = [UniqueConstraint(
            name = "uk_project_skills_pair",
            columnNames = ["project_id", "skill_id"],
        )],
        indexes = [Index(name = "ix_project_skills_skill", columnList = "skill_id")],
    )
    private var skillLinks: MutableSet<Skill> = mutableSetOf()

    val skills: Set<Skill>
        get() = Collections.unmodifiableSet(skillLinks)

    fun addSkill(skill: Skill) {
        skillLinks.add(skill)
    }

    fun removeSkill(skill: Skill) {
        skillLinks.remove(skill)
    }
}
