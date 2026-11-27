package dev.portfolio.backend.domain.entity

import dev.portfolio.backend.repository.MediaRepository
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.ProjectRepository
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.hibernate.Hibernate
import org.hibernate.exception.ConstraintViolationException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.time.LocalDate

@DataJpaTest(
    showSql = false,
    properties = [
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=\${PORTFOLIO_TEST_JDBC_URL:jdbc:h2:mem:portfolio_jpa}",
        "spring.datasource.username=\${PORTFOLIO_TEST_JDBC_USER:sa}",
        "spring.datasource.password=\${PORTFOLIO_TEST_JDBC_PASSWORD:}",
    ],
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PortfolioPersistenceTest @Autowired constructor(
    private val entityManager: EntityManager,
    private val profiles: ProfileRepository,
    private val projects: ProjectRepository,
    private val media: MediaRepository,
    private val transactionManager: PlatformTransactionManager,
) {
    @Test
    fun `salvar os donos persiste suas midias com as chaves estrangeiras corretas`() {
        val profile = profile()
        val project = project(profile)
        val experience = Experience(profile, "Backend", "APIs", LocalDate.of(2025, 1, 1))
        val course = Course(profile, "Kotlin", 180)
        profile.addProject(project)
        profile.addExperience(experience)
        profile.addCourse(course)

        val icon = Media("https://example.com/icon.png", MediaType.ICON, project = project)
        val video = Media("https://example.com/demo.mp4", MediaType.VIDEO)
        val certificate = Media("https://example.com/certificate.pdf", MediaType.DOCUMENT)
        project.addMedia(icon)
        experience.addMedia(video)
        course.addMedia(certificate)

        assertThat(project.media).containsExactly(icon)
        assertThat(experience.media).containsExactly(video)
        assertThat(course.media).containsExactly(certificate)
        assertThat(icon.project).isSameAs(project)
        assertThat(video.experience).isSameAs(experience)
        assertThat(certificate.course).isSameAs(course)

        profiles.saveAndFlush(profile)
        entityManager.clear()

        val storedIcon = media.findById(requireNotNull(icon.id)).orElseThrow()
        val storedVideo = media.findById(requireNotNull(video.id)).orElseThrow()
        val storedCertificate = media.findById(requireNotNull(certificate.id)).orElseThrow()
        assertThat(Hibernate.isInitialized(storedIcon.project)).isFalse()
        assertThat(storedIcon.project?.id).isEqualTo(project.id)
        assertThat(storedVideo.experience?.id).isEqualTo(experience.id)
        assertThat(storedCertificate.course?.id).isEqualTo(course.id)
        assertThat(storedIcon.project?.media).containsExactly(icon)
        assertThat(storedVideo.experience?.media).containsExactly(video)
        assertThat(storedCertificate.course?.media).containsExactly(certificate)
    }

    @Test
    fun `midia pode existir sem vinculos`() {
        val document = media.saveAndFlush(Media("https://example.com/certificate.pdf", MediaType.DOCUMENT))
        entityManager.clear()

        val stored = media.findById(requireNotNull(document.id)).orElseThrow()
        assertThat(stored.url).isEqualTo("https://example.com/certificate.pdf")
        assertThat(stored.type).isEqualTo(MediaType.DOCUMENT)
        assertThat(stored.project).isNull()
        assertThat(stored.experience).isNull()
        assertThat(stored.course).isNull()
    }

    @Test
    fun `remover das colecoes limpa o vinculo e exclui as midias orfas`() {
        val profile = profile()
        val project = project(profile)
        val experience = Experience(profile, "Backend", "APIs", LocalDate.of(2025, 1, 1))
        val course = Course(profile, "Kotlin", 180)
        profile.addProject(project)
        profile.addExperience(experience)
        profile.addCourse(course)
        val icon = Media("https://example.com/icon.png", MediaType.ICON, project = project)
        val video = Media("https://example.com/demo.mp4", MediaType.VIDEO, experience = experience)
        val certificate = Media("https://example.com/certificate.pdf", MediaType.DOCUMENT, course = course)
        profiles.saveAndFlush(profile)
        entityManager.clear()

        val storedProfile = profiles.findById(requireNotNull(profile.id)).orElseThrow()
        val storedProject = storedProfile.projects.single()
        val storedExperience = storedProfile.experiences.single()
        val storedCourse = storedProfile.courses.single()
        val storedIcon = storedProject.media.single()
        val storedVideo = storedExperience.media.single()
        val storedCertificate = storedCourse.media.single()

        storedProject.removeMedia(icon)
        storedExperience.removeMedia(video)
        storedCourse.removeMedia(certificate)
        assertThat(storedProject.media).isEmpty()
        assertThat(storedExperience.media).isEmpty()
        assertThat(storedCourse.media).isEmpty()
        assertThat(storedIcon.project).isNull()
        assertThat(storedVideo.experience).isNull()
        assertThat(storedCertificate.course).isNull()
        assertThatThrownBy { storedCourse.addMedia(storedIcon) }.isInstanceOf(IllegalStateException::class.java)

        entityManager.flush()
        entityManager.clear()

        assertThat(media.findAllById(listOfNotNull(icon.id, video.id, certificate.id))).isEmpty()
    }

    @Test
    fun `excluir projeto exclui suas midias por cascata`() {
        val profile = profile()
        val project = project(profiles.saveAndFlush(profile))
        val icon = Media("https://example.com/icon.png", MediaType.ICON, project = project)
        projects.saveAndFlush(project)
        entityManager.clear()

        projects.deleteById(requireNotNull(project.id))
        entityManager.flush()
        entityManager.clear()

        assertThat(media.findById(requireNotNull(icon.id))).isEmpty()
        assertThat(profiles.existsById(requireNotNull(profile.id))).isTrue()
    }

    @Test
    fun `midia rejeita dois donos sem alterar a associacao existente`() {
        val profile = profile()
        val project = project(profile)
        val course = Course(profile, "Kotlin", 180)

        assertThatThrownBy {
            Media("https://example.com/icon.png", MediaType.ICON, project = project, course = course)
        }.isInstanceOf(IllegalArgumentException::class.java)
        assertThat(project.media).isEmpty()
        assertThat(course.media).isEmpty()

        val icon = Media("https://example.com/icon.png", MediaType.ICON, project = project)
        assertThatThrownBy { course.addMedia(icon) }.isInstanceOf(IllegalStateException::class.java)
        assertThat(icon.project).isSameAs(project)
        assertThat(project.media).containsExactly(icon)
        assertThat(course.media).isEmpty()
    }

    @Test
    fun `banco rejeita registro de midia com mais de uma chave estrangeira`() {
        val profile = profile()
        val project = project(profile)
        val course = Course(profile, "Kotlin", 180)
        profile.addProject(project)
        profile.addCourse(course)
        profiles.saveAndFlush(profile)

        assertThatThrownBy {
            entityManager.createNativeQuery(
                "insert into tb_media (url, type, project_id, course_id, version) values (?, ?, ?, ?, 0)",
            )
                .setParameter(1, "https://example.com/icon.png")
                .setParameter(2, "ICON")
                .setParameter(3, project.id)
                .setParameter(4, course.id)
                .executeUpdate()
        }.isInstanceOf(ConstraintViolationException::class.java)
    }

    @Test
    fun `persistir perfil grava os tres filhos e suas chaves estrangeiras`() {
        val profile = profile()
        val project = project(profile)
        val course = Course(profile, "Kotlin", 180, "https://example.com/course")
        val experience = Experience(profile, "Backend", "APIs", LocalDate.of(2025, 1, 1))
        profile.addProject(project)
        profile.addCourse(course)
        profile.addExperience(experience)

        profiles.saveAndFlush(profile)
        entityManager.clear()

        val stored = profiles.findById(requireNotNull(profile.id)).orElseThrow()
        assertThat(stored.projects).extracting<Long?> { it.id }.containsExactly(project.id)
        assertThat(stored.courses).extracting<Long?> { it.id }.containsExactly(course.id)
        assertThat(stored.experiences).extracting<Long?> { it.id }.containsExactly(experience.id)
        assertThat(stored.projects.single().profile.id).isEqualTo(stored.id)
        assertThat(stored.courses.single().profile.id).isEqualTo(stored.id)
        val storedExperience = stored.experiences.single()
        assertThat(storedExperience.profile.id).isEqualTo(stored.id)
        assertThat(storedExperience.startDate).isEqualTo(LocalDate.of(2025, 1, 1))
        assertThat(storedExperience.endDate).isNull()
        assertThat(stored.githubUrl).isNull()
    }

    @Test
    fun `merge de perfil destacado atualiza o filho em cascata`() {
        val profile = profile()
        profile.addProject(project(profile))
        profiles.saveAndFlush(profile)
        val project = profile.projects.single()
        entityManager.clear()

        project.description = "Descrição atualizada"
        profiles.saveAndFlush(profile)
        entityManager.clear()

        val stored = projects.findById(requireNotNull(project.id)).orElseThrow()
        assertThat(stored.description).isEqualTo("Descrição atualizada")
    }

    @Test
    fun `perfil so aceita filho cujo lado proprietario aponta para ele`() {
        val profile = profile()
        val anotherProfile = profile("other@example.com")
        val project = project(anotherProfile)

        assertThatThrownBy { profile.addProject(project) }
            .isInstanceOf(IllegalArgumentException::class.java)
        assertThat(profile.projects).isEmpty()
        assertThat(project.profile).isSameAs(anotherProfile)
    }

    @Test
    fun `uma skill pode ser compartilhada pelos quatro tipos e por mais de um perfil`() {
        val skill = Skill("Kotlin")
        val secondSkill = Skill("SQL")
        entityManager.persist(skill)
        entityManager.persist(secondSkill)
        val profile = profile()
        val anotherProfile = profile("other@example.com")
        val project = project(profile)
        val course = Course(profile, "Coroutines", 120)
        val experience = Experience(profile, "Backend", "APIs", LocalDate.of(2025, 1, 1))
        profile.addProject(project)
        profile.addCourse(course)
        profile.addExperience(experience)
        profile.addSkill(skill)
        profile.addSkill(skill)
        profile.addSkill(secondSkill)
        anotherProfile.addSkill(skill)
        project.addSkill(skill)
        course.addSkill(skill)
        experience.addSkill(skill)

        profiles.save(profile)
        profiles.saveAndFlush(anotherProfile)
        entityManager.clear()

        val stored = profiles.findById(requireNotNull(profile.id)).orElseThrow()
        val other = profiles.findById(requireNotNull(anotherProfile.id)).orElseThrow()
        assertThat(stored.skills).containsExactlyInAnyOrder(skill, secondSkill)
        assertThat(other.skills).containsExactly(skill)
        assertThat(stored.projects.single().skills).containsExactly(skill)
        assertThat(stored.courses.single().skills).containsExactly(skill)
        assertThat(stored.experiences.single().skills).containsExactly(skill)
    }

    @Test
    fun `remover vinculo e excluir projeto preserva a skill e os outros vinculos`() {
        val skill = Skill("Kotlin")
        entityManager.persist(skill)
        val profile = profile()
        val project = project(profile)
        val course = Course(profile, "Kotlin", 180)
        profile.addProject(project)
        profile.addCourse(course)
        profile.addSkill(skill)
        project.addSkill(skill)
        course.addSkill(skill)
        profiles.saveAndFlush(profile)
        entityManager.clear()

        val profileId = requireNotNull(profile.id)
        val projectId = requireNotNull(project.id)
        val skillId = requireNotNull(skill.id)
        val stored = profiles.findById(profileId).orElseThrow()
        stored.removeSkill(skill)
        entityManager.flush()
        entityManager.clear()

        projects.deleteById(projectId)
        entityManager.flush()
        entityManager.clear()

        val reloaded = profiles.findById(profileId).orElseThrow()
        assertThat(reloaded.skills).isEmpty()
        assertThat(reloaded.projects).isEmpty()
        assertThat(reloaded.courses.single().skills).containsExactly(skill)
        assertThat(entityManager.find(Skill::class.java, skillId)).isEqualTo(skill)
    }

    @Test
    fun `buscar projeto deixa o perfil lazy ate navegar para ele`() {
        val profile = profile()
        val project = projects.saveAndFlush(project(profiles.save(profile)))
        entityManager.clear()

        val stored = projects.findById(requireNotNull(project.id)).orElseThrow()
        assertThat(Hibernate.isInitialized(stored.profile)).isFalse()
        assertThat(stored.profile.name).isEqualTo(profile.name)
        assertThat(Hibernate.isInitialized(stored.profile)).isTrue()
    }

    @Test
    fun `id gerado preserva o hash e proxy destacado preserva a igualdade`() {
        val skill = Skill("Kotlin")
        val otherTransientSkill = Skill("Kotlin")
        val seen = hashSetOf(skill)
        assertThat(skill).isNotEqualTo(otherTransientSkill)
        assertThat(skill).isEqualTo(skill)
        val originalHash = skill.hashCode()

        entityManager.persist(skill)
        entityManager.flush()
        entityManager.clear()

        val proxy = entityManager.getReference(Skill::class.java, requireNotNull(skill.id))
        entityManager.detach(proxy)
        assertThat(Hibernate.isInitialized(proxy)).isFalse()
        assertThat(skill).isEqualTo(proxy)
        assertThat(proxy).isEqualTo(skill)
        assertThat(proxy.hashCode()).isEqualTo(originalHash)
        assertThat(seen.contains(proxy)).isTrue()
        assertThat(Hibernate.isInitialized(proxy)).isFalse()
    }

    @Test
    fun `banco rejeita email duplicado`() {
        profiles.saveAndFlush(profile())

        assertThatThrownBy { entityManager.persist(profile()) }
            .isInstanceOf(ConstraintViolationException::class.java)
    }

    @Test
    fun `banco rejeita par duplicado na tabela associativa`() {
        val skill = Skill("Kotlin")
        entityManager.persist(skill)
        val profile = profile()
        profile.addSkill(skill)
        profiles.saveAndFlush(profile)

        assertThatThrownBy {
            entityManager.createNativeQuery("insert into tb_profile_skills (profile_id, skill_id) values (?, ?)")
                .setParameter(1, profile.id)
                .setParameter(2, skill.id)
                .executeUpdate()
        }.isInstanceOf(ConstraintViolationException::class.java)
    }

    @Test
    fun `banco rejeita projeto com perfil inexistente`() {
        profiles.saveAndFlush(profile())

        assertThatThrownBy {
            entityManager.createNativeQuery(
                "insert into tb_project (name, description, url, profile_id, version) values (?, ?, ?, ?, 0)",
            )
                .setParameter(1, "Projeto")
                .setParameter(2, "Descrição")
                .setParameter(3, "https://example.com/project")
                .setParameter(4, -1L)
                .executeUpdate()
        }.isInstanceOf(ConstraintViolationException::class.java)
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun `escrita concorrente com versao antiga nao sobrescreve a versao confirmada`() {
        val transaction = TransactionTemplate(transactionManager)
        val independent = TransactionTemplate(transactionManager).apply {
            propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRES_NEW
        }
        val id = requireNotNull(transaction.execute { profiles.save(profile("concurrent@example.com")).id })

        try {
            assertThatThrownBy {
                transaction.executeWithoutResult {
                    val stale = profiles.findById(id).orElseThrow()
                    independent.executeWithoutResult {
                        profiles.findById(id).orElseThrow().summary = "Versão confirmada"
                    }
                    stale.phone = "+55 11 90000-0000"
                    profiles.flush()
                }
            }.isInstanceOf(OptimisticLockingFailureException::class.java)

            val committed = transaction.execute { profiles.findById(id).orElseThrow() }
            assertThat(committed?.summary).isEqualTo("Versão confirmada")
            assertThat(committed?.phone).isNull()
        } finally {
            transaction.executeWithoutResult { profiles.deleteById(id) }
        }
    }

    private fun profile(email: String = "dev@example.com") = Profile("Dev Kotlin", email)

    private fun project(profile: Profile) =
        Project(profile, "Portfólio", "Projeto de estudo", "https://example.com/project")
}
