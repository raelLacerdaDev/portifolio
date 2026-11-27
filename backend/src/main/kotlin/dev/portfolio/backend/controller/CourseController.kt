package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.CoursePatchRequest
import dev.portfolio.backend.dto.request.CourseRequest
import dev.portfolio.backend.dto.response.CourseResponse
import dev.portfolio.backend.security.ADMIN_ONLY
import dev.portfolio.backend.security.BEARER_SCHEME
import dev.portfolio.backend.service.CourseService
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
@RequestMapping("/api/courses")
@Tag(name = "Cursos")
class CourseController(private val service: CourseService) {
    @GetMapping
    @Operation(summary = "Listar cursos")
    fun findAll(@ParameterObject pageable: Pageable): Page<CourseResponse> = service.findAll(pageable)

    @GetMapping("/{id}")
    @Operation(summary = "Buscar curso por ID")
    fun findById(@PathVariable("id") @Positive id: Long): CourseResponse = service.findById(id)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar curso")
    fun create(@Valid @RequestBody request: CourseRequest): CourseResponse = service.create(request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PutMapping("/{id}")
    @Operation(summary = "Substituir curso")
    fun update(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: CourseRequest,
    ): CourseResponse = service.update(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @PatchMapping("/{id}", consumes = [MERGE_PATCH_JSON, MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Atualizar curso parcialmente", description = MERGE_PATCH_DESCRIPTION)
    fun patch(
        @PathVariable("id") @Positive id: Long,
        @Valid @RequestBody request: CoursePatchRequest,
    ): CourseResponse = service.patch(id, request)

    @PreAuthorize(ADMIN_ONLY)
    @SecurityRequirement(name = BEARER_SCHEME)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir curso")
    fun delete(@PathVariable("id") @Positive id: Long) = service.delete(id)
}
