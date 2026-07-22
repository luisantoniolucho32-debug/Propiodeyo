

package iad1tya.echo.music.ui.screens.downloads

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import iad1tya.echo.music.LocalPlayerConnection
import iad1tya.echo.music.constants.AlbumSortType
import iad1tya.echo.music.constants.SongSortType
import iad1tya.echo.music.db.entities.Album
import iad1tya.echo.music.db.entities.Song
import iad1tya.echo.music.extensions.toMediaItem
import iad1tya.echo.music.playback.queues.ListQueue
import iad1tya.echo.music.ui.component.AlbumGridItem
import iad1tya.echo.music.ui.component.LocalMenuState
import iad1tya.echo.music.ui.component.NavigationTitle
import iad1tya.echo.music.ui.component.RandomizeGridItem
import iad1tya.echo.music.ui.component.SongGridItem
import iad1tya.echo.music.ui.menu.AlbumMenu
import iad1tya.echo.music.ui.menu.SongMenu
import iad1tya.echo.music.viewmodels.DownloadsAlbumsViewModel
import iad1tya.echo.music.viewmodels.DownloadsSongsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pestaña "Inicio" de la sección Descargados: 2 carruseles horizontales,
 * igual que la pantalla principal de Oto Music (Canciones agregadas
 * recientemente / Álbumes escuchados recientemente), pero solo con
 * contenido descargado y usando el reproductor propio de Echo.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DownloadsHomeScreen(
    navController: NavController,
    onNavigateToTab: (DownloadsTab) -> Unit = {},
    songsViewModel: DownloadsSongsViewModel = hiltViewModel(),
    albumsViewModel: DownloadsAlbumsViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    // Ambos ViewModels ya ordenan por CREATE_DATE (fecha de descarga) por defecto,
    // así que las listas ya vienen "recién agregado primero".
    val recentSongs by songsViewModel.allSongs.collectAsState()
    val recentAlbums by albumsViewModel.allAlbums.collectAsState()

    // ---- Speed dial (aleatorio) ----
    // A diferencia del Speed Dial general de Echo (que mezcla resultados
    // online de YouTube Music), este solo mezcla canciones y álbumes
    // DESCARGADOS, para que el botón de aleatorio nunca sugiera algo
    // que no tengas disponible sin conexión.
    val speedDialItems = remember(recentSongs, recentAlbums) {
        (recentSongs.take(15) + recentAlbums.take(15)).shuffled().take(8)
    }
    var isRandomizing by remember { mutableStateOf(false) }

    LazyColumn {
        if (speedDialItems.isNotEmpty()) {
            item(key = "speed_dial_title") {
                NavigationTitle(title = "Speed dial")
            }
            item(key = "speed_dial_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items = speedDialItems, key = {
                        when (it) {
                            is Song -> "song_${it.id}"
                            is Album -> "album_${it.id}"
                            else -> it.hashCode().toString()
                        }
                    }) { entry ->
                        Box(modifier = Modifier.width(110.dp).height(110.dp)) {
                            when (entry) {
                                is Song -> SongGridItem(
                                    song = entry,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                if (entry.id == mediaMetadata?.id) {
                                                    playerConnection.togglePlayPause()
                                                } else {
                                                    playerConnection.playQueue(
                                                        ListQueue(
                                                            title = "Speed dial",
                                                            items = listOf(entry.toMediaItem()),
                                                        ),
                                                    )
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuState.show {
                                                    SongMenu(
                                                        originalSong = entry,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ),
                                    isActive = entry.id == mediaMetadata?.id,
                                    isPlaying = isPlaying,
                                )

                                is Album -> AlbumGridItem(
                                    album = entry,
                                    isActive = entry.id == mediaMetadata?.album?.id,
                                    isPlaying = isPlaying,
                                    coroutineScope = scope,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = { navController.navigate("album/${entry.id}") },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuState.show {
                                                    AlbumMenu(
                                                        originalAlbum = entry,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ),
                                )

                                else -> {}
                            }
                        }
                    }

                    item(key = "speed_dial_randomize") {
                        Box(modifier = Modifier.width(110.dp).height(110.dp).padding(4.dp)) {
                            RandomizeGridItem(
                                isLoading = isRandomizing,
                                onClick = {
                                    if (!isRandomizing) {
                                        scope.launch {
                                            isRandomizing = true
                                            delay(500)
                                            val pool = recentSongs + recentAlbums
                                            when (val picked = pool.randomOrNull()) {
                                                is Song -> playerConnection.playQueue(
                                                    ListQueue(
                                                        title = "Speed dial",
                                                        items = listOf(picked.toMediaItem()),
                                                    ),
                                                )
                                                is Album -> navController.navigate("album/${picked.id}")
                                                else -> {}
                                            }
                                            isRandomizing = false
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        item(key = "recent_songs_title") {
            NavigationTitle(
                title = "Canciones agregadas recientemente",
                onClick = { onNavigateToTab(DownloadsTab.SONGS) },
            )
        }
        item(key = "recent_songs_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = recentSongs.take(20), key = { it.id }) { song ->
                    SongGridItem(
                        song = song,
                        modifier = Modifier
                            .width(160.dp)
                            .combinedClickable(
                                onClick = {
                                    if (song.id == mediaMetadata?.id) {
                                        playerConnection.togglePlayPause()
                                    } else {
                                        playerConnection.playQueue(
                                            ListQueue(
                                                title = "Descargados",
                                                items = recentSongs.map { it.toMediaItem() },
                                                startIndex = recentSongs.indexOf(song),
                                            ),
                                        )
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        SongMenu(
                                            originalSong = song,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                        isActive = song.id == mediaMetadata?.id,
                        isPlaying = isPlaying,
                    )
                }
            }
        }

        item(key = "recent_albums_title") {
            NavigationTitle(
                title = "Álbumes escuchados recientemente",
                onClick = { onNavigateToTab(DownloadsTab.ALBUMS) },
            )
        }
        item(key = "recent_albums_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = recentAlbums.take(20), key = { it.id }) { album ->
                    AlbumGridItem(
                        album = album,
                        isActive = album.id == mediaMetadata?.album?.id,
                        isPlaying = isPlaying,
                        coroutineScope = scope,
                        modifier = Modifier
                            .width(160.dp)
                            .combinedClickable(
                                onClick = {
                                    navController.navigate("album/${album.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        AlbumMenu(
                                            originalAlbum = album,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                    )
                }
            }
        }
    }
}
