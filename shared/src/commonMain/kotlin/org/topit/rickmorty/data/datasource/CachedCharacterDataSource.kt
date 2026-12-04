package org.topit.rickmorty.data.datasource

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.topit.rickmorty.data.dto.CharacterDto
import org.topit.rickmorty.data.dto.CharacterPageDto
import org.topit.rickmorty.data.dto.LocationDto
import org.topit.rickmorty.data.store.StringStore
import org.topit.rickmorty.data.store.decode
import org.topit.rickmorty.domain.errors.LoadException

class CachedCharacterDataSource(
    private val network: CharacterDataSource,
    private val store: StringStore,
) : CharacterDataSource {
    override suspend fun getCharacters(page: Int, name: String): CharacterPageDto =
        cached("page:$page:$name") {
            network.getCharacters(page, name).also { result ->
                result.results.forEach { store.write("character:${it.id}", Json.encodeToString(it)) }
            }
        }

    override suspend fun getCharacter(id: Int): CharacterDto =
        cached("character:$id") { network.getCharacter(id) }

    override suspend fun getLocation(id: Int): LocationDto =
        cached("location:$id") { network.getLocation(id) }

    private suspend inline fun <reified T> cached(key: String, crossinline fetch: suspend () -> T): T =
        withContext(Dispatchers.Default) {
            try {
                fetch().also { store.write(key, Json.encodeToString(it)) }
            } catch (error: LoadException) {
                if (error !is LoadException.NoConnection && error !is LoadException.Timeout) throw error
                store.decode<T>(key) ?: throw error
            }
        }
}
