package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.response.MediaResponse

interface MediaService {
    fun findAll(): List<MediaResponse>
    fun findById(id: Long): MediaResponse
    fun create(request: MediaRequest): MediaResponse
    fun update(id: Long, request: MediaRequest): MediaResponse
    fun delete(id: Long)
}
