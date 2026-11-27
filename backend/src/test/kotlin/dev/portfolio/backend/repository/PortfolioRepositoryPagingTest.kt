package dev.portfolio.backend.repository

import dev.portfolio.backend.config.PortfolioAuthorizationConfig
import dev.portfolio.backend.domain.entity.Course
import dev.portfolio.backend.domain.entity.Experience
import dev.portfolio.backend.domain.entity.Media
import dev.portfolio.backend.domain.entity.MediaType
import dev.portfolio.backend.domain.entity.Profile
import dev.portfolio.backend.domain.entity.Project
import dev.portfolio.backend.domain.entity.Skill
import dev.portfolio.backend.dto.request.MediaPatchRequest
import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.request.PatchField
import dev.portfolio.backend.dto.request.SkillRequest
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.service.CourseService
import dev.portfolio.backend.service.ExperienceService
import dev.portfolio.backend.service.MediaService
import dev.portfolio.backend.service.ProfileService
import dev.portfolio.backend.service.ProjectService
import dev.portfolio.backend.service.SkillService
import dev.portfolio.backend.service.impl.CourseServiceImpl
import dev.portfolio.backend.service.impl.ExperienceServiceImpl
import dev.portfolio.backend.service.impl.MediaServiceImpl
import dev.portfolio.backend.service.impl.ProfileServiceImpl
import dev.portfolio.backend.service.impl.ProjectServiceImpl
import dev.portfolio.backend.service.impl.SkillServiceImpl
import jakarta.validation.ConstraintViolationException
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.hibernate.SessionFactory
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.test.context.support.WithMockUser
import java.time.LocalDate

@DataJpaTest(
    showSql = false,
    properties = [
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "spring.datasource.url=\${PORTFOLIO_TEST_JDBC_URL:jdbc:h2:mem:portfolio_paging}",
        "spring.datasource.username=\${PORTFOLIO_TEST_JDBC_USER:sa}",
        "spring.datasource.password=\${PORTFOLIO_TEST_JDBC_PASSWORD:}",
    ],
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@WithMockUser(roles = ["ADMIN"])
@ImportAutoConfiguration(ValidationAutoConfiguration::class)
@Import(
    PortfolioAuthorizationConfig::class,
    ProfileServiceImpl::class,
    ProjectServiceImpl::class,
    CourseServiceImpl::class,
    ExperienceServiceImpl::class,
    SkillServiceImpl::class,
    MediaServiceImpl::class,
)
class PortfolioRepositoryPagingTest @Autowired constructor(
    private val entityManager: EntityManager,
    private val profiles: ProfileRepository,
    private val skills: SkillRepository,
    private val media: MediaRepository,
    private val profileService: ProfileService,
    private val projectService: ProjectService,
    private val courseService: CourseService,
    private val experienceService: ExperienceService,
    private val skillService: SkillService,
    private val mediaService: MediaService,
) {
    private val stats get() = entityManager.entityManagerFactory.unwrap(SessionFactory::class.java).statistics

    @Test
    fun `projetos cursos e experiencias paginam em SQL e carregam as duas colecoes em quatro consultas`() {
        val records = seedRecords()
        val pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "name"))

        val projectPage = withStatementCount(4) { projectService.findAll(pageable) }
        assertFirstPage(projectPage, records.reversed().take(2).map { it.projectId }) { it.id }
        projectPage.content.forEach { item ->
            assertThat(item.skills).hasSize(2)
            assertThat(item.media).hasSize(2).allSatisfy { assertThat(it.projectId).isEqualTo(item.id) }
        }
        assertThat(stats.prepareStatementCount).isEqualTo(4)

        entityManager.clear()
        val singleProject = withStatementCount(4) { projectService.findAll(PageRequest.of(0, 1)) }
        assertThat(singleProject.content.single().media).hasSize(2)
        assertThat(singleProject.content.single().skills).hasSize(2)

        entityManager.clear()
        val coursePage = withStatementCount(4) { courseService.findAll(pageable) }
        assertFirstPage(coursePage, records.reversed().take(2).map { it.courseId }) { it.id }
        coursePage.content.forEach { item ->
            assertThat(item.skills).hasSize(2)
            assertThat(item.media).hasSize(2).allSatisfy { assertThat(it.courseId).isEqualTo(item.id) }
        }

        entityManager.clear()
        val experiencePage = withStatementCount(4) { experienceService.findAll(pageable) }
        assertFirstPage(experiencePage, records.reversed().take(2).map { it.experienceId }) { it.id }
        experiencePage.content.forEach { item ->
            assertThat(item.skills).hasSize(2)
            assertThat(item.media).hasSize(2).allSatisfy { assertThat(it.experienceId).isEqualTo(item.id) }
        }

        entityManager.clear()
        val lastPage = withStatementCount(3) { projectService.findAll(pageable.next()) }
        assertThat(lastPage.content.map { it.id }).containsExactly(records.first().projectId)
        assertThat(lastPage.totalElements).isEqualTo(3)
    }

    @Test
    fun `perfil skills e midias mantem contagem correta e quantidade fixa de consultas`() {
        val records = seedRecords()
        val pageable = PageRequest.of(0, 2)

        val profilePage = withStatementCount(3) { profileService.findAll(pageable) }
        assertFirstPage(profilePage, records.take(2).map { it.profileId }) { it.id }
        assertThat(profilePage.content).allSatisfy { assertThat(it.skills).hasSize(2) }

        entityManager.clear()
        val skillPage = withStatementCount(2) { skillService.findAll(pageable) }
        assertThat(skillPage.totalElements).isEqualTo(3)
        assertThat(skillPage.content.map { it.name }).containsExactly("Kotlin", "PostgreSQL")

        entityManager.clear()
        val mediaPage = withStatementCount(2) { mediaService.findAll(pageable) }
        assertThat(mediaPage.totalElements).isEqualTo(18)
        val first = records.first()
        assertThat(mediaPage.content).hasSize(2).allSatisfy {
            assertThat(
                it.projectId == first.projectId || it.courseId == first.courseId || it.experienceId == first.experienceId,
            ).isTrue()
        }
    }

    @Test
    fun `midias por dono paginam sem contar registros de outro dono`() {
        val record = seedRecords().first()
        val pageable = PageRequest.of(0, 1, Sort.by("id"))

        assertThat(withStatementCount(2) { media.findByProjectId(record.projectId, pageable) }.totalElements).isEqualTo(2)
        assertThat(withStatementCount(2) { media.findByCourseId(record.courseId, pageable) }.totalElements).isEqualTo(2)
        assertThat(withStatementCount(2) { media.findByExperienceId(record.experienceId, pageable) }.totalElements)
            .isEqualTo(2)
    }

    @Test
    fun `consulta detalhada preserva registros sem skills nem midias e evita SQL ao mapear`() {
        val profile = profiles.saveAndFlush(Profile("Dev", "dev@example.com"))
        val project = Project(profile, "Portfólio", "Descrição", "https://example.com/project")
        profile.addProject(project)
        entityManager.flush()
        entityManager.clear()

        val result = withStatementCount(2) { projectService.findById(requireNotNull(project.id)) }

        assertThat(result.media).isEmpty()
        assertThat(result.skills).isEmpty()
        assertThat(result.profileId).isEqualTo(profile.id)
    }

    @Test
    fun `consultas de existencia detectam caixa e referencias sem carregar colecoes`() {
        val records = seedRecords()
        val profileId = records.first().profileId
        val kotlinId = skills.findPage(PageRequest.of(0, 1, Sort.by("id"))).content.single().id!!

        assertThat(profiles.existsByEmailIgnoreCase("DEV1@EXAMPLE.COM")).isTrue()
        assertThat(profiles.existsByEmailIgnoreCaseAndIdNot("DEV1@EXAMPLE.COM", profileId)).isFalse()
        assertThat(skills.existsByNameIgnoreCase("kotlin")).isTrue()
        assertThat(skills.existsByNameIgnoreCaseAndIdNot("KOTLIN", kotlinId)).isFalse()
        assertThat(withStatementCount(1) { profiles.hasChildren(profileId) }).isTrue()
        assertThat(withStatementCount(1) { skills.hasLinks(kotlinId) }).isTrue()
        assertThatThrownBy { skillService.create(SkillRequest("kotlin")) }
            .isInstanceOf(DuplicateResourceException::class.java)
    }

    @Test
    fun `a validacao do contrato de escrita funciona no proxy do servico`() {
        assertThatThrownBy { skillService.create(SkillRequest(" ")) }
            .isInstanceOf(ConstraintViolationException::class.java).hasMessageContaining("request.name")
    }

    @Test
    fun `servico persiste o primeiro dono da midia e exclui o orfao atraves da colecao`() {
        val record = seedRecords().first()
        val created = mediaService.create(MediaRequest("https://example.com/icon.png", MediaType.ICON))
        val attached = mediaService.patch(created.id, MediaPatchRequest(projectId = PatchField.Value(record.projectId)))
        assertThat(attached.projectId).isEqualTo(record.projectId)
        entityManager.flush()
        entityManager.clear()

        assertThat(media.findById(created.id).orElseThrow().project?.id).isEqualTo(record.projectId)
        mediaService.delete(created.id)
        entityManager.flush()
        entityManager.clear()

        assertThat(media.existsById(created.id)).isFalse()
        assertThat(projectService.findById(record.projectId).media).hasSize(2)
    }

    private fun seedRecords(): List<Record> {
        val kotlin = skills.save(Skill("Kotlin"))
        val postgres = skills.save(Skill("PostgreSQL"))
        skills.save(Skill("JPA"))
        val records = (1..3).map { number ->
            val profile = Profile("Perfil $number", "dev$number@example.com")
            val project = Project(profile, "Projeto $number", "Descrição", "https://example.com/project")
            val course = Course(profile, "Curso $number", 60)
            val experience = Experience(profile, "Experiência $number", "Descrição", LocalDate.of(2020, 1, 1))
            listOf(kotlin, postgres).forEach { skill ->
                profile.addSkill(skill)
                project.addSkill(skill)
                course.addSkill(skill)
                experience.addSkill(skill)
            }
            profile.addProject(project)
            profile.addCourse(course)
            profile.addExperience(experience)
            repeat(2) { index ->
                val url = "https://example.com/$number/$index.png"
                Media(url, MediaType.IMAGE, project = project)
                Media(url, MediaType.IMAGE, course = course)
                Media(url, MediaType.IMAGE, experience = experience)
            }
            profiles.saveAndFlush(profile)
            Record(requireNotNull(profile.id), requireNotNull(project.id), requireNotNull(course.id), requireNotNull(experience.id))
        }
        entityManager.clear()
        return records
    }

    private fun <T> withStatementCount(expected: Long, query: () -> T): T {
        stats.clear()
        val result = query()
        assertThat(stats.prepareStatementCount).isEqualTo(expected)
        return result
    }

    private fun <T : Any> assertFirstPage(page: Page<T>, ids: List<Long>, getId: (T) -> Long) {
        assertThat(page.totalElements).isEqualTo(3)
        assertThat(page.totalPages).isEqualTo(2)
        assertThat(page.content.map(getId)).containsExactlyElementsOf(ids)
    }

    private data class Record(val profileId: Long, val projectId: Long, val courseId: Long, val experienceId: Long)
}
