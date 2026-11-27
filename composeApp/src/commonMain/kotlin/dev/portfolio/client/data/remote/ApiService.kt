package dev.portfolio.client.data.remote

import dev.portfolio.client.data.remote.dto.CourseDto
import dev.portfolio.client.data.remote.dto.ExperienceDto
import dev.portfolio.client.data.remote.dto.ProfileDto
import dev.portfolio.client.data.remote.dto.ProjectDto
import dev.portfolio.client.data.remote.dto.SkillDto

interface ApiService {
    // TODO: implementar estas assinaturas com Ktor após definir as rotas.
    suspend fun getProfile(): ProfileDto
    suspend fun getCourses(): List<CourseDto>
    suspend fun getExperience(): List<ExperienceDto>
    suspend fun getProjects(): List<ProjectDto>
    suspend fun getSkills(): List<SkillDto>
}
