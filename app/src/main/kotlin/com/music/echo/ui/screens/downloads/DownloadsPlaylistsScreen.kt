

package iad1tya.echo.music.ui.screens.downloads

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import iad1tya.echo.music.LocalPlayerAwareWindowInsets
import iad1tya.echo.music.R
import iad1tya.echo.music.constants.CONTENT_TYPE_HEADER
import iad1tya.echo.music.constants.CONTENT_TYPE_PLAYLIST
import iad1tya.echo.music.constants.GridThumbnailHeight
import iad1tya.echo.music.ui.component.EmptyPlaceholder
import iad1tya.echo.music.ui.component.LibraryPlaylistGridItem
import iad1tya.echo.music.ui.component.LocalMenuState
import iad1tya.echo.music.viewmodels.DownloadsPlaylistsViewModel

/**
 * Pestaña "Playlists" de Descargados. No lleva SortHeader porque solo
 * existe un criterio (orden de creación) para esta vista derivada.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DownloadsPlaylistsScreen(
    navController: NavController,
    viewModel: DownloadsPlaylistsViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val coroutineScope = rememberCoroutineScope()

    val playlists by viewModel.allPlaylists.collectAsState()
    val lazyGridState = rememberLazyGridState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            state = lazyGridState,
            columns = GridCells.Adaptive(minSize = GridThumbnailHeight + 24.dp),
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) {
            item(
                key = "header",
                span = { GridItemSpan(maxLineSpan) },
                contentType = CONTENT_TYPE_HEADER,
            ) {
                Row(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = pluralStringResource(
                            R.plurals.n_playlist,
                            playlists.size,
                            playlists.size,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            if (playlists.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyPlaceholder(
                        icon = R.drawable.queue_music,
                        text = stringResource(R.string.library_playlist_empty),
                    )
                }
            }

            items(
                items = playlists.distinctBy { it.id },
                key = { it.id },
                contentType = { CONTENT_TYPE_PLAYLIST },
            ) { playlist ->
                LibraryPlaylistGridItem(
                    navController = navController,
                    menuState = menuState,
                    coroutineScope = coroutineScope,
                    playlist = playlist,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}
