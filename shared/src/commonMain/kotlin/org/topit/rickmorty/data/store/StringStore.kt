package org.topit.rickmorty.data.store

import androidx.compose.runtime.Composable
import kotlinx.serialization.json.Json

interface StringStore {
    fun read(key: String): String?
    fun write(key: String, value: String)
}

@Composable
expect fun rememberStringStore(): StringStore

inline fun <reified T> StringStore.decode(key: String): T? =
    read(key)?.let { runCatching { Json.decodeFromString<T>(it) }.getOrNull() }
