package dev.portfolio.backend.domain.entity

import jakarta.persistence.CheckConstraint
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.Transient

@Entity
@Table(
    name = "tb_media",
    indexes = [
        Index(name = "ix_media_project", columnList = "project_id"),
        Index(name = "ix_media_experience", columnList = "experience_id"),
        Index(name = "ix_media_course", columnList = "course_id"),
    ],
    check = [
        CheckConstraint(
            name = "ck_media_at_most_one_owner",
            constraint = "(case when project_id is null then 0 else 1 end) + " +
                "(case when experience_id is null then 0 else 1 end) + " +
                "(case when course_id is null then 0 else 1 end) <= 1",
        ),
    ],
)
class Media(
    @field:Column(length = 2048, nullable = false)
    var url: String,

    @field:Enumerated(EnumType.STRING)
    @field:Column(length = 20, nullable = false)
    var type: MediaType,

    @field:Column(length = 255)
    var caption: String? = null,

    project: Project? = null,
    experience: Experience? = null,
    course: Course? = null,
) : PortfolioEntity() {
    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "project_id")
    var project: Project? = null
        protected set

    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "experience_id")
    var experience: Experience? = null
        protected set

    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "course_id")
    var course: Course? = null
        protected set

    @field:Transient
    private var orphaned = false

    init {
        require(listOfNotNull(project, experience, course).size <= 1) {
            "Uma mídia pode pertencer a apenas um projeto, uma experiência ou um curso."
        }
        project?.addMedia(this)
        experience?.addMedia(this)
        course?.addMedia(this)
    }

    internal fun attachTo(project: Project) {
        checkCanAttach()
        this.project = project
    }

    internal fun attachTo(experience: Experience) {
        checkCanAttach()
        this.experience = experience
    }

    internal fun attachTo(course: Course) {
        checkCanAttach()
        this.course = course
    }

    internal fun markOrphaned() {
        project = null
        experience = null
        course = null
        orphaned = id != null
    }

    private fun checkCanAttach() {
        check(!orphaned) { "Uma mídia removida será excluída. Crie outro registro para associar o arquivo." }
        check(project == null && experience == null && course == null) {
            "A mídia já pertence a outro registro."
        }
    }
}
