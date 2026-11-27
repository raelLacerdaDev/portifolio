package dev.portfolio.backend.service

enum class PortfolioResource {
    PROFILE,
    PROJECT,
    COURSE,
    EXPERIENCE,
    SKILL,
    MEDIA,
}

enum class WriteAction {
    CREATE,
    UPDATE,
    DELETE,
}

data class WriteTarget(
    val resource: PortfolioResource,
    val id: Long? = null,
    val profileId: Long? = null,
)

fun interface PortfolioWriteAuthorization {
    fun check(action: WriteAction, target: WriteTarget)
}
