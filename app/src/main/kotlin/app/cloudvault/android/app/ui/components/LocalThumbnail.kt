package app.cloudvault.android.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.MediaType
import java.io.File

/**
 * Renders a locally cached thumbnail or cached original for an item.
 * Falls back to (and stays transparent over) the gradient placeholder when no
 * local bytes exist yet, so the feed never shows a broken image.
 */
@Composable
fun LocalThumbnail(
  item: CloudItem,
  modifier: Modifier = Modifier,
) {
  val model = remember(item.thumbnailCachePath, item.localFilePath, item.id) {
    item.thumbnailCachePath?.takeIf { File(it).exists() }
      ?: item.localFilePath?.takeIf { File(it).exists() && isRenderable(item.mediaType) }
  } ?: return

  Box(modifier = modifier.fillMaxSize()) {
    AsyncImage(
      model = File(model),
      contentDescription = item.displayName,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

private fun isRenderable(type: MediaType): Boolean =
  type == MediaType.PHOTO || type == MediaType.VIDEO || type == MediaType.ANIMATION
