package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonChip
import app.cloudvault.android.core.designsystem.component.NeonEmptyState
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  var selectedMediaType by remember { mutableStateOf<MediaType?>(null) }
  val items = remember { emptyList<CloudItem>() }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(0.dp),
  ) {
    TopAppBar(
      title = { Text("Library") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Home) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
      actions = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Search) },
          icon = Icons.Default.Search,
          contentDescription = "Search",
        )
      },
    )

    NeonSection(
      title = "Your Files",
      subtitle = "${items.size} items indexed across sources",
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      NeonChip(
        label = "All",
        selected = selectedMediaType == null,
        accent = ColorPalette.NeonCyan,
        onClick = { selectedMediaType = null },
      )
      MediaType.entries.forEach { mediaType ->
        NeonChip(
          label = mediaType.name.toTitleCase(),
          selected = selectedMediaType == mediaType,
          accent = ColorPalette.NeonMagenta,
          onClick = { selectedMediaType = mediaType },
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (items.isEmpty()) {
      NeonEmptyState(
        icon = Icons.Default.FolderOpen,
        title = "No Files Indexed",
        subtitle = "Create or connect a storage channel to begin indexing files.",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(0.dp),
      ) {
        items(items, key = { it.id }) { item ->
          NeonCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .clickable { onNavigateTo(NavDestination.ItemDetail(item.id)) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .background(
                    ColorPalette.SurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                  ),
                contentAlignment = Alignment.Center,
              ) {
                when (item.mediaType) {
                  MediaType.PHOTO -> Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    tint = ColorPalette.NeonCyan,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.VIDEO -> Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = null,
                    tint = ColorPalette.NeonMagenta,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.AUDIO -> Icon(
                    imageVector = Icons.Default.Audiotrack,
                    contentDescription = null,
                    tint = ColorPalette.NeonAmber,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.ARCHIVE -> Icon(
                    imageVector = Icons.Default.FolderZip,
                    contentDescription = null,
                    tint = ColorPalette.NeonAmber,
                    modifier = Modifier.size(24.dp),
                  )
                  else -> Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = ColorPalette.TextSecondary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(
                modifier = Modifier.weight(1f),
              ) {
                Text(
                  text = item.displayName,
                  style = MaterialTheme.typography.bodyMedium,
                  color = ColorPalette.TextPrimary,
                  maxLines = 1,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val extLabel = item.extension.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "FILE"
                Text(
                  text = "$extLabel  •  ${formatSize(item.sizeBytes)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = ColorPalette.TextSecondary,
                )
              }

              val availabilityColor = when (item.availability) {
                ItemAvailability.AVAILABLE -> ColorPalette.NeonCyan
                ItemAvailability.PENDING -> ColorPalette.NeonAmber
                ItemAvailability.MISSING -> ColorPalette.NeonRed
                ItemAvailability.DELETED -> ColorPalette.TextMuted
                ItemAvailability.UNSUPPORTED -> ColorPalette.TextMuted
              }
              NeonChip(
                label = item.availability.name.toTitleCase(),
                selected = true,
                accent = availabilityColor,
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

private fun String.toTitleCase(): String =
  lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }

private fun formatSize(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(0, pre.lastIndex)
  return String.format(Locale.US, "%.1f %s", bytes.toDouble() / 1024.0.pow(exp), pre[exp])
}
