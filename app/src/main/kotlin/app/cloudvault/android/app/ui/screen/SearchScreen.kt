package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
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

@Composable
fun SearchScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  val query by remember { mutableStateOf("") }
  val mediaFilter by remember { mutableStateOf<app.cloudvault.android.core.model.MediaType?>(null) }
  val results = remember { emptyList<app.cloudvault.android.core.model.CloudItem>() }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = {
        TextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("Search files...") },
          colors = TextFieldDefaults.textFieldColors(
            focusedIndicatorColor = ColorPalette.NeonCyan,
            unfocusedIndicatorColor = ColorPalette.TextMuted,
            focusedLabelColor = ColorPalette.NeonCyan,
            unfocusedLabelColor = ColorPalette.TextSecondary,
            textColor = ColorPalette.TextPrimary,
            placeholderColor = ColorPalette.TextMuted,
          ),
          modifier = Modifier.fillMaxWidth(0.7f),
          singleLine = true,
          shape = RoundedCornerShape(8.dp),
          colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = ColorPalette.NeonCyan,
            unfocusedBorderColor = ColorPalette.GridLine,
            focusedLabelColor = ColorPalette.NeonCyan,
            unfocusedLabelColor = ColorPalette.TextSecondary,
          ),
        )
      },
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
    )

    if (query.isBlank()) {
      NeonEmptyState(
        icon = androidx.compose.material.icons.Icons.Default.Search,
        title = "Search Files",
        subtitle = "Enter keywords to search indexed files and captions.",
        modifier = Modifier.fillMaxSize(),
      )
    } else if (results.isEmpty()) {
      NeonEmptyState(
        icon = androidx.compose.material.icons.Icons.Default.OfflineBolt,
        title = "No Results",
        subtitle = "No files matched your search.",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      NeonSection(
        title = "Search Results",
        subtitle = "${results.size} match${if (results.size != 1) "es" else ""} for \"$query\"",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(0.dp),
      ) {
        items(results, key = { it.id }) { item ->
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
                  app.cloudvault.android.core.model.MediaType.PHOTO -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Image,
                    contentDescription = null,
                    tint = ColorPalette.NeonCyan,
                    modifier = Modifier.size(24.dp),
                  )
                  app.cloudvault.android.core.model.MediaType.VIDEO -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Videocam,
                    contentDescription = null,
                    tint = ColorPalette.NeonMagenta,
                    modifier = Modifier.size(24.dp),
                  )
                  app.cloudvault.android.core.model.MediaType.AUDIO -> Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Audiotrack,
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

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.displayName,
                  style = MaterialTheme.typography.bodyMedium,
                  color = ColorPalette.TextPrimary,
                  maxLines = 1,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = item.caption?.take(80) ?: item.extension?.uppercase() ?: "FILE",
                  style = MaterialTheme.typography.bodySmall,
                  color = ColorPalette.TextSecondary,
                  maxLines = 2,
                )
              }

              NeonChip(
                label = formatSize(item.sizeBytes),
                selected = true,
                accent = ColorPalette.NeonCyan,
                modifier = Modifier.size(0.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

private fun formatSize(bytes: Long): String {
  if (bytes < 1024) return "$bytes B"
  val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  return String.format("%.1f %s", bytes.toDouble() / Math.pow(1024, exp), pre[exp])
}
