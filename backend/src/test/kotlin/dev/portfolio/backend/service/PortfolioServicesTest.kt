package dev.portfolio.backend.service

import dev.portfolio.backend.domain.entity.Course
import dev.portfolio.backend.domain.entity.Experience
import dev.portfolio.backend.domain.entity.Media
import dev.portfolio.backend.domain.entity.MediaType
import dev.portfolio.backend.domain.entity.PortfolioEntity
import dev.portfolio.backend.domain.entity.Profile
import dev.portfolio.backend.domain.entity.Project
import dev.portfolio.backend.domain.entity.Skill
import dev.portfolio.backend.dto.request.CoursePatchRequest
import dev.portfolio.backend.dto.request.CourseRequest
import dev.portfolio.backend.dto.request.ExperiencePatchRequest
import dev.portfolio.backend.dto.request.ExperienceRequest
import dev.portfolio.backend.dto.request.MediaPatchRequest
import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.request.PatchField
import dev.portfolio.backend.dto.request.ProfilePatchRequest
import dev.portfolio.backend.dto.request.ProfileRequest
import dev.portfolio.backend.dto.request.ProjectPatchRequest
import dev.portfolio.backend.dto.request.ProjectRequest
import dev.portfolio.backend.dto.request.SkillPatchRequest
import dev.portfolio.backend.dto.request.SkillRequest
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.repository.CourseRepository
import dev.portfolio.backend.repository.ExperienceRepository
import dev.portfolio.backend.repository.MediaRepository
import dev.portfolio.backend.repository.ProfileRepository
import dev.portfolio.backend.repository.ProjectRepository
import dev.portfolio.backend.repository.SkillRepository
import dev.portfolio.backend.service.impl.CourseServiceImpl
import dev.portfolio.backend.service.impl.ExperienceServiceImpl
import dev.portfolio.backend.service.impl.MediaServiceImpl
import dev.portfolio.backend.service.impl.ProfileServiceImpl
import dev.portfolio.backend.service.impl.ProjectServiceImpl
import dev.portfolio.backend.service.impl.SkillServiceImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.hibernate.exception.ConstraintViolationException
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.util.ReflectionTestUtils
import java.sql.SQLException
import java.time.LocalDate
import java.util.Optional

class PortfolioServicesTest {
    private val profiles = mock<ProfileRepository>()
    private val projects = mock<ProjectRepository>()
    private val courses = mock<CourseRepository>()
    private val experiences = mock<ExperienceRepository>()
    private val skills = mock<SkillRepository>()
    private val media = mock<MediaRepository>()
    private val authorization = mock<PortfolioWriteAuthorization>()

    private val profileService = ProfileServiceImpl(profiles, skills, authorization)
    private val projectService = ProjectServiceImpl(projects, profiles, skills, authorization)
    private val courseService = CourseServiceImpl(courses, profiles, skills, authorization)
    private val experienceService = ExperienceServiceImpl(experiences, profiles, skills, authorization)
    private val skillService = SkillServiceImpl(skills, authorization)
    private val mediaService = MediaServiceImpl(media, projects, experiences, courses, authorization)

    private val profile = Profile("Dev", "dev@example.com", githubUrl = "https://example.com/dev").withId(1)
    private val project = Project(profile, "Portfólio", "Descrição", "https://example.com/project").withId(2)
    private val course = Course(profile, "Kotlin", 180, sourceUrl = "https://example.com/course").withId(3)
    private val started = LocalDate.of(2020, 1, 1)
    private val ended = LocalDate.of(2021, 1, 1)
    private val experience = Experience(profile, "Backend", "APIs", started, ended).withId(4)
    private val kotlin = Skill("Kotlin").withId(5)

    @Test
    fun `perfil valida email e resolve skills em lote ao criar`() {
        whenever(skills.findAllById(setOf(5L))).thenReturn(listOf(kotlin))
        whenever(profiles.saveAndFlush(any<Profile>())).thenAnswer { it.getArgument<Profile>(0).withId(10) }

        val result = profileService.create(ProfileRequest("Dev", "NEW@example.com", skillIds = setOf(5)))

        assertThat(result.email).isEqualTo("NEW@example.com")
        assertThat(result.skills.single().id).isEqualTo(5)
        verify(profiles).existsByEmailIgnoreCase("NEW@example.com")
        verify(skills).findAllById(setOf(5L))
        verify(authorization).check(WriteAction.CREATE, WriteTarget(PortfolioResource.PROFILE))
    }

    @Test
    fun `perfil rejeita email duplicado e impede excluir com filhos`() {
        whenever(profiles.existsByEmailIgnoreCase("DEV@example.com")).thenReturn(true)
        whenever(profiles.findById(1)).thenReturn(Optional.of(profile))
        whenever(profiles.hasChildren(1)).thenReturn(true)

        assertThatThrownBy { profileService.create(ProfileRequest("Dev", "DEV@example.com")) }
            .isInstanceOf(DuplicateResourceException::class.java)
        assertThatThrownBy { profileService.delete(1) }.isInstanceOf(BusinessRuleException::class.java)
        verify(profiles, never()).saveAndFlush(any<Profile>())
        verify(profiles, never()).delete(any())
    }

    @Test
    fun `patch de perfil limpa opcional e skills e preserva email omitido`() {
        profile.addSkill(kotlin)
        whenever(profiles.findById(1)).thenReturn(Optional.of(profile))

        val result = profileService.patch(
            1,
            ProfilePatchRequest(githubUrl = PatchField.Clear, skillIds = PatchField.Value(emptySet())),
        )

        assertThat(result.githubUrl).isNull()
        assertThat(result.email).isEqualTo("dev@example.com")
        assertThat(result.skills).isEmpty()
        verifyNoInteractions(skills)
        verify(profiles, never()).existsByEmailIgnoreCaseAndIdNot(any(), any())
    }

    @Test
    fun `projeto criado vincula perfil e skills existentes`() {
        whenever(profiles.findById(1)).thenReturn(Optional.of(profile))
        whenever(skills.findAllById(setOf(5L))).thenReturn(listOf(kotlin))
        whenever(projects.save(any<Project>())).thenAnswer { it.getArgument<Project>(0).withId(2) }

        val result = projectService.create(ProjectRequest(1, "Portfólio", "Descrição", project.url, setOf(5)))

        assertThat(result.profileId).isEqualTo(1)
        assertThat(result.skills.single().name).isEqualTo("Kotlin")
        assertThat(profile.projects.single().id).isEqualTo(2)
        verify(authorization).check(WriteAction.CREATE, WriteTarget(PortfolioResource.PROJECT, profileId = 1))
    }

    @Test
    fun `projeto rejeita perfil ou skill inexistentes antes de salvar`() {
        whenever(profiles.findById(1)).thenReturn(Optional.of(profile))
        whenever(skills.findAllById(setOf(5L, 9L))).thenReturn(listOf(kotlin))

        assertThatThrownBy { projectService.create(ProjectRequest(9, "P", "D", project.url)) }
            .isInstanceOf(ResourceNotFoundException::class.java).hasMessageContaining("Perfil com ID 9")
        assertThatThrownBy { projectService.create(ProjectRequest(1, "P", "D", project.url, setOf(5, 9))) }
            .isInstanceOf(ResourceNotFoundException::class.java).hasMessageContaining("Skill com ID 9")
        assertThat(profile.projects).isEmpty()
        verify(projects, never()).save(any<Project>())
    }

    @Test
    fun `projeto mantém o perfil e habilidades omitidas no patch`() {
        project.addSkill(kotlin)
        whenever(projects.findById(2)).thenReturn(Optional.of(project))

        assertThatThrownBy { projectService.update(2, ProjectRequest(8, "P", "D", project.url)) }
            .isInstanceOf(BusinessRuleException::class.java)
        val result = projectService.patch(2, ProjectPatchRequest(description = PatchField.Value("Nova descrição")))

        assertThat(result.description).isEqualTo("Nova descrição")
        assertThat(result.name).isEqualTo("Portfólio")
        assertThat(result.skills.single().id).isEqualTo(5)
        verifyNoInteractions(skills)
    }

    @Test
    fun `curso aceita duracao zero e limpeza de URL opcional`() {
        whenever(courses.findById(3)).thenReturn(Optional.of(course))

        val patched = courseService.patch(
            3,
            CoursePatchRequest(duration = PatchField.Value(0), sourceUrl = PatchField.Clear),
        )
        assertThat(patched.duration).isZero()
        assertThat(patched.sourceUrl).isNull()
        assertThat(patched.name).isEqualTo("Kotlin")

        val replaced = courseService.update(3, CourseRequest(1, "Novo curso", 45, certificateUrl = "https://example.com/c"))
        assertThat(replaced.name).isEqualTo("Novo curso")
        assertThat(replaced.certificateUrl).endsWith("/c")
        verify(authorization, times(2)).check(WriteAction.UPDATE, WriteTarget(PortfolioResource.COURSE, 3, 1))
    }

    @Test
    fun `experiencia verifica o intervalo final antes de aplicar patch`() {
        whenever(experiences.findById(4)).thenReturn(Optional.of(experience))
        assertThatThrownBy {
            experienceService.patch(4, ExperiencePatchRequest(startDate = PatchField.Value(ended.plusDays(1))))
        }.isInstanceOf(BusinessRuleException::class.java)
        assertThat(experience.startDate).isEqualTo(started)

        val result = experienceService.patch(4, ExperiencePatchRequest(endDate = PatchField.Clear))
        assertThat(result.endDate).isNull()
        assertThat(result.startDate).isEqualTo(started)
    }

    @Test
    fun `experiencia rejeita intervalo invertido na criacao e no PUT`() {
        whenever(experiences.findById(4)).thenReturn(Optional.of(experience))
        val inverted = ExperienceRequest(1, "Backend", "APIs", ended, started)

        assertThatThrownBy { experienceService.create(inverted) }.isInstanceOf(BusinessRuleException::class.java)
        assertThatThrownBy { experienceService.update(4, inverted) }.isInstanceOf(BusinessRuleException::class.java)
        verifyNoInteractions(profiles)
        assertThat(experience.endDate).isEqualTo(ended)
    }

    @Test
    fun `skill consulta duplicidade sem diferenciar maiusculas e permite mudar a propria caixa`() {
        whenever(skills.existsByNameIgnoreCase("kotlin")).thenReturn(true)
        whenever(skills.findById(5)).thenReturn(Optional.of(kotlin))

        assertThatThrownBy { skillService.create(SkillRequest(" kotlin ")) }
            .isInstanceOf(DuplicateResourceException::class.java)
        val result = skillService.patch(5, SkillPatchRequest(PatchField.Value("KOTLIN")))

        assertThat(result.name).isEqualTo("KOTLIN")
        verify(skills).existsByNameIgnoreCaseAndIdNot("KOTLIN", 5)
        verify(skills).flush()
    }

    @Test
    fun `skill vinculada nao pode ser apagada e id ausente recebe erro semantico`() {
        whenever(skills.findById(5)).thenReturn(Optional.of(kotlin))
        whenever(skills.hasLinks(5)).thenReturn(true)

        assertThatThrownBy { skillService.delete(5) }.isInstanceOf(BusinessRuleException::class.java)
        assertThatThrownBy { skillService.findById(77) }
            .isInstanceOf(ResourceNotFoundException::class.java).hasMessageContaining("77")
        verify(skills, never()).delete(any())
    }

    @Test
    fun `conflito na restricao de unicidade e convertido em erro de dominio`() {
        val violation = ConstraintViolationException("duplicate", SQLException("duplicate", "23505"), "uk_skill_name_ci")
        whenever(skills.saveAndFlush(any<Skill>())).thenThrow(DataIntegrityViolationException("duplicate", violation))

        assertThatThrownBy { skillService.create(SkillRequest("Kotlin")) }
            .isInstanceOf(DuplicateResourceException::class.java)
    }

    @Test
    fun `media resolve dono e sincroniza a colecao na criacao`() {
        whenever(projects.findById(2)).thenReturn(Optional.of(project))
        whenever(media.save(any<Media>())).thenAnswer { it.getArgument<Media>(0).withId(6) }

        val result = mediaService.create(MediaRequest(project.url, MediaType.IMAGE, projectId = 2))

        assertThat(result.projectId).isEqualTo(2)
        assertThat(project.media.single().id).isEqualTo(6)
        verify(authorization).check(WriteAction.CREATE, WriteTarget(PortfolioResource.MEDIA, profileId = 1))
    }

    @Test
    fun `media rejeita multiplos donos e dono inexistente`() {
        val request = MediaRequest(project.url, MediaType.IMAGE, projectId = 2, courseId = 3)
        assertThatThrownBy { mediaService.create(request) }.isInstanceOf(BusinessRuleException::class.java)
        assertThatThrownBy { mediaService.create(request.copy(projectId = null)) }
            .isInstanceOf(ResourceNotFoundException::class.java).hasMessageContaining("Curso com ID 3")
        verify(media, never()).save(any<Media>())
    }

    @Test
    fun `patch de media combina donos persistidos e preserva ciclo de vida do orfao`() {
        val asset = Media(project.url, MediaType.IMAGE, "Legenda", project = project).withId(6)
        whenever(media.findByIdForUpdate(6)).thenReturn(asset)

        assertThatThrownBy { mediaService.patch(6, MediaPatchRequest(courseId = PatchField.Value(3))) }
            .isInstanceOf(BusinessRuleException::class.java).hasMessageContaining("no máximo um dono")
        assertThatThrownBy { mediaService.patch(6, MediaPatchRequest(projectId = PatchField.Clear)) }
            .isInstanceOf(BusinessRuleException::class.java).hasMessageContaining("fixo")

        assertThat(mediaService.patch(6, MediaPatchRequest(caption = PatchField.Clear)).caption).isNull()
        assertThat(asset.project).isSameAs(project)
        mediaService.delete(6)
        assertThat(project.media).isEmpty()
        verify(media, never()).delete(any())
    }

    @Test
    fun `media avulsa pode receber um dono com verificacao do escopo de destino`() {
        val asset = Media(project.url, MediaType.ICON).withId(6)
        whenever(media.findByIdForUpdate(6)).thenReturn(asset)
        whenever(experiences.findById(4)).thenReturn(Optional.of(experience))

        val result = mediaService.patch(6, MediaPatchRequest(experienceId = PatchField.Value(4)))

        assertThat(result.experienceId).isEqualTo(4)
        assertThat(experience.media).containsExactly(asset)
        verify(authorization).check(WriteAction.UPDATE, WriteTarget(PortfolioResource.MEDIA, 6))
        verify(authorization).check(WriteAction.UPDATE, WriteTarget(PortfolioResource.MEDIA, 6, 1))
    }

    @Test
    fun `autorizacao negada impede mutacao e leitura paginada usa desempate por id`() {
        whenever(projects.findById(2)).thenReturn(Optional.of(project))
        doThrow(SecurityException("acesso negado")).whenever(authorization)
            .check(WriteAction.UPDATE, WriteTarget(PortfolioResource.PROJECT, 2, 1))
        val requested = PageRequest.of(0, 5, Sort.by("name"))
        val normalized = PageRequest.of(0, 5, Sort.by("name", "id"))
        whenever(projects.findPageWithDetails(normalized)).thenReturn(PageImpl(listOf(project)))

        assertThatThrownBy { projectService.patch(2, ProjectPatchRequest(name = PatchField.Value("Novo"))) }
            .isInstanceOf(SecurityException::class.java)
        assertThat(projectService.findAll(requested).content.single().name).isEqualTo("Portfólio")
        verify(projects).findPageWithDetails(normalized)
        assertThatThrownBy { projectService.findAll(PageRequest.of(0, 5, Sort.by("profile.name"))) }
            .isInstanceOf(BusinessRuleException::class.java)
    }

    private fun <T : PortfolioEntity> T.withId(id: Long): T {
        ReflectionTestUtils.setField(this, "id", id)
        return this
    }
}
