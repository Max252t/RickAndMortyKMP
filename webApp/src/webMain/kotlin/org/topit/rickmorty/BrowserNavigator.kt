package org.topit.rickmorty

import org.topit.rickmorty.ui.navigation.Navigator
import org.topit.rickmorty.ui.navigation.Screen

private fun hash(): String = js("location.hash")
private fun savedPath(): String = js("(history.state && history.state.rickMortyPath) || ''")
private fun push(path: String, url: String): Unit = js("history.pushState({rickMortyPath: path}, '', url)")
private fun reset(url: String): Unit = js("history.replaceState(null, '', url)")
private fun goBack(): Unit = js("history.back()")
private fun onAddressChanged(listener: () -> Unit): Unit =
    js("{ window.addEventListener('popstate', listener); window.addEventListener('hashchange', listener); }")

private fun stackFromAddress(): List<Screen> {
    val root = listOf(Screen.CharacterList)
    val id = hash().removePrefix("#/character/").toIntOrNull()?.takeIf { it > 0 } ?: return root
    val ids = savedPath().split('/').mapNotNull { it.toIntOrNull()?.takeIf { value -> value > 0 } }
    return root + (if (ids.lastOrNull() == id) ids else listOf(id)).map { Screen.CharacterDetail(it) }
}

class BrowserNavigator : Navigator(stackFromAddress()) {
    init {
        onAddressChanged { restore(stackFromAddress()) }
    }

    override fun open(screen: Screen) {
        if (screen !is Screen.CharacterDetail || screen == backStack.value.last()) return
        super.open(screen)
        val path = backStack.value.filterIsInstance<Screen.CharacterDetail>().joinToString("/") { it.id.toString() }
        push(path, "#/character/${screen.id}")
    }

    override fun back() {
        if (savedPath().isNotEmpty()) {
            goBack()
        } else {
            reset("#/")
            restore(listOf(Screen.CharacterList))
        }
    }
}
