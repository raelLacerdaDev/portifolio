package dev.portfolio.backend.controller

import dev.portfolio.backend.service.ProfileService
import org.springframework.web.bind.annotation.RestController

@RestController
class ProfileController(private val service: ProfileService) {
    // TODO: Definir as rotas deste recurso.
}
