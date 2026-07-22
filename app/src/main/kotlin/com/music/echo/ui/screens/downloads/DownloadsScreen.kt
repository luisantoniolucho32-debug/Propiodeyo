

package iad1tya.echo.music.ui.screens.downloads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import iad1tya.echo.music.LocalPlayerAwareWindowInsets

/**
 * Punto de entrada de la sección "Descargados": réplica de la navegación de
 * Oto Music (Inicio / Álbumes / Canciones / Playlists / Artistas) pero
 * mostrando solo contenido descargado y reutilizando el reproductor y el
 * tema visual de Echo, incluida la barra flotante "liquid glass".
 */
@Composable
fun DownloadsScreen(navController: NavController) {
    var selectedTab by rememberSaveable { mutableStateOf(DownloadsTab.HOME) }

    // Reserva espacio abajo para que las listas no queden tapadas por la
    // barra flotante + el mini-reproductor, igual que hace LibraryScreen.
    val currentInsets = LocalPlayerAwareWindowInsets.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val navBarHeightPlusSpacing = 96.dp
    val contentInsets = remember(currentInsets, density, layoutDirection) {
        object : WindowInsets {
            override fun getLeft(density: Density, layoutDirection: LayoutDirection) =
                currentInsets.getLeft(density, layoutDirection)
            override fun getTop(density: Density) = currentInsets.getTop(density)
            override fun getRight(density: Density, layoutDirection: LayoutDirection) =
                currentInsets.getRight(density, layoutDirection)
            override fun getBottom(density: Density) =
                currentInsets.getBottom(density) + with(density) { navBarHeightPlusSpacing.roundToPx() }
        }
    }

    CompositionLocalProvider(LocalPlayerAwareWindowInsets provides contentInsets) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                DownloadsTab.HOME -> DownloadsHomeScreen(
                    navController = navController,
                    onNavigateToTab = { selectedTab = it },
                )
                DownloadsTab.ALBUMS -> DownloadsAlbumsScreen(navController)
                DownloadsTab.SONGS -> DownloadsSongsScreen(navController)
                DownloadsTab.PLAYLISTS -> DownloadsPlaylistsScreen(navController)
                DownloadsTab.ARTISTS -> DownloadsArtistsScreen(navController)
            }

            DownloadsFloatingNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
            )
        }
    }
}
