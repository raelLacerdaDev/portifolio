package dev.portfolio.backend.exception

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import java.time.Instant

data class ApiError(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    @get:JsonInclude(JsonInclude.Include.NON_EMPTY)
    val errors: List<ApiFieldError> = emptyList(),
) {
    companion object {
        internal fun of(
            status: HttpStatusCode,
            message: String,
            path: String,
            errors: List<ApiFieldError> = emptyList(),
        ) = ApiError(
            timestamp = Instant.now(),
            status = status.value(),
            error = HttpStatus.resolve(status.value())?.reasonPhrase ?: "Erro HTTP",
            message = message,
            path = path,
            errors = errors.distinct().sortedWith(compareBy({ it.field }, { it.message })),
        )
    }
}

data class ApiFieldError(val field: String?, val message: String)
