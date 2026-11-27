package dev.portfolio.backend.dto.response

import dev.portfolio.backend.domain.entity.MediaType
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import tools.jackson.databind.JsonNode
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.time.LocalDate

class ResponseSerializationTest {
    private val mapper = jacksonObjectMapper()
    private val skill = SkillResponse(1, "Kotlin")
    private val media = MediaResponse(2, "https://example.com/image.png", MediaType.IMAGE, null, 3, null, null)

    @Test
    fun `filhos e midias serializam referencias por id sem recursao`() {
        val responses = listOf(
            ProjectResponse(3, 4, "Portfólio", "Descrição", "https://example.com", listOf(skill), listOf(media)),
            CourseResponse(3, 4, "Kotlin", 0, null, null, listOf(skill), listOf(media.copy(projectId = null, courseId = 3))),
            ExperienceResponse(
                3, 4, "Backend", "Descrição", LocalDate.of(2020, 1, 1), null, listOf(skill),
                listOf(media.copy(projectId = null, experienceId = 3)),
            ),
        )

        responses.forEach { response ->
            val json = serialize(response)
            assertThat(json.path("profileId").asLong()).isEqualTo(4)
            assertThat(json.has("profile")).isFalse()
            assertThat(json.path("skills").get(0).path("name").stringValue()).isEqualTo("Kotlin")
            val serializedMedia = json.path("media").get(0)
            assertThat(serializedMedia.path("id").asLong()).isEqualTo(2)
            assertThat(serializedMedia.path("type").stringValue()).isEqualTo("IMAGE")
            assertThat(serializedMedia.has("project")).isFalse()
            assertThat(serializedMedia.has("experience")).isFalse()
            assertThat(serializedMedia.has("course")).isFalse()
        }
    }

    @Test
    fun `perfil e skill expoem apenas campos explicitos do contrato`() {
        val profile = ProfileResponse(4, "Dev", "dev@example.com", null, null, null, null, null, listOf(skill))
        val json = serialize(profile)

        assertThat(json.path("id").asLong()).isEqualTo(4)
        assertThat(json.path("skills").get(0)).isEqualTo(serialize(skill))
        assertThat(json.has("projects")).isFalse()
        assertThat(json.has("courses")).isFalse()
        assertThat(json.has("experiences")).isFalse()
        assertThat(serialize(skill).propertyNames()).containsExactlyInAnyOrder("id", "name")
    }

    private fun serialize(response: Any): JsonNode = mapper.readTree(mapper.writeValueAsString(response))
}
