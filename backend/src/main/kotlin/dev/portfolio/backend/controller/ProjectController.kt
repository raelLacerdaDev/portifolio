package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.ProjectPatchRequest
import dev.portfolio.backend.dto.request.ProjectRequest
import dev.portfolio.backend.dto.response.ProjectResponse
import dev.portfolio.backend.security.ADMIN_ONLY
import dev.portfolio.backend.security.BEARER_SCHEME
import dev.portfolio.backend.service.ProjectService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projetos")
class ProjectController(private val service: ProjectService) {
    @GetMapping
    @Operation(summary = "Listar projetos")
    fun findAll(@ParameterObject pageable: Pageable): Page<ProjectResponse> = service.findAll(pageable)

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID")
    fun findById(@PathVariable("id") @Positive id: Long): ProjectResponse = service.findById(id)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar projeto")
    fun create(@Valid @RequestBody request: ProjectRequest): ProjectResponse = service.create(request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PutMapping("/{id}")
    @Operation(summary = "Substituir projeto")
    fun update(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: ProjectRequest,
    ): ProjectResponse = service.update(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PatchMapping("/{id}", consumes = [MERGE_PATCH_JSON, MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Atualizar projeto parcialmente", description = MERGE_PATCH_DESCRIPTION)
    fun patch(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: ProjectPatchRequest,
    ): ProjectResponse = service.patch(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir projeto")
    fun delete(@PathVariable("id") @Positive id: Long) = service.delete(id)
}
