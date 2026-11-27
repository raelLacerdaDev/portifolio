package dev.portfolio.backend.domain.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.Collections

@Entity
@Table(name = "tb_profile", uniqueConstraints = [UniqueConstraint(name = "uk_profile_email", columnNames = ["email"])])
class Profile(
    @field:Column(length = 150, nullable = false)
    var name: String,
    @field:Column(length = 254, nullable = false)
    var email: String,
    @field:Column(name = "linkedin_url", length = 2048)
    var linkedinUrl: String? = null,
    @field:Column(name = "github_url", length = 2048)
    var githubUrl: String? = null,
    @field:Column(name = "leetcode_url", length = 2048)
    var leetcodeUrl: String? = null,
    @field:Column(length = 20)
    var phone: String? = null,
    @field:Column(columnDefinition = "text")
    var summary: String? = null,
) : PortfolioEntity() {
    @field:OneToMany(mappedBy = "profile", fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST, CascadeType.MERGE])
    private var projectLinks: MutableSet<Project> = mutableSetOf()

    val projects: Set<Project>
        get() = Collections.unmodifiableSet(projectLinks)

    fun addProject(project: Project) {
        require(project.profile == this) { "O registro deve pertencer a este perfil." }
        projectLinks.add(project)
    }

    @field:OneToMany(mappedBy = "profile", fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST, CascadeType.MERGE])
    private var courseLinks: MutableSet<Course> = mutableSetOf()

    val courses: Set<Course>
        get() = Collections.unmodifiableSet(courseLinks)

    fun addCourse(course: Course) {
        require(course.profile == this) { "O registro deve pertencer a este perfil." }
        courseLinks.add(course)
    }

    @field:OneToMany(mappedBy = "profile", fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST, CascadeType.MERGE])
    private var experienceLinks: MutableSet<Experience> = mutableSetOf()

    val experiences: Set<Experience>
        get() = Collections.unmodifiableSet(experienceLinks)

    fun addExperience(experience: Experience) {
        require(experience.profile == this) { "O registro deve pertencer a este perfil." }
        experienceLinks.add(experience)
    }

    @field:ManyToMany(fetch = FetchType.LAZY)
    @field:JoinTable(
        name = "tb_profile_skills",
        joinColumns = [JoinColumn(name = "profile_id", nullable = false)],
        inverseJoinColumns = [JoinColumn(name = "skill_id", nullable = false)],
        uniqueConstraints = [UniqueConstraint(
            name = "uk_profile_skills_pair",
            columnNames = ["profile_id", "skill_id"],
        )],
        indexes = [Index(name = "ix_profile_skills_skill", columnList = "skill_id")],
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
