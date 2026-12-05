package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.components.FileRow
import app.cloudvault.android.app.ui.components.MediaGrid
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.ChannelDetailViewModel
import app.cloudvault.android.app.viewmodel.FeedFilter
import app.cloudvault.android.app.viewmodel.matches
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultTopBar
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.SyncMode

/** A single channel's content, styled like a channel page. */
@Composable
fun ChannelDetailScreen(
  sourceId: String,
  onBack: () -> Unit,
  onOpenItem: (String) -> Unit,
  onUpload: () -> Unit,
  onSearch: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ChannelDetailViewModel = hiltViewModel(),
) {
  viewModel.bind(sourceId)
  val source by viewModel.source.collectAsState()
  val items by viewModel.items.collectAsState()
  val filter by viewModel.filter.collectAsState()
  var menu by remember { mutableStateOf(false) }

  val filtered = remember(items, filter) { items.filter { filter.matches(it) } }
  val totalSize = remember(items) { items.sumOf { it.sizeBytes } }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
  ) {
    VaultTopBar(
      title = source?.title ?: "Channel",
      subtitle = source?.let {
        listOfNotNull(
          "${items.size} items",
          formatBytes(totalSize).takeIf { totalSize > 0 },
          it.lastSuccessfulSync?.let { ts -> "synced ${formatRelative(ts)}" },
        ).joinToString(" · ")
      },
      onBack = onBack,
      actions = {
        IconButton(onClick = onSearch) {
          Icon(Icons.Filled.Search, contentDescription = "Search", tint = VaultColors.TextSecondary)
        }
        Box {
          IconButton(onClick = { menu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Channel actions", tint = VaultColors.TextSecondary)
          }
          DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
              text = { Text("Sync now") },
              leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
              onClick = {
                menu = false
                viewModel.syncNow()
              },
            )
            DropdownMenuItem(
              text = { Text("Full history backfill") },
              leadingIcon = { Icon(Icons.Filled.CloudDownload, contentDescription = null) },
              onClick = {
                menu = false
                viewModel.backfill()
              },
            )
            DropdownMenuItem(
              text = { Text("Pause syncing") },
              onClick = {
                menu = false
                viewModel.setSyncMode(SyncMode.PAUSED)
              },
            )
            DropdownMenuItem(
              text = { Text("Resume syncing") },
              onClick = {
                menu = false
                viewModel.setSyncMode(SyncMode.FULL_HISTORY)
              },
            )
          }
        }
      },
    )

    source?.let { src ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = Space.gutter, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(VaultColors.gradientFor(src.id))),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            src.title.take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(Modifier.width(Space.md))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            if (src.isOwned()) "Storage channel" else "Connected channel",
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextSecondary,
          )
          Text(
            src.username?.let { "@$it" } ?: "Private",
            style = MaterialTheme.typography.labelSmall,
            color = VaultColors.TextMuted,
          )
        }
        VaultBadge(
          text = if (src.isWritable) "Writable" else "Read-only",
          color = if (src.isWritable) VaultColors.Mint else VaultColors.Amber,
        )
      }
    }

    LazyRow(
      contentPadding = PaddingValues(horizontal = Space.gutter, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(FeedFilter.entries.toList()) { f ->
        VaultChip(label = f.label, selected = f == filter, onClick = { viewModel.setFilter(f) })
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = Space.gutter, end = Space.gutter, top = 6.dp, bottom = 130.dp),
    ) {
      if (filtered.isEmpty()) {
        item(key = "empty") {
          VaultEmptyState(
            icon = Icons.Filled.CloudUpload,
            title = if (items.isEmpty()) "Channel is empty" else "No matches",
            subtitle = if (items.isEmpty()) {
              "Upload a file here, or sync the channel to index existing messages."
            } else {
              "Try another category."
            },
            action = if (items.isEmpty() && source?.isWritable == true) {
              { VaultButton(label = "Upload here", onClick = onUpload, icon = Icons.Filled.CloudUpload) }
            } else {
              null
            },
          )
        }
      } else {
        item(key = "grid") {
          MediaGrid(
            items = filtered.take(20),
            onItemClick = { onOpenItem(it.id) },
            sourceTitles = emptyMap(),
            columns = 2,
          )
          Spacer(Modifier.height(16.dp))
        }
        item(key = "allHeader") {
          Text(
            "All files",
            style = MaterialTheme.typography.titleMedium,
            color = VaultColors.TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp),
          )
        }
        items(filtered, key = { it.id }) { item ->
          FileRow(item = item, onClick = { onOpenItem(item.id) })
        }
      }
    }
  }
}
