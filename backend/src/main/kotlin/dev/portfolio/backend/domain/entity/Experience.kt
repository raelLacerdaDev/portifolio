package dev.portfolio.backend.domain.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.LocalDate
import java.util.Collections

@Entity
@Table(name = "tb_experience", indexes = [Index(name = "ix_experience_profile", columnList = "profile_id")])
class Experience(
    profile: Profile,
    @field:Column(length = 150, nullable = false)
    var name: String,
    @field:Column(columnDefinition = "text", nullable = false)
    var description: String,
    @field:Column(name = "start_date", nullable = false)
    var startDate: LocalDate,
    @field:Column(name = "end_date")
    var endDate: LocalDate? = null,
) : PortfolioEntity() {
    @field:ManyToOne(fetch = FetchType.LAZY, optional = false)
    @field:JoinColumn(name = "profile_id", nullable = false)
    var profile: Profile = profile
        protected set

    @field:OneToMany(
        mappedBy = "experience",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    private var mediaLinks: MutableSet<Media> = mutableSetOf()

    val media: Set<Media>
        get() = Collections.unmodifiableSet(mediaLinks)

    @field:ManyToMany(fetch = FetchType.LAZY)
    @field:JoinTable(
        name = "tb_experience_skills",
        joinColumns = [JoinColumn(name = "experience_id", nullable = false)],
        inverseJoinColumns = [JoinColumn(name = "skill_id", nullable = false)],
        uniqueConstraints = [UniqueConstraint(
            name = "uk_experience_skills_pair",
            columnNames = ["experience_id", "skill_id"],
        )],
        indexes = [Index(name = "ix_experience_skills_skill", columnList = "skill_id")],
    )
    private var skillLinks: MutableSet<Skill> = mutableSetOf()

    val skills: Set<Skill>
        get() = Collections.unmodifiableSet(skillLinks)

    fun addMedia(media: Media) {
        if (media in mediaLinks) return

        media.attachTo(this)
        mediaLinks.add(media)
    }

    fun removeMedia(media: Media) {
        val linked = mediaLinks.firstOrNull { it == media } ?: return

        mediaLinks.remove(linked)
        linked.markOrphaned()
    }

    fun addSkill(skill: Skill) {
        skillLinks.add(skill)
    }

    fun removeSkill(skill: Skill) {
        skillLinks.remove(skill)
    }
}
