package dev.portfolio.backend.exception

class ResourceNotFoundException(resource: String, id: Long) :
    RuntimeException("$resource com ID $id não encontrado.")

class BusinessRuleException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class DuplicateResourceException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
