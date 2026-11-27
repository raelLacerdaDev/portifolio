package dev.portfolio.backend.controller

import dev.portfolio.backend.domain.entity.MediaType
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
import dev.portfolio.backend.dto.response.CourseResponse
import dev.portfolio.backend.dto.response.ExperienceResponse
import dev.portfolio.backend.dto.response.MediaResponse
import dev.portfolio.backend.dto.response.ProfileResponse
import dev.portfolio.backend.dto.response.ProjectResponse
import dev.portfolio.backend.dto.response.SkillResponse
import dev.portfolio.backend.exception.BusinessRuleException
import dev.portfolio.backend.exception.DuplicateResourceException
import dev.portfolio.backend.exception.ResourceNotFoundException
import dev.portfolio.backend.service.CourseService
import dev.portfolio.backend.service.ExperienceService
import dev.portfolio.backend.service.MediaService
import dev.portfolio.backend.service.PortfolioReader
import dev.portfolio.backend.service.PortfolioWriter
import dev.portfolio.backend.service.ProfileService
import dev.portfolio.backend.service.ProjectService
import dev.portfolio.backend.service.SkillService
import jakarta.persistence.OptimisticLockException
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.hasItems
import org.hamcrest.Matchers.not
import org.hibernate.StaleObjectStateException
import org.junit.jupiter.api.Test
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.autoconfigure.web.DataWebAutoConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.json.JsonMapper
import java.sql.SQLException
import java.time.LocalDate

@WebMvcTest(
    controllers = [
        ProfileController::class,
        ProjectController::class,
        CourseController::class,
        ExperienceController::class,
        SkillController::class,
        MediaController::class,
    ],
)
@ImportAutoConfiguration(DataWebAutoConfiguration::class)
@AutoConfigureMockMvc(addFilters = false)
class PortfolioControllersTest @Autowired constructor(
    private val mvc: MockMvc,
    private val mapper: JsonMapper,
) {
    @MockitoBean private lateinit var profiles: ProfileService
    @MockitoBean private lateinit var projects: ProjectService
    @MockitoBean private lateinit var courses: CourseService
    @MockitoBean private lateinit var experiences: ExperienceService
    @MockitoBean private lateinit var skills: SkillService
    @MockitoBean private lateinit var media: MediaService

    @Test
    fun `rotas REST de perfil`() = assertRoutes(
        "/api/profiles",
        profiles,
        ProfileRequest("Dev", "dev@example.com"),
        ProfilePatchRequest(summary = PatchField.Clear),
        """{"summary":null}""",
        ProfileResponse(7, "Dev", "dev@example.com", null, null, null, null, null),
    )

    @Test
    fun `rotas REST de projeto`() = assertRoutes(
        "/api/projects",
        projects,
        ProjectRequest(1, "Portfólio", "Descrição", "https://example.com"),
        ProjectPatchRequest(name = PatchField.Value("Novo projeto")),
        """{"name":"Novo projeto"}""",
        ProjectResponse(7, 1, "Portfólio", "Descrição", "https://example.com"),
    )

    @Test
    fun `rotas REST de curso`() = assertRoutes(
        "/api/courses",
        courses,
        CourseRequest(1, "Kotlin", 60),
        CoursePatchRequest(duration = PatchField.Value(0)),
        """{"duration":0}""",
        CourseResponse(7, 1, "Kotlin", 60, null, null),
    )

    @Test
    fun `rotas REST de experiencia`() {
        val started = LocalDate.of(2020, 1, 1)
        assertRoutes(
            "/api/experiences",
            experiences,
            ExperienceRequest(1, "Backend", "Descrição", started),
            ExperiencePatchRequest(endDate = PatchField.Value(started)),
            """{"endDate":"2020-01-01"}""",
            ExperienceResponse(7, 1, "Backend", "Descrição", started, null),
        )
    }

    @Test
    fun `rotas REST de skill`() = assertRoutes(
        "/api/skills",
        skills,
        SkillRequest("Kotlin"),
        SkillPatchRequest(name = PatchField.Value("JPA")),
        """{"name":"JPA"}""",
        SkillResponse(7, "Kotlin"),
    )

    @Test
    fun `rotas REST de media`() = assertRoutes(
        "/api/media",
        media,
        MediaRequest("https://example.com/icon.png", MediaType.ICON),
        MediaPatchRequest(caption = PatchField.Clear),
        """{"caption":null}""",
        MediaResponse(7, "https://example.com/icon.png", MediaType.ICON, null, null, null, null),
    )

    @Test
    fun `POST invalido lista campos e mensagens sem chamar o servico`() {
        mvc.perform(
            post("/api/profiles").contentType(APPLICATION_JSON).content("""{"name":" ","email":"invalido"}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.timestamp").isString)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message").value("A requisição contém dados inválidos."))
            .andExpect(jsonPath("$.path").value("/api/profiles"))
            .andExpect(jsonPath("$.errors[*].field", hasItems("email", "name")))
            .andExpect(jsonPath("$.errors[0].message").isNotEmpty)
            .andExpect(jsonPath("$.errors[0].rejectedValue").doesNotExist())
        verifyNoInteractions(profiles)
    }

    @Test
    fun `PUT e PATCH validam os DTOs inclusive quando o metodo recebe um id`() {
        mvc.perform(
            put("/api/skills/7").contentType(APPLICATION_JSON).content("""{"name":" "}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[0].field").value("name"))

        mvc.perform(
            patch("/api/media/7").contentType(MERGE_PATCH_JSON).content("""{"projectId":1,"courseId":2}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[0].field").value("ownerValid"))
        verifyNoInteractions(skills, media)
    }

    @Test
    fun `PATCH aceita JSON com a mesma semantica do merge patch`() {
        val request = SkillPatchRequest(name = PatchField.Value("JPA"))
        whenever(skills.patch(7, request)).thenReturn(SkillResponse(7, "JPA"))

        mvc.perform(patch("/api/skills/7").contentType(APPLICATION_JSON).content("""{"name":"JPA"}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("JPA"))
        verify(skills).patch(7, request)
    }

    @Test
    fun `id fora do dominio recebe erro de parametro formatado`() {
        mvc.perform(get("/api/skills/0"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[0].field").value("id"))

        mvc.perform(get("/api/skills/abc"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.path").value("/api/skills/abc"))
        verifyNoInteractions(skills)
    }

    @Test
    fun `corpo malformado retorna mensagem segura e URI sem query string`() {
        mvc.perform(
            post("/api/skills").param("debug", "private").contentType(APPLICATION_JSON).content("{"),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("O corpo da requisição é inválido."))
            .andExpect(jsonPath("$.path").value("/api/skills"))
        verifyNoInteractions(skills)
    }

    @Test
    fun `recurso inexistente retorna 404 padronizado`() {
        whenever(courses.findById(99)).thenThrow(ResourceNotFoundException("Curso", 99))

        mvc.perform(get("/api/courses/99"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").value("Curso com ID 99 não encontrado."))
            .andExpect(jsonPath("$.path").value("/api/courses/99"))
            .andExpect(jsonPath("$.errors").doesNotExist())
    }

    @Test
    fun `regra de negocio retorna 400 e duplicidade de dominio retorna 409`() {
        whenever(projects.findById(7)).thenThrow(BusinessRuleException("Operação inválida."))
        whenever(skills.create(SkillRequest("Kotlin"))).thenThrow(DuplicateResourceException("Skill já existe."))

        mvc.perform(get("/api/projects/7"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Operação inválida."))

        mvc.perform(post("/api/skills").contentType(APPLICATION_JSON).content("""{"name":"Kotlin"}"""))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("Skill já existe."))
    }

    @Test
    fun `violacao SQL de unicidade retorna 409 sem detalhes do banco`() {
        whenever(skills.create(SkillRequest("JPA"))).thenThrow(
            DataIntegrityViolationException("detalhe do banco", SQLException("índice uk_skill_name_ci", "23505")),
        )

        mvc.perform(post("/api/skills").contentType(APPLICATION_JSON).content("""{"name":"JPA"}"""))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("Conflict"))
            .andExpect(jsonPath("$.message").value("Já existe um recurso com os dados informados."))
            .andExpect(content().string(not(containsString("uk_skill_name_ci"))))
    }

    @Test
    fun `conflitos de versao retornam 409 sem expor detalhes internos`() {
        val request = SkillPatchRequest(name = PatchField.Value("JPA"))
        val failures = listOf(
            OptimisticLockException("detalhe interno"),
            StaleObjectStateException("tb_skill", 7),
            ObjectOptimisticLockingFailureException("tb_skill", 7),
        )
        failures.forEachIndexed { index, failure ->
            val id = 7L + index
            whenever(skills.patch(id, request)).thenThrow(failure)

            mvc.perform(patch("/api/skills/$id").contentType(MERGE_PATCH_JSON).content("""{"name":"JPA"}"""))
                .andExpect(status().isConflict)
                .andExpect(jsonPath("$.message").value("O registro foi alterado. Atualize os dados e tente novamente."))
                .andExpect(content().string(not(containsString("tb_skill"))))
                .andExpect(jsonPath("$.trace").doesNotExist())
        }
    }

    @Test
    fun `violacao de chave estrangeira retorna conflito compreensivel`() {
        val request = ProjectPatchRequest(skillIds = PatchField.Value(setOf(1L)))
        whenever(projects.patch(7, request)).thenThrow(
            DataIntegrityViolationException("detalhe SQL", SQLException("fk_project_skills_skill", "23503")),
        )

        mvc.perform(patch("/api/projects/7").contentType(MERGE_PATCH_JSON).content("""{"skillIds":[1]}"""))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.message").value(
                "A operação conflita com um vínculo existente ou com um recurso relacionado que já não está disponível.",
            ))
            .andExpect(content().string(not(containsString("fk_project_skills_skill"))))
    }

    @Test
    fun `falha inesperada retorna 500 sem mensagem interna ou stack trace`() {
        whenever(skills.findById(7)).thenThrow(IllegalStateException("jdbc password=privado"))
        whenever(skills.findById(8)).thenThrow(
            DataIntegrityViolationException("falha de integridade", SQLException("CHECK interna", "23514")),
        )

        listOf(7, 8).forEach { id ->
            mvc.perform(get("/api/skills/$id"))
                .andExpect(status().isInternalServerError)
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Ocorreu um erro interno. Tente novamente mais tarde."))
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(content().string(not(containsString("privado"))))
                .andExpect(content().string(not(containsString("CHECK interna"))))
        }
    }

    @Test
    fun `erros HTTP nativos preservam status e cabecalhos do framework`() {
        mvc.perform(post("/api/skills/7"))
            .andExpect(status().isMethodNotAllowed)
            .andExpect(header().string(HttpHeaders.ALLOW, containsString("PATCH")))
            .andExpect(jsonPath("$.status").value(405))

        mvc.perform(patch("/api/skills/7").contentType("text/plain").content("payload"))
            .andExpect(status().isUnsupportedMediaType)
            .andExpect(jsonPath("$.status").value(415))

        mvc.perform(get("/api/unknown"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.path").value("/api/unknown"))
        verifyNoInteractions(skills)
    }

    private fun <C : Any, P : Any, R : Any, S> assertRoutes(
        path: String,
        service: S,
        request: C,
        patchRequest: P,
        patchJson: String,
        response: R,
    ) where S : PortfolioReader<R>, S : PortfolioWriter<C, P, R> {
        val id = 7L
        val pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "id"))
        whenever(service.findAll(pageable)).thenReturn(PageImpl(listOf(response), pageable, 5))
        whenever(service.findById(id)).thenReturn(response)
        whenever(service.create(request)).thenReturn(response)
        whenever(service.update(id, request)).thenReturn(response)
        whenever(service.patch(id, patchRequest)).thenReturn(response)
        val json = mapper.writeValueAsString(request)

        mvc.perform(get(path).param("page", "1").param("size", "2").param("sort", "id,desc"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].id").value(7))
            .andExpect(jsonPath("$.page.number").value(1))
            .andExpect(jsonPath("$.page.size").value(2))
            .andExpect(jsonPath("$.page.totalElements").value(5))
        mvc.perform(get("$path/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(7))
        mvc.perform(post(path).contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(7))
        mvc.perform(put("$path/$id").contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(7))
        mvc.perform(patch("$path/$id").contentType(MERGE_PATCH_JSON).content(patchJson))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(7))
        mvc.perform(delete("$path/$id"))
            .andExpect(status().isNoContent)
            .andExpect(content().string(""))

        verify(service).findAll(pageable)
        verify(service).findById(id)
        verify(service).create(request)
        verify(service).update(id, request)
        verify(service).patch(id, patchRequest)
        verify(service).delete(id)
    }
}
