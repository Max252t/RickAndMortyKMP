package org.topit.rickmorty.data.store

import androidx.compose.runtime.Composable

@Composable
actual fun rememberStringStore(): StringStore = BrowserStore

private object BrowserStore : StringStore {
    override fun read(key: String): String? = readLocal(key)
    override fun write(key: String, value: String) = writeLocal(key, value)
}

private fun readLocal(key: String): String? =
    js("(() => { try { return localStorage.getItem('rickmorty:' + key) } catch (_) { return null } })()")

private fun writeLocal(key: String, value: String): Unit =
    js("(() => { try { localStorage.setItem('rickmorty:' + key, value) } catch (_) {} })()")
