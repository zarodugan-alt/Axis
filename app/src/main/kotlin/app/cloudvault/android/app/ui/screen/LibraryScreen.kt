package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import app.cloudvault.android.core.model.MediaType

@Composable
fun LibraryScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  val selectedMediaType by remember { mutableStateOf<MediaType?>(null) }
  val items = remember { emptyList<app.cloudvault.android.core.model.CloudItem>() }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(0.dp),
  ) {
    TopAppBar(
      title = { Text("Library") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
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
          onClick = { },
          icon = androidx.compose.material.icons.Icons.Default.Search,
          contentDescription = "Search",
        )
      },
    )

    NeonSection(
      title = "Your Files",
      subtitle = "${items.size} items indexed across sources",
    )

    // Media type filter chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      NeonChip(
        label = "All",
        selected = selectedMediaType == null,
        accent = ColorPalette.NeonCyan,
        onClick = { selectedMediaType = null },
      )
      MediaType.values().forEach { mediaType ->
        NeonChip(
          label = mediaType.name.capitalize(),
          selected = selectedMediaType == mediaType,
          accent = ColorPalette.NeonMagenta,
          onClick = { selectedMediaType = mediaType },
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (items.isEmpty()) {
      NeonEmptyState(
        icon = androidx.compose.material.icons.Icons.Default.FolderOpen,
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
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Media type icon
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
                    imageVector = androidx.compose.material.icons.Icons.Default.Image,
                    contentDescription = null,
                    tint = ColorPalette.NeonCyan,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.VIDEO -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Videocam,
                    contentDescription = null,
                    tint = ColorPalette.NeonMagenta,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.AUDIO -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Audiotrack,
                    contentDescription = null,
                    tint = ColorPalette.NeonAmber,
                    modifier = Modifier.size(24.dp),
                  )
                  MediaType.ARCHIVE -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.FolderZip,
                    contentDescription = null,
                    tint = ColorPalette.NeonAmber,
                    modifier = Modifier.size(24.dp),
                  )
                  else -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Description,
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
                Text(
                  text = "${item.extension?.uppercase() ?: "FILE"}  •  ${formatSize(item.sizeBytes)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = ColorPalette.TextSecondary,
                )
              }

              // Availability badge
              val availabilityColor = when (item.availability) {
                app.cloudvault.android.core.model.ItemAvailability.AVAILABLE -> ColorPalette.NeonCyan
                app.cloudvault.android.core.model.ItemAvailability.PENDING -> ColorPalette.NeonAmber
                app.cloudvault.android.core.model.ItemAvailability.MISSING -> ColorPalette.NeonRed
                app.cloudvault.android.core.model.ItemAvailability.DELETED -> ColorPalette.TextMuted
                app.cloudvault.android.core.model.ItemAvailability.UNSUPPORTED -> ColorPalette.TextMuted
              }
              NeonChip(
                label = item.availability.name.capitalize(),
                selected = true,
                accent = availabilityColor,
                modifier = Modifier.size(0.dp),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

private fun formatSize(bytes: Long): String {
  if (bytes < 1024) return "$bytes B"
  val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  return String.format("%.1f %s", bytes.toDouble() / Math.pow(1024, exp), pre[exp])
}
