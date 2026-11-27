package dev.portfolio.backend.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "tb_skill")
class Skill(
    @field:Column(length = 150, nullable = false)
    var name: String,
) : PortfolioEntity()
