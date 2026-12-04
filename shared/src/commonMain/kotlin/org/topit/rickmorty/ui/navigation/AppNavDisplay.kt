package org.topit.rickmorty.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.topit.rickmorty.resources.Res
import org.topit.rickmorty.resources.select_character
import org.topit.rickmorty.ui.list.CharacterListContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.topit.rickmorty.ui.components.Favorites
import org.topit.rickmorty.ui.detail.CharacterDetailViewModel
import org.topit.rickmorty.ui.detail.CharacterDetailViewModelFactory
import org.topit.rickmorty.ui.list.CharacterListViewModel
import org.topit.rickmorty.ui.list.CharacterListViewModelFactory
import org.topit.rickmorty.ui.screens.detail.CharacterDetailScreen
import org.topit.rickmorty.ui.screens.list.CharacterListScreen

private const val TRANSITION_MS = 300

@Composable
fun AppNavDisplay(
    navigator: Navigator,
    favorites: Favorites,
    listViewModelFactory: CharacterListViewModelFactory,
    detailViewModelFactory: CharacterDetailViewModelFactory,
    modifier: Modifier = Modifier,
) {
    val backStack by navigator.backStack.collectAsStateWithLifecycle()
    val listModel: CharacterListViewModel = viewModel(factory = listViewModelFactory)
    val listState by listModel.state.collectAsStateWithLifecycle()
    val scroll = rememberLazyListState()
    BoxWithConstraints(modifier) {
        val wide = maxWidth >= 720.dp
        val firstId = (listState.content as? CharacterListContent.Loaded)?.items?.firstOrNull()?.id
        val selectedId = (backStack.last() as? Screen.CharacterDetail)?.id ?: firstId
        val sidebarWidth = (maxWidth * 0.30f).coerceIn(250.dp, 350.dp)
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                CharacterListScreen(
                    state = listState,
                    onIntent = listModel::onIntent,
                    scroll = scroll,
                    selectedId = selectedId,
                    modifier = Modifier.width(sidebarWidth).fillMaxHeight(),
                )
                VerticalDivider()
            }
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onBack = navigator::back,
                transitionSpec = { slide(SlideDirection.Start) },
                popTransitionSpec = { slide(SlideDirection.End) },
                predictivePopTransitionSpec = { slide(SlideDirection.End) },
                entryProvider = entryProvider {
                    entry<Screen.CharacterList> {
                        if (!wide) {
                            CharacterListScreen(state = listState, onIntent = listModel::onIntent, scroll = scroll)
                        } else if (firstId != null) {
                            DetailPane(firstId, detailViewModelFactory, favorites)
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(Res.string.select_character))
                            }
                        }
                    }
                    entry<Screen.CharacterDetail> { screen ->
                        DetailPane(screen.id, detailViewModelFactory, favorites)
                    }
                },
            )
        }
    }
}

@Composable
private fun DetailPane(id: Int, factory: CharacterDetailViewModelFactory, favorites: Favorites) {
    val model: CharacterDetailViewModel = viewModel(
        key = "detail-$id",
        factory = factory,
        extras = CharacterDetailViewModelFactory.extrasFor(id),
    )
    val state by model.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        key(id) {
            CharacterDetailScreen(
                state = state,
                onIntent = model::onIntent,
                favorites = favorites,
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            )
        }
    }
}

private fun AnimatedContentTransitionScope<*>.slide(direction: SlideDirection): ContentTransform =
    (slideIntoContainer(direction, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS)))
        .togetherWith(slideOutOfContainer(direction, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS)))
