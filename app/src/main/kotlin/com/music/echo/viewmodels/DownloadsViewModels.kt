

@file:OptIn(ExperimentalCoroutinesApi::class)

package iad1tya.echo.music.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import iad1tya.echo.music.constants.AlbumSortDescendingKey
import iad1tya.echo.music.constants.AlbumSortType
import iad1tya.echo.music.constants.AlbumSortTypeKey
import iad1tya.echo.music.constants.ArtistSortDescendingKey
import iad1tya.echo.music.constants.ArtistSortType
import iad1tya.echo.music.constants.ArtistSortTypeKey
import iad1tya.echo.music.constants.HideExplicitKey
import iad1tya.echo.music.constants.HideVideoSongsKey
import iad1tya.echo.music.constants.SongSortDescendingKey
import iad1tya.echo.music.constants.SongSortType
import iad1tya.echo.music.constants.SongSortTypeKey
import iad1tya.echo.music.db.MusicDatabase
import iad1tya.echo.music.extensions.filterExplicit
import iad1tya.echo.music.extensions.filterExplicitAlbums
import iad1tya.echo.music.extensions.filterVideoSongs
import iad1tya.echo.music.extensions.toEnum
import iad1tya.echo.music.utils.dataStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Canciones descargadas, agrupadas y ordenables (usado por la pestaña "Canciones"
 * de la sección Descargados, estilo Oto Music).
 */
@HiltViewModel
class DownloadsSongsViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
) : ViewModel() {
    val allSongs =
        context.dataStore.data
            .map {
                Triple(
                    it[SongSortTypeKey].toEnum(SongSortType.CREATE_DATE),
                    it[SongSortDescendingKey] ?: true,
                    Pair(it[HideExplicitKey] ?: false, it[HideVideoSongsKey] ?: false),
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending, hideConfig) ->
                val (hideExplicit, hideVideoSongs) = hideConfig
                database.downloadedSongs(sortType, descending)
                    .map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
            }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

/**
 * Álbumes que tienen al menos una canción descargada (pestaña "Álbumes").
 */
@HiltViewModel
class DownloadsAlbumsViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
) : ViewModel() {
    val allAlbums =
        context.dataStore.data
            .map {
                Triple(
                    it[AlbumSortTypeKey].toEnum(AlbumSortType.CREATE_DATE),
                    it[AlbumSortDescendingKey] ?: true,
                    it[HideExplicitKey] ?: false,
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending, hideExplicit) ->
                database.downloadedAlbums(sortType, descending)
                    .map { it.filterExplicitAlbums(hideExplicit) }
            }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

/**
 * Artistas con al menos una canción descargada (pestaña "Artistas").
 */
@HiltViewModel
class DownloadsArtistsViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
) : ViewModel() {
    val allArtists =
        context.dataStore.data
            .map {
                Pair(
                    it[ArtistSortTypeKey].toEnum(ArtistSortType.CREATE_DATE),
                    it[ArtistSortDescendingKey] ?: true,
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending) ->
                database.downloadedArtists(sortType, descending)
            }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

/**
 * Playlists que contienen al menos una canción descargada (pestaña "Playlists").
 */
@HiltViewModel
class DownloadsPlaylistsViewModel
@Inject
constructor(
    database: MusicDatabase,
) : ViewModel() {
    val allPlaylists =
        database.downloadedPlaylists()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
