package dev.portfolio.backend.dto.request

import dev.portfolio.backend.domain.entity.MediaType
import jakarta.validation.Validation
import jakarta.validation.constraints.Size
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import tools.jackson.core.JacksonException
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.time.LocalDate

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RequestValidationTest {
    private val factory = Validation.buildDefaultValidatorFactory()
    private val validator = factory.validator
    private val mapper = jacksonObjectMapper()
    private val past = LocalDate.of(2020, 1, 1)
    private val future = LocalDate.now().plusDays(2)
    private val url = "https://example.com"
    private val longUrl = "$url/${"a".repeat(2048)}"
    private val longName = "a".repeat(151)

    @AfterAll
    fun closeFactory() = factory.close()

    @TestFactory
    fun `requests completos validos`(): List<DynamicTest> =
        listOf(
            ProfileRequest("Dev", "dev@example.com", githubUrl = url, phone = "+55 11 90000-0000", skillIds = setOf(1)),
            ProjectRequest(1, "Projeto", "Descrição", url, setOf(1)),
            CourseRequest(1, "Kotlin", 0, sourceUrl = url),
            ExperienceRequest(1, "Backend", "Descrição", past, endDate = past),
            SkillRequest("Kotlin"),
            MediaRequest(url, MediaType.IMAGE, projectId = 1),
            MediaRequest(url, MediaType.DOCUMENT),
        ).map { dto ->
            dynamicTest(dto.toString()) {
                assertValid(dto)
                assertValid(mapper.readValue(mapper.writeValueAsString(dto), dto.javaClass))
            }
        }

    @TestFactory
    fun `requests completos invalidos`(): List<DynamicTest> = listOf(
        invalid(
            ProfileRequest(
                " ", "dev.example.com", linkedinUrl = "ftp://example.com", githubUrl = longUrl,
                leetcodeUrl = "https:///profile", phone = "telefone".repeat(4), summary = "  ", skillIds = setOf(0),
            ),
            "name", "email", "linkedinUrl", "githubUrl", "leetcodeUrl", "phone", "summary", "skillIds",
        ),
        invalid(ProfileRequest(longName, "${"a".repeat(255)}@example.com"), "name", "email"),
        invalid(ProjectRequest(0, longName, " ", "https://"), "profileId", "name", "description", "url"),
        invalid(
            CourseRequest(-1, " ", -1, sourceUrl = "example.com", certificateUrl = longUrl, skillIds = setOf(-1)),
            "profileId", "name", "duration", "sourceUrl", "certificateUrl", "skillIds",
        ),
        invalid(ExperienceRequest(0, " ", " ", future, past), "profileId", "name", "description", "startDate", "dateRangeValid"),
        invalid(ExperienceRequest(1, longName, "Descrição", past, future), "name", "endDate"),
        invalid(SkillRequest(" "), "name"),
        invalid(SkillRequest(longName), "name"),
        invalid(
            MediaRequest("javascript:alert(1)", MediaType.IMAGE, "a".repeat(256), 1, 0, -1),
            "url", "caption", "experienceId", "courseId", "ownerValid",
        ),
    ).map { case ->
        dynamicTest("${case.dto.javaClass.simpleName} rejeita ${case.paths}") {
            assertInvalid(case.dto, case.paths)
        }
    }

    @TestFactory
    fun `patches validos e invalidos apos desserializacao`(): List<DynamicTest> = listOf(
        PatchCase(
            ProfilePatchRequest::class.java, """{"email":"dev@example.com","phone":null,"skillIds":[]}""",
            """{"name":" ","email":"inválido","githubUrl":"https:///dev","leetcodeUrl":"$longUrl","phone":"abc","skillIds":[0]}""",
            setOf("name", "email", "githubUrl", "leetcodeUrl", "phone", "skillIds"),
        ),
        PatchCase(
            ProjectPatchRequest::class.java, """{"description":"Nova descrição","url":"$url"}""",
            """{"name":"$longName","description":" ","url":"http://","skillIds":[-1]}""",
            setOf("name", "description", "url", "skillIds"),
        ),
        PatchCase(
            CoursePatchRequest::class.java, """{"duration":0,"sourceUrl":null,"certificateUrl":"$url"}""",
            """{"name":" ","duration":-1,"sourceUrl":"ftp://example.com","certificateUrl":"$longUrl","skillIds":[0]}""",
            setOf("name", "duration", "sourceUrl", "certificateUrl", "skillIds"),
        ),
        PatchCase(
            ExperiencePatchRequest::class.java, """{"startDate":"$past","endDate":null}""",
            """{"name":"$longName","description":" ","startDate":"$future","endDate":"$past","skillIds":[0]}""",
            setOf("name", "description", "startDate", "dateRangeValid", "skillIds"),
        ),
        PatchCase(
            SkillPatchRequest::class.java, """{"name":"Kotlin"}""", """{"name":"$longName"}""", setOf("name"),
        ),
        PatchCase(
            MediaPatchRequest::class.java, """{"type":"VIDEO","caption":null,"courseId":1}""",
            """{"url":"file:///a.png","caption":" ","projectId":1,"experienceId":0,"courseId":-1}""",
            setOf("url", "caption", "experienceId", "courseId", "ownerValid"),
        ),
    ).flatMap { case ->
        listOf(
            dynamicTest("${case.type.simpleName} aceita valores válidos") {
                assertValid(mapper.readValue(case.valid, case.type))
                assertValid(mapper.readValue("{}", case.type))
            },
            dynamicTest("${case.type.simpleName} rejeita ${case.paths}") {
                assertInvalid(mapper.readValue(case.invalid, case.type), case.paths)
            },
        )
    }

    @Test
    fun `patch distingue ausencia limpeza valor zero e lista vazia`() {
        val omitted = mapper.readValue("{}", CoursePatchRequest::class.java)
        val changed = mapper.readValue(
            """{"sourceUrl":null,"duration":0,"skillIds":[]}""",
            CoursePatchRequest::class.java,
        )

        assertThat(omitted.sourceUrl).isSameAs(PatchField.Omitted)
        assertThat(omitted.duration).isSameAs(PatchField.Omitted)
        assertThat(omitted.skillIds).isSameAs(PatchField.Omitted)
        assertThat(changed.sourceUrl).isSameAs(PatchField.Clear)
        assertThat(changed.duration).isEqualTo(PatchField.Value(0L))
        assertThat(changed.skillIds).isEqualTo(PatchField.Value(emptySet<Long>()))
        assertValid(changed)
    }

    @TestFactory
    fun `patch rejeita limpar campos obrigatorios`(): List<DynamicTest> = listOf(
        Triple(ProfilePatchRequest::class.java, """{"name":null,"email":null,"skillIds":null}""", setOf("name", "email", "skillIds")),
        Triple(ProjectPatchRequest::class.java, """{"description":null,"url":null}""", setOf("description", "url")),
        Triple(CoursePatchRequest::class.java, """{"duration":null}""", setOf("duration")),
        Triple(ExperiencePatchRequest::class.java, """{"startDate":null}""", setOf("startDate")),
        Triple(SkillPatchRequest::class.java, """{"name":null}""", setOf("name")),
        Triple(MediaPatchRequest::class.java, """{"url":null,"type":null}""", setOf("url", "type")),
    ).map { (type, json, paths) ->
        dynamicTest(type.simpleName) { assertInvalid(mapper.readValue(json, type), paths) }
    }

    @Test
    fun `patch aceita limpar o fim e valida data futura ou intervalo invertido`() {
        assertValid(mapper.readValue("""{"endDate":null}""", ExperiencePatchRequest::class.java))
        assertValid(mapper.readValue("""{"endDate":"$past"}""", ExperiencePatchRequest::class.java))
        assertInvalid(ExperiencePatchRequest(endDate = PatchField.Value(future)), setOf("endDate"))
        assertInvalid(
            ExperiencePatchRequest(startDate = PatchField.Value(past.plusDays(1)), endDate = PatchField.Value(past)),
            setOf("dateRangeValid"),
        )
    }

    @Test
    fun `vinculo opcional nulo e aceito e ids nulos em colecoes sao rejeitados`() {
        val media = mapper.readValue("""{"projectId":null,"experienceId":2}""", MediaPatchRequest::class.java)
        assertThat(media.projectId).isSameAs(PatchField.Clear)
        assertThat(media.experienceId).isEqualTo(PatchField.Value(2L))
        assertValid(media)
        val invalidFullJson = """{"name":"Dev","email":"dev@example.com","skillIds":[null]}"""
        assertThatThrownBy { mapper.readValue(invalidFullJson, ProfileRequest::class.java) }
            .isInstanceOf(JacksonException::class.java)
        assertInvalid(
            mapper.readValue("""{"skillIds":[null]}""", ProfilePatchRequest::class.java),
            setOf("skillIds"),
        )
    }

    @Test
    fun `campos primitivos obrigatorios ausentes ou nulos falham no JSON`() {
        listOf(
            """{"profileId":1,"name":"Kotlin"}""",
            """{"profileId":1,"name":"Kotlin","duration":null}""",
            """{"name":"Kotlin","duration":0}""",
            """{"profileId":null,"name":"Kotlin","duration":0}""",
        ).forEach { json ->
            assertThatThrownBy { mapper.readValue(json, CourseRequest::class.java) }
                .isInstanceOf(JacksonException::class.java)
        }
        assertValid(mapper.readValue("""{"profileId":1,"name":"Kotlin","duration":0}""", CourseRequest::class.java))
    }

    @Test
    fun `tipo inexistente e rejeitado na criacao e no patch`() {
        assertThatThrownBy { mapper.readValue("""{"url":"$url","type":"AUDIO"}""", MediaRequest::class.java) }
            .isInstanceOf(JacksonException::class.java)
        assertThatThrownBy { mapper.readValue("""{"type":"AUDIO"}""", MediaPatchRequest::class.java) }
            .isInstanceOf(JacksonException::class.java)
    }

    @Test
    fun `limites de URL e legenda reproduzem os limites das colunas`() {
        val maxUrl = "$url/${"a".repeat(2048 - url.length - 1)}"
        assertValid(MediaRequest(maxUrl, MediaType.IMAGE, "a".repeat(255)))
        val violations = validator.validate(MediaPatchRequest(url = PatchField.Value(longUrl)))
        assertThat(violations).anySatisfy {
            assertThat(it.propertyPath.toString()).isEqualTo("url")
            assertThat(it.constraintDescriptor.annotation).isInstanceOf(Size::class.java)
        }
    }

    private fun assertValid(dto: Any) {
        assertThat(validator.validate(dto)).isEmpty()
    }

    private fun assertInvalid(dto: Any, paths: Set<String>) {
        val actual = validator.validate(dto).map { it.propertyPath.iterator().next().name }.toSet()
        assertThat(actual).containsExactlyInAnyOrderElementsOf(paths)
    }

    private fun invalid(dto: Any, vararg paths: String) = InvalidCase(dto, paths.toSet())

    private data class InvalidCase(val dto: Any, val paths: Set<String>)

    private data class PatchCase(val type: Class<*>, val valid: String, val invalid: String, val paths: Set<String>)
}
