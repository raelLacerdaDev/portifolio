package dev.portfolio.client.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

fun createHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) { json() }
    // TODO: configurar a URL base quando as rotas forem definidas.
}
