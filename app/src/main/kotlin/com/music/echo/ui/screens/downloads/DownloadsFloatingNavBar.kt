

package iad1tya.echo.music.ui.screens.downloads

import androidx.annotation.DrawableRes
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import iad1tya.echo.music.R
import iad1tya.echo.music.ui.component.GlassComponent
import iad1tya.echo.music.ui.component.LocalGlassEffectConfig
import iad1tya.echo.music.ui.component.floatingtabbar.FloatingTabBar
import iad1tya.echo.music.ui.component.floatingtabbar.FloatingTabBarDefaults
import iad1tya.echo.music.ui.component.isGlassSupported
import iad1tya.echo.music.ui.component.liquidGlass

/** Las 5 pestañas de la sección Descargados, estilo Oto Music. */
enum class DownloadsTab(@DrawableRes val icon: Int, val label: String) {
    HOME(R.drawable.home_filled, "Inicio"),
    ALBUMS(R.drawable.album, "Álbumes"),
    SONGS(R.drawable.music_note, "Canciones"),
    PLAYLISTS(R.drawable.queue_music, "Playlists"),
    ARTISTS(R.drawable.person, "Artistas"),
}

/**
 * Barra flotante pill para cambiar entre pestañas dentro de Descargados.
 * Reutiliza el mismo efecto "liquid glass" que la barra principal de Echo
 * (ver [iad1tya.echo.music.ui.component.FloatingNavBar.AppFloatingNavBar]).
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DownloadsFloatingNavBar(
    selectedTab: DownloadsTab,
    onTabSelected: (DownloadsTab) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
) {
    val glassConfig = LocalGlassEffectConfig.current
    val useGlass = glassConfig.isEnabledFor(GlassComponent.NAV_BAR) && isGlassSupported()

    val backgroundColor = when {
        useGlass -> Color.Transparent
        pureBlack -> Color.Black
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val adaptiveTextColor = if (glassConfig.textColor.isSpecified) {
        glassConfig.textColor
    } else if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color.Black
    } else {
        Color.White
    }
    val selectedContentColor = when {
        useGlass -> adaptiveTextColor
        pureBlack -> Color.White
        else -> MaterialTheme.colorScheme.primary
    }
    val unselectedContentColor = when {
        useGlass -> adaptiveTextColor.copy(alpha = 0.65f)
        pureBlack -> Color.White.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val tabBarContentModifier = if (useGlass) {
        Modifier.liquidGlass(
            config = glassConfig,
            shape = RoundedCornerShape(percent = 50),
        )
    } else {
        Modifier
    }

    FloatingTabBar(
        isInline = false,
        selectedTabKey = selectedTab.name,
        modifier = modifier,
        tabBarContentModifier = tabBarContentModifier,
        colors = FloatingTabBarDefaults.colors(
            backgroundColor = backgroundColor,
            accessoryBackgroundColor = backgroundColor,
        ),
        contentKey = listOf(selectedTab, selectedContentColor, unselectedContentColor),
    ) {
        DownloadsTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            tab(
                key = tab.name,
                title = {
                    Text(
                        text = tab.label,
                        color = if (isSelected) selectedContentColor else unselectedContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                icon = {
                    Icon(
                        painter = painterResource(tab.icon),
                        contentDescription = tab.label,
                        tint = if (isSelected) selectedContentColor else unselectedContentColor,
                    )
                },
                onClick = { onTabSelected(tab) },
            )
        }
    }
}
