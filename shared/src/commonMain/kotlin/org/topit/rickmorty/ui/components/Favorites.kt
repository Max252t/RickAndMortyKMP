package org.topit.rickmorty.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import org.topit.rickmorty.data.store.StringStore
import org.topit.rickmorty.data.store.decode
import org.topit.rickmorty.resources.Res
import org.topit.rickmorty.resources.favorites
import org.topit.rickmorty.resources.favorites_empty
import org.topit.rickmorty.ui.model.CharacterDetailUi

class Favorites(private val store: StringStore) {
    var items by mutableStateOf(store.decode<Map<Int, String>>("favorites").orEmpty())
        private set

    fun toggle(character: CharacterDetailUi) {
        items = if (character.id in items) items - character.id else items + (character.id to character.name)
        store.write("favorites", Json.encodeToString(items))
    }
}

@Composable
fun FavoritesMenu(favorites: Favorites, onOpen: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val label = stringResource(Res.string.favorites)
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.semantics { contentDescription = label }) {
            Text("★")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (favorites.items.isEmpty()) {
                DropdownMenuItem(text = { Text(stringResource(Res.string.favorites_empty)) }, onClick = {}, enabled = false)
            }
            favorites.items.forEach { (id, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = {
                    expanded = false
                    onOpen(id)
                })
            }
        }
    }
}
