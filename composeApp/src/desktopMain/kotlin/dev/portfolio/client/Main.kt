package dev.portfolio.client

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    // TODO: personalizar a janela do portfólio.
    Window(onCloseRequest = ::exitApplication, title = "Portfólio") {
        App()
    }
}
