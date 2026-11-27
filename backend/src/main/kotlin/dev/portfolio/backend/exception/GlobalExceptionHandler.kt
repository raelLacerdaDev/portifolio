package dev.portfolio.backend.exception

import dev.portfolio.backend.security.SecurityErrors
import jakarta.persistence.OptimisticLockException
import jakarta.validation.ConstraintViolationException
import jakarta.validation.ElementKind
import org.hibernate.exception.ConstraintViolationException as DatabaseConstraintViolation
import org.hibernate.StaleObjectStateException
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSourceResolvable
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AccountStatusException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.sql.SQLException

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(BadCredentialsException::class, UsernameNotFoundException::class, AccountStatusException::class)
    fun handleInvalidCredentials(request: WebRequest): ResponseEntity<ApiError> =
        authenticationFailure(SecurityErrors.INVALID_CREDENTIALS, request)

    @ExceptionHandler(InsufficientAuthenticationException::class)
    fun handleMissingAuthentication(request: WebRequest): ResponseEntity<ApiError> =
        authenticationFailure(SecurityErrors.AUTHENTICATION_REQUIRED, request)

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(request: WebRequest): ResponseEntity<ApiError> =
        respond(HttpStatus.FORBIDDEN, SecurityErrors.ACCESS_DENIED, request)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(exception: ResourceNotFoundException, request: WebRequest): ResponseEntity<ApiError> =
        respond(HttpStatus.NOT_FOUND, exception.message ?: "Recurso não encontrado.", request)

    @ExceptionHandler(DuplicateResourceException::class)
    fun handleDuplicate(exception: DuplicateResourceException, request: WebRequest): ResponseEntity<ApiError> =
        respond(HttpStatus.CONFLICT, exception.message ?: DUPLICATE_MESSAGE, request)

    @ExceptionHandler(BusinessRuleException::class)
    fun handleBusinessRule(exception: BusinessRuleException, request: WebRequest): ResponseEntity<ApiError> =
        respond(HttpStatus.BAD_REQUEST, exception.message ?: INVALID_REQUEST, request)

    @ExceptionHandler(
        OptimisticLockingFailureException::class,
        OptimisticLockException::class,
        StaleObjectStateException::class,
    )
    fun handleConcurrentUpdate(request: WebRequest): ResponseEntity<ApiError> =
        respond(HttpStatus.CONFLICT, "O registro foi alterado. Atualize os dados e tente novamente.", request)

    @ExceptionHandler(DataIntegrityViolationException::class, DatabaseConstraintViolation::class)
    fun handleIntegrityViolation(exception: RuntimeException, request: WebRequest): ResponseEntity<ApiError> {
        val causes = generateSequence<Throwable>(exception) { it.cause }.toList()
        val duplicate = causes.any {
            (it is DatabaseConstraintViolation && it.kind == DatabaseConstraintViolation.ConstraintKind.UNIQUE) ||
                (it is SQLException && it.sqlState == "23505")
        }
        if (duplicate) return respond(HttpStatus.CONFLICT, DUPLICATE_MESSAGE, request)

        val foreignKeyViolation = causes.any {
            (it is DatabaseConstraintViolation && it.kind == DatabaseConstraintViolation.ConstraintKind.FOREIGN_KEY) ||
                (it is SQLException && (it.sqlState == "23503" || it.sqlState == "23506"))
        }
        if (foreignKeyViolation) {
            return respond(
                HttpStatus.CONFLICT,
                "A operação conflita com um vínculo existente ou com um recurso relacionado que já não está disponível.",
                request,
            )
        }

        return handleUnexpected(exception, request)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(exception: ConstraintViolationException, request: WebRequest): ResponseEntity<ApiError> {
        if (exception.constraintViolations.any { violation -> violation.propertyPath.any { it.kind == ElementKind.RETURN_VALUE } }) {
            return handleUnexpected(exception, request)
        }

        val errors = exception.constraintViolations.map { violation ->
            val field = violation.propertyPath.filter { it.kind == ElementKind.PROPERTY }.joinToString(".") { it.name }
            ApiFieldError(field.ifEmpty { null }, violation.message)
        }
        return respond(HttpStatus.BAD_REQUEST, INVALID_REQUEST, request, errors)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(exception: Exception, request: WebRequest): ResponseEntity<ApiError> {
        log.error("Falha inesperada ao atender requisição HTTP.", exception)
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR, request)
    }

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val errors = ex.bindingResult.allErrors.map { it.toApiFieldError() }
        val body = errorBody(status, INVALID_REQUEST, request, errors)
        return handleExceptionInternal(ex, body, headers, status, request)
    }

    override fun handleHandlerMethodValidationException(
        ex: HandlerMethodValidationException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        if (status.is5xxServerError) return handleExceptionInternal(ex, null, headers, status, request)

        val errors = ex.parameterValidationResults.flatMap { result ->
            result.resolvableErrors.map { it.toApiFieldError(result.methodParameter.parameterName) }
        }
        val body = errorBody(status, INVALID_REQUEST, request, errors)
        return handleExceptionInternal(ex, body, headers, status, request)
    }

    override fun handleExceptionInternal(
        ex: Exception,
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        if (statusCode.is5xxServerError) log.error("Falha no processamento da requisição HTTP.", ex)
        val payload = body as? ApiError ?: errorBody(statusCode, frameworkMessage(ex, statusCode), request)
        return super.handleExceptionInternal(ex, payload, headers, statusCode, request)
    }

    private fun frameworkMessage(exception: Exception, status: HttpStatusCode): String = when {
        status.is5xxServerError -> INTERNAL_ERROR
        exception is HttpMessageNotReadableException -> "O corpo da requisição é inválido."
        status == HttpStatus.NOT_FOUND -> "Recurso não encontrado."
        else -> "A requisição não pôde ser processada."
    }

    private fun MessageSourceResolvable.toApiFieldError(parameter: String? = null) =
        ApiFieldError((this as? FieldError)?.field ?: parameter, defaultMessage ?: "Valor inválido.")

    private fun respond(
        status: HttpStatus,
        message: String,
        request: WebRequest,
        errors: List<ApiFieldError> = emptyList(),
    ): ResponseEntity<ApiError> = ResponseEntity.status(status).body(errorBody(status, message, request, errors))

    private fun authenticationFailure(message: String, request: WebRequest): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .header(HttpHeaders.WWW_AUTHENTICATE, SecurityErrors.BEARER_CHALLENGE)
            .body(errorBody(HttpStatus.UNAUTHORIZED, message, request))

    private fun errorBody(
        status: HttpStatusCode,
        message: String,
        request: WebRequest,
        errors: List<ApiFieldError> = emptyList(),
    ) = ApiError.of(status, message, request.getDescription(false).removePrefix("uri="), errors)

    private companion object {
        val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
        const val INVALID_REQUEST = "A requisição contém dados inválidos."
        const val DUPLICATE_MESSAGE = "Já existe um recurso com os dados informados."
        const val INTERNAL_ERROR = "Ocorreu um erro interno. Tente novamente mais tarde."
    }
}
