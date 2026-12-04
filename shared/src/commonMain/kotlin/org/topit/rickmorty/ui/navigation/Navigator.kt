package org.topit.rickmorty.ui.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

open class Navigator(initialStack: List<Screen> = listOf(Screen.CharacterList)) {
    private val _backStack = MutableStateFlow(initialStack)
    val backStack: StateFlow<List<Screen>> = _backStack.asStateFlow()

    protected fun restore(stack: List<Screen>) {
        _backStack.value = stack
    }

    open fun open(screen: Screen) {
        _backStack.update { if (it.last() == screen) it else it + screen }
    }

    open fun back() {
        _backStack.update { stack -> if (stack.size > 1) stack.dropLast(1) else stack }
    }
}
