package dev.portfolio.backend.service.impl

import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.response.MediaResponse
import dev.portfolio.backend.repository.MediaRepository
import dev.portfolio.backend.service.MediaService
import org.springframework.stereotype.Service

@Service
class MediaServiceImpl(private val repository: MediaRepository) : MediaService {
    override fun findAll(): List<MediaResponse> {
        // TODO: Listar os registros e convertê-los em responses.
        TODO()
    }

    override fun findById(id: Long): MediaResponse {
        // TODO: Buscar pelo identificador e tratar mídia inexistente.
        TODO()
    }

    override fun create(request: MediaRequest): MediaResponse {
        // TODO: Resolver os vínculos opcionais e persistir a mídia.
        TODO()
    }

    override fun update(id: Long, request: MediaRequest): MediaResponse {
        // TODO: Atualizar os metadados e os vínculos da mídia.
        TODO()
    }

    override fun delete(id: Long) {
        // TODO: Excluir a mídia pelo identificador.
        TODO()
    }
}
