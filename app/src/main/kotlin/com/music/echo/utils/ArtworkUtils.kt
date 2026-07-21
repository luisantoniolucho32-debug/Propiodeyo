

package iad1tya.echo.music.utils

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Copia una imagen seleccionada por el usuario (por ejemplo, desde el selector
 * de fotos del sistema) a almacenamiento interno de la app, para usarla como
 * portada personalizada de una canción o álbum. Se guarda de forma
 * permanente, así que sigue funcionando aunque el usuario borre la foto
 * original de su galería.
 *
 * Devuelve la ruta en formato "file://..." lista para usarse directamente
 * como `thumbnailUrl`, o null si algo falló.
 */
object ArtworkUtils {
    private const val ARTWORK_DIR = "custom_artwork"

    fun copyToInternalStorage(context: Context, sourceUri: Uri, entityId: String): String? {
        return try {
            val dir = File(context.filesDir, ARTWORK_DIR).apply { mkdirs() }
            // Se limpia cualquier portada anterior de esta misma canción/álbum
            dir.listFiles { file -> file.name.startsWith(entityId) }?.forEach { it.delete() }

            val destFile = File(dir, "${entityId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            destFile.toUri().toString()
        } catch (e: Exception) {
            null
        }
    }

    private fun File.toUri(): Uri = Uri.fromFile(this)
}
