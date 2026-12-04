package org.topit.rickmorty

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val navigator = BrowserNavigator()
    ComposeViewport {
        App(navigator)
    }
}
