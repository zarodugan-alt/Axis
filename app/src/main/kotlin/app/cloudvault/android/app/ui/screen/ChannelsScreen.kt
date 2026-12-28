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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.ChannelsViewModel
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultSectionHeader
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode

/** Channel hub: every Telegram channel can serve as a folder for its files. */
@Composable
fun ChannelsScreen(
  onOpenChannel: (String) -> Unit,
  onCreateChannel: () -> Unit,
  onConnectChannel: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ChannelsViewModel = hiltViewModel(),
) {
  val sources by viewModel.sources.collectAsState()
  val counts by viewModel.counts.collectAsState()
  val busy by viewModel.busy.collectAsState()

  val channels = sources.filterNot { it.id == "local-vault" }
  val owned = channels.filter { it.isOwned() }
  val external = channels.filter { it.isExternal() }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(start = Space.gutter, end = Space.gutter, top = 14.dp, bottom = 130.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "actions") {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        VaultButton(
          label = "New channel",
          onClick = onCreateChannel,
          icon = Icons.Filled.Add,
          loading = busy,
          modifier = Modifier.weight(1f),
        )
        VaultButton(
          label = "Connect",
          onClick = onConnectChannel,
          icon = Icons.Filled.Link,
          accent = VaultColors.Slate,
          contentColor = VaultColors.TextPrimary,
          modifier = Modifier.weight(1f),
        )
      }
    }

    if (channels.isEmpty()) {
      item(key = "empty") {
        VaultEmptyState(
          icon = Icons.Filled.CloudQueue,
          title = "No storage channels",
          subtitle = "Create a private channel or connect an existing one to sync your cloud vault.",
          action = { VaultButton(label = "Create a channel", onClick = onCreateChannel) },
        )
      }
    }

    if (owned.isNotEmpty()) {
      item(key = "ownedHeader") {
        Spacer(Modifier.height(6.dp))
        VaultSectionHeader(
          title = "Your storage channels",
          subtitle = "Writable · private to your account",
          modifier = Modifier.padding(top = 4.dp),
        )
      }
      items(owned, key = { it.id }) { source ->
        ChannelTile(
          source = source,
          itemCount = counts[source.id] ?: 0,
          onClick = { onOpenChannel(source.id) },
          onRefresh = { viewModel.index(source.id) },
        )
      }
    }

    if (external.isNotEmpty()) {
      item(key = "externalHeader") {
        Spacer(Modifier.height(6.dp))
        VaultSectionHeader(
          title = "Connected channels",
          subtitle = "Browse connected channels and their files",
          modifier = Modifier.padding(top = 4.dp),
        )
      }
      items(external, key = { it.id }) { source ->
        ChannelTile(
          source = source,
          itemCount = counts[source.id] ?: 0,
          onClick = { onOpenChannel(source.id) },
          onRefresh = { viewModel.index(source.id) },
        )
      }
    }
  }
}

@Composable
fun ChannelTile(
  source: StorageSource,
  itemCount: Int,
  onClick: () -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  VaultCard(modifier = modifier, onClick = onClick) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(17.dp))
          .background(Brush.linearGradient(VaultColors.gradientFor(source.id))),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          source.title.take(1).uppercase(),
          style = MaterialTheme.typography.titleLarge,
          color = androidx.compose.ui.graphics.Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.width(Space.md))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            source.title,
            style = MaterialTheme.typography.titleSmall,
            color = VaultColors.TextPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (source.hasProtectedContent) {
            Spacer(Modifier.width(6.dp))
            VaultBadge(text = "Protected", color = VaultColors.Amber)
          }
        }
        Spacer(Modifier.height(3.dp))
        Text(
          listOfNotNull(
            "$itemCount items",
            when (source.syncMode) {
              SyncMode.FULL_HISTORY -> "Full history"
              SyncMode.INCREMENTAL_ONLY -> "Incremental"
              SyncMode.PAUSED -> "Paused"
            },
            source.lastSuccessfulSync?.let { formatRelative(it) },
          ).joinToString(" · "),
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
          maxLines = 1,
        )
        source.lastError?.let { error ->
          Spacer(Modifier.height(4.dp))
          Text(
            error,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
            maxLines = 1,
          )
        }
      }
      Spacer(Modifier.width(Space.sm))
      IconButton(onClick = onRefresh) {
        Icon(
          Icons.Filled.Refresh,
          contentDescription = "Sync now",
          tint = VaultColors.TextSecondary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
