package dev.portfolio.backend.controller

import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.response.MediaResponse
import dev.portfolio.backend.service.MediaService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/media")
class MediaController(private val service: MediaService) {
    @GetMapping
    fun findAll(): List<MediaResponse> {
        // TODO: Delegar a listagem ao serviço.
        TODO()
    }

    @GetMapping("/{id}")
    fun findById(@PathVariable("id") id: Long): MediaResponse {
        // TODO: Delegar a consulta por id ao serviço.
        TODO()
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: MediaRequest): MediaResponse {
        // TODO: Delegar o cadastro ao serviço.
        TODO()
    }

    @PutMapping("/{id}")
    fun update(@PathVariable("id") id: Long, @Valid @RequestBody request: MediaRequest): MediaResponse {
        // TODO: Delegar a atualização ao serviço.
        TODO()
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable("id") id: Long) {
        // TODO: Delegar a exclusão ao serviço.
        TODO()
    }
}
