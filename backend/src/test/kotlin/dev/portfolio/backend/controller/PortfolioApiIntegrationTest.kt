package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.SkillRequest
import dev.portfolio.backend.security.ADMIN_AUTHORITY
import dev.portfolio.backend.security.BEARER_SCHEME
import dev.portfolio.backend.security.JwtTokenProvider
import dev.portfolio.backend.service.SkillService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.json.JsonMapper
import java.util.Base64

@SpringBootTest(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:portfolio_api",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
    ],
)
@AutoConfigureMockMvc
class PortfolioApiIntegrationTest @Autowired constructor(
    private val mvc: MockMvc,
    private val mapper: JsonMapper,
    private val tokens: JwtTokenProvider,
    private val skillService: SkillService,
) {
    @Test
    fun `OpenAPI documenta os recursos e os tipos JSON do patch`() {
        val result = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk).andReturn()
        val document = mapper.readTree(result.response.contentAsByteArray)
        val paths = document.path("paths")

        for (resource in listOf("profiles", "projects", "courses", "experiences", "skills", "media")) {
            val collection = paths.path("/api/$resource")
            val item = paths.path("/api/$resource/{id}")
            assertThat(collection.propertyNames()).containsExactlyInAnyOrder("get", "post")
            assertThat(item.propertyNames()).containsExactlyInAnyOrder("get", "put", "patch", "delete")
            assertThat(collection.path("post").path("responses").has("201")).isTrue()
            assertThat(item.path("delete").path("responses").has("204")).isTrue()
            assertThat(item.path("patch").path("requestBody").path("content").has(MERGE_PATCH_JSON)).isTrue()
            assertThat(collection.path("get").has("security")).isFalse()
            assertThat(collection.path("post").path("security").get(0).has(BEARER_SCHEME)).isTrue()
            assertThat(item.path("put").path("security").get(0).has(BEARER_SCHEME)).isTrue()
            assertThat(item.path("patch").path("security").get(0).has(BEARER_SCHEME)).isTrue()
            assertThat(item.path("delete").path("security").get(0).has(BEARER_SCHEME)).isTrue()
        }

        assertThat(paths.path("/api/auth/login").path("post").has("security")).isFalse()
        val bearer = document.path("components").path("securitySchemes").path(BEARER_SCHEME)
        assertThat(bearer.path("scheme").stringValue()).isEqualTo("bearer")

        val schemas = document.path("components").path("schemas")
        val profilePatch = schemas.path("ProfilePatchRequest")
        val profileFields = profilePatch.path("properties")
        assertThat(profilePatch.path("required").size()).isZero()
        assertThat(profileFields.path("name").path("type").stringValue()).isEqualTo("string")
        assertThat(profileFields.path("skillIds").path("type").stringValue()).isEqualTo("array")
        assertThat(profileFields.path("skillIds").path("items").path("type").stringValue()).isEqualTo("integer")
        assertThat(schemas.path("CoursePatchRequest").path("properties").path("duration").path("type").stringValue())
            .isEqualTo("integer")
        val nullableOwnerType = schemas.path("MediaPatchRequest").path("properties").path("projectId").path("type")
        assertThat(nullableOwnerType.values().map { it.stringValue() }).containsExactlyInAnyOrder("integer", "null")
        val endDate = schemas.path("ExperiencePatchRequest").path("properties").path("endDate")
        assertThat(endDate.path("format").stringValue()).isEqualTo("date")
    }

    @Test
    fun `fluxo HTTP real persiste valida duplicidade atualiza e exclui skill`() {
        val authorization = "Bearer ${login()}"
        val body = """{"name":"Kotlin Web"}"""
        val created = mvc.perform(
            post("/api/skills").header(HttpHeaders.AUTHORIZATION, authorization).contentType(APPLICATION_JSON).content(body),
        )
            .andExpect(status().isCreated)
            .andReturn()
        val id = mapper.readTree(created.response.contentAsByteArray).path("id").asLong()

        mvc.perform(
            post("/api/skills").header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(APPLICATION_JSON).content("""{"name":"KOTLIN WEB"}"""),
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.status").value(409))

        mvc.perform(
            patch("/api/skills/$id").header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MERGE_PATCH_JSON).content("""{"name":"Kotlin MVC"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Kotlin MVC"))

        mvc.perform(get("/api/skills"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].name").value("Kotlin MVC"))
            .andExpect(jsonPath("$.page.totalElements").value(1))

        mvc.perform(delete("/api/skills/$id").header(HttpHeaders.AUTHORIZATION, authorization))
            .andExpect(status().isNoContent)
        mvc.perform(get("/api/skills/$id"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.status").value(404))
    }

    @Test
    fun `login autentica com BCrypt e entrega JWT sem cache nem sessao`() {
        val token = tokens.decode(login(TEST_EMAIL.uppercase()))

        assertThat(token.subject).isEqualTo(TEST_EMAIL)
        assertThat(token.getClaimAsStringList(JwtTokenProvider.AUTHORITIES_CLAIM)).containsExactly(ADMIN_AUTHORITY)
        assertThat(token.claims).doesNotContainKeys("password", "credentials")

        mvc.perform(post("/api/skills").contentType(APPLICATION_JSON).content(SKILL_BODY))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `senha incorreta e email desconhecido retornam o mesmo 401`() {
        val credentials = listOf(TEST_EMAIL to "senha errada", "unknown@example.com" to TEST_PASSWORD)
        credentials.forEach { (email, password) ->
            val body = mapper.writeValueAsString(mapOf("email" to email, "password" to password))
            mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized)
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.message").value("Credenciais inválidas."))
                .andExpect(jsonPath("$.accessToken").doesNotExist())
        }
    }

    @Test
    fun `login valida dados e limite BCrypt em bytes UTF-8`() {
        val body = mapper.writeValueAsString(mapOf("email" to "invalido", "password" to "á".repeat(37)))
        mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[0].field").value("email"))
            .andExpect(jsonPath("$.errors[1].message").value("A senha deve ter no máximo 72 bytes em UTF-8."))
    }

    @Test
    fun `leituras e Swagger sao publicos e os quatro verbos de escrita exigem Bearer`() {
        mvc.perform(get("/api/skills")).andExpect(status().isOk)
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk)

        listOf(
            post("/api/skills").contentType(APPLICATION_JSON).content(SKILL_BODY),
            put("/api/skills/7").contentType(APPLICATION_JSON).content(SKILL_BODY),
            patch("/api/skills/7").contentType(MERGE_PATCH_JSON).content(SKILL_BODY),
            delete("/api/skills/7"),
        ).forEach { request ->
            val result = mvc.perform(request)
                .andExpect(status().isUnauthorized)
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Autenticação necessária."))
                .andReturn()
            assertThat(result.request.getSession(false)).isNull()
        }
    }

    @Test
    fun `Bearer valido sem ADMIN recebe 403 nos seis recursos`() {
        val authentication = UsernamePasswordAuthenticationToken.authenticated(
            "reader@example.com", null, listOf(SimpleGrantedAuthority("ROLE_USER")),
        )
        val authorization = "Bearer ${tokens.issue(authentication).tokenValue}"
        val payloads = mapOf(
            "profiles" to """{"name":"Dev","email":"dev@example.com"}""",
            "projects" to """{"profileId":1,"name":"P","description":"D","url":"https://example.com"}""",
            "courses" to """{"profileId":1,"name":"C","duration":30}""",
            "experiences" to """{"profileId":1,"name":"E","description":"D","startDate":"2020-01-01"}""",
            "skills" to SKILL_BODY,
            "media" to """{"url":"https://example.com/photo.jpg","type":"IMAGE"}""",
        )
        for ((resource, payload) in payloads) {
            val path = "/api/$resource"
            mvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden)
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.message").value("Acesso negado."))
        }
    }

    @Test
    fun `Bearer invalido recebe 401 sem diagnostico criptografico`() {
        mvc.perform(
            post("/api/skills").header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.signature")
                .contentType(APPLICATION_JSON).content(SKILL_BODY),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
            .andExpect(jsonPath("$.message").value("Autenticação necessária."))
            .andExpect(jsonPath("$.trace").doesNotExist())
    }

    @Test
    fun `mutacao chamada diretamente no servico tambem exige identidade`() {
        assertThatThrownBy { skillService.create(SkillRequest("Kotlin")) }
            .isInstanceOf(InsufficientAuthenticationException::class.java)
    }

    @Test
    fun `pagina e offset fora do intervalo retornam 400`() {
        mvc.perform(get("/api/skills").param("page", "2147483648"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Informe um número de página inteiro entre 0 e 2147483647."))
        mvc.perform(get("/api/skills").param("page", Int.MAX_VALUE.toString()).param("size", "2"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("A página solicitada excede o limite de paginação."))
    }

    private fun login(email: String = TEST_EMAIL): String {
        val body = mapper.writeValueAsString(mapOf("email" to email, "password" to TEST_PASSWORD))
        val result = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(body))
            .andExpect(status().isOk)
            .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
            .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(900))
            .andExpect(jsonPath("$.user.email").value(TEST_EMAIL))
            .andExpect(jsonPath("$.user.authorities[0]").value(ADMIN_AUTHORITY))
            .andExpect(jsonPath("$.user.password").doesNotExist())
            .andReturn()
        assertThat(result.request.getSession(false)).isNull()
        return mapper.readTree(result.response.contentAsByteArray).path("accessToken").stringValue()
    }

    companion object {
        private const val TEST_EMAIL = "admin@example.com"
        private const val TEST_PASSWORD = "test-portfolio-password"
        private const val SKILL_BODY = """{"name":"Kotlin"}"""

        @JvmStatic
        @DynamicPropertySource
        fun authenticationProperties(registry: DynamicPropertyRegistry) {
            val hash = checkNotNull(BCryptPasswordEncoder(4).encode(TEST_PASSWORD))
            val key = Base64.getEncoder().encodeToString(ByteArray(32) { (it + 1).toByte() })
            registry.add("auth.admin.email") { TEST_EMAIL }
            registry.add("auth.admin.password-hash") { hash }
            registry.add("jwt.secret") { key }
            registry.add("jwt.expiration") { "15m" }
        }
    }
}
