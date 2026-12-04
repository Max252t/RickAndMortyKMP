package org.topit.rickmorty

import kotlinx.coroutines.runBlocking
import org.topit.rickmorty.data.datasource.CachedCharacterDataSource
import org.topit.rickmorty.data.datasource.CharacterDataSource
import org.topit.rickmorty.data.dto.CharacterDto
import org.topit.rickmorty.data.dto.CharacterPageDto
import org.topit.rickmorty.data.dto.LocationDto
import org.topit.rickmorty.data.dto.LocationRefDto
import org.topit.rickmorty.data.dto.PageInfoDto
import org.topit.rickmorty.data.store.StringStore
import org.topit.rickmorty.domain.errors.LoadException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CharacterCacheTest {
    private val values = mutableMapOf<String, String>()
    private val store = object : StringStore {
        override fun read(key: String) = values[key]
        override fun write(key: String, value: String) { values[key] = value }
    }
    private val location = LocationRefDto("Earth", "")
    private val rick = CharacterDto(1, "Rick", "Alive", "Human", "", "Male", location, location, "", emptyList(), "", "")
    private val page = CharacterPageDto(PageInfoDto("next"), listOf(rick))
    private var offline = false
    private val network = object : CharacterDataSource {
        override suspend fun getCharacters(page: Int, name: String): CharacterPageDto {
            if (offline) throw LoadException.NoConnection()
            return this@CharacterCacheTest.page
        }

        override suspend fun getCharacter(id: Int): CharacterDto = throw LoadException.Timeout()
        override suspend fun getLocation(id: Int): LocationDto = throw LoadException.NoConnection()
    }

    @Test
    fun pageAndDetailsSurviveReopeningOffline() = runBlocking {
        CachedCharacterDataSource(network, store).getCharacters(2, "Rick")
        offline = true
        val reopened = CachedCharacterDataSource(network, store)
        assertEquals(page, reopened.getCharacters(2, "Rick"))
        assertEquals(rick, reopened.getCharacter(1))
        assertFailsWith<LoadException.NoConnection> { reopened.getCharacters(1, "Rick") }
        assertFailsWith<LoadException.NoConnection> { reopened.getCharacters(2, "Morty") }
        Unit
    }

    @Test
    fun damagedPageIsAMissAndCanBeRefreshed() = runBlocking {
        val source = CachedCharacterDataSource(network, store)
        values["page:1:"] = "{"
        offline = true
        assertFailsWith<LoadException.NoConnection> { source.getCharacters(1, "") }
        offline = false
        assertEquals(page, source.getCharacters(1, ""))
        offline = true
        assertEquals(page, source.getCharacters(1, ""))
    }
}
