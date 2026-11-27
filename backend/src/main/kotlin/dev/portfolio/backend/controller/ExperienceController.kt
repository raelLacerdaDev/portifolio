package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.ExperiencePatchRequest
import dev.portfolio.backend.dto.request.ExperienceRequest
import dev.portfolio.backend.dto.response.ExperienceResponse
import dev.portfolio.backend.security.ADMIN_ONLY
import dev.portfolio.backend.security.BEARER_SCHEME
import dev.portfolio.backend.service.ExperienceService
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
@RequestMapping("/api/experiences")
@Tag(name = "Experiências")
class ExperienceController(private val service: ExperienceService) {
    @GetMapping
    @Operation(summary = "Listar experiências")
    fun findAll(@ParameterObject pageable: Pageable): Page<ExperienceResponse> = service.findAll(pageable)

    @GetMapping("/{id}")
    @Operation(summary = "Buscar experiência por ID")
    fun findById(@PathVariable("id") @Positive id: Long): ExperienceResponse = service.findById(id)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar experiência")
    fun create(@Valid @RequestBody request: ExperienceRequest): ExperienceResponse = service.create(request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PutMapping("/{id}")
    @Operation(summary = "Substituir experiência")
    fun update(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: ExperienceRequest,
    ): ExperienceResponse = service.update(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PatchMapping("/{id}", consumes = [MERGE_PATCH_JSON, MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Atualizar experiência parcialmente", description = MERGE_PATCH_DESCRIPTION)
    fun patch(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: ExperiencePatchRequest,
    ): ExperienceResponse = service.patch(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir experiência")
    fun delete(@PathVariable("id") @Positive id: Long) = service.delete(id)
}
