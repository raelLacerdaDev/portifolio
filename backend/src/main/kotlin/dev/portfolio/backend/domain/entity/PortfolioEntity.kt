package dev.portfolio.backend.domain.entity

import jakarta.persistence.Access
import jakarta.persistence.AccessType
import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.Version
import org.hibernate.proxy.HibernateProxy

@MappedSuperclass
@Access(AccessType.FIELD)
abstract class PortfolioEntity {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @field:Version
    @field:Column(nullable = false)
    private var version: Long? = null

    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PortfolioEntity || mappedClass() != other.mappedClass()) return false

        val identifier = persistenceId()
        return identifier != null && identifier == other.persistenceId()
    }

    // O hash precisa permanecer estável quando o banco atribui o id.
    final override fun hashCode(): Int = mappedClass().hashCode()

    private fun mappedClass(): Class<*> =
        HibernateProxy.extractLazyInitializer(this)?.persistentClass ?: javaClass

    internal final fun persistenceId(): Long? {
        val initializer = HibernateProxy.extractLazyInitializer(this)
        return if (initializer == null) id else initializer.internalIdentifier as Long
    }
}
