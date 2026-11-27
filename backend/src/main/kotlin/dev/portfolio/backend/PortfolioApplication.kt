package dev.portfolio.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class PortfolioApplication {
    // TODO: adicionar configurações de inicialização quando necessário.
}

fun main(args: Array<String>) {
    runApplication<PortfolioApplication>(*args)
}
