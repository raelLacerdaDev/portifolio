package dev.portfolio.backend.service

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PortfolioReader<R : Any> {
    fun findAll(pageable: Pageable): Page<R>

    fun findById(id: Long): R
}

interface PortfolioWriter<C : Any, P : Any, R : Any> {
    fun create(@Valid request: C): R

    fun update(id: Long, @Valid request: C): R

    fun patch(id: Long, @Valid request: P): R

    fun delete(id: Long)
}
