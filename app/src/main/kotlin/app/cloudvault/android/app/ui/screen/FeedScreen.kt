package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.VideoLibrary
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
import app.cloudvault.android.app.ui.components.label
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.FeedFilter
import app.cloudvault.android.app.viewmodel.FeedViewModel
import app.cloudvault.android.core.designsystem.component.MediaPlaceholder
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.MediaType

/**
 * Feed: a media discovery surface. A "continue watching"-style hero, a category
 * rail, then either a rich 16:9 grid or a dense messenger-style list.
 */
@Composable
fun FeedScreen(
  onOpenItem: (String) -> Unit,
  onUpload: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: FeedViewModel = hiltViewModel(),
) {
  val items by viewModel.visibleItems.collectAsState()
  val allItems by viewModel.items.collectAsState()
  val sources by viewModel.sources.collectAsState()
  val channelCount = sources.count { it.id != "local-vault" }
  val titles by viewModel.sourceTitles.collectAsState()
  val activeFilter by viewModel.filter.collectAsState()
  var dense by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()

  val hero = remember(allItems) {
    allItems.firstOrNull { it.mediaType == MediaType.VIDEO || it.mediaType == MediaType.PHOTO }
      ?: allItems.firstOrNull()
  }
  val totalBytes = remember(allItems) { allItems.sumOf { it.sizeBytes } }

  LazyColumn(
    state = listState,
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(bottom = 120.dp),
  ) {
    item(key = "rail") {
      Column {
        LazyRow(
          contentPadding = PaddingValues(horizontal = Space.gutter),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(FeedFilter.entries.toList(), key = { it.name }) { filter ->
            VaultChip(
              label = filter.label,
              selected = filter == activeFilter,
              onClick = { viewModel.filter.value = filter },
            )
          }
        }
        Spacer(Modifier.height(14.dp))
      }
    }

    if (hero != null && activeFilter == FeedFilter.ALL && allItems.size > 2) {
      item(key = "hero") {
        Column {
          HeroCard(item = hero, sourceTitle = titles[hero.sourceId]) { onOpenItem(hero.id) }
          Spacer(Modifier.height(18.dp))
        }
      }
    }

    item(key = "summary") {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.gutter),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (allItems.isEmpty()) "Your files" else "${allItems.size} files",
              style = MaterialTheme.typography.titleLarge,
              color = VaultColors.TextPrimary,
            )
            Text(
              text = listOfNotNull(
                formatBytes(totalBytes).takeIf { totalBytes > 0 },
                "$channelCount channel${if (channelCount == 1) "" else "s"}",
              ).joinToString(" · "),
              style = MaterialTheme.typography.bodySmall,
              color = VaultColors.TextMuted,
            )
          }
          IconButton(onClick = { dense = !dense }) {
            Icon(
              if (dense) Icons.Filled.GridView else Icons.Filled.List,
              contentDescription = if (dense) "Grid view" else "List view",
              tint = VaultColors.TextSecondary,
            )
          }
        }
        Spacer(Modifier.height(12.dp))
      }
    }

    if (items.isEmpty()) {
      item(key = "empty") {
        VaultEmptyState(
          icon = Icons.Filled.VideoLibrary,
          title = if (allItems.isEmpty()) "Nothing here yet" else "No matches",
          subtitle = if (allItems.isEmpty()) {
            "Create a Telegram channel, then add images, videos, archives, and other files here."
          } else {
            "Try a different category or clear the search."
          },
          action = {
            if (allItems.isEmpty()) {
              VaultButton(
                label = "Upload something",
                onClick = onUpload,
              )
            } else {
              VaultButton(
                label = "Show all",
                onClick = { viewModel.filter.value = FeedFilter.ALL },
                accent = VaultColors.Slate,
                contentColor = VaultColors.TextPrimary,
              )
            }
          },
        )
      }
    } else if (dense) {
      items(items, key = { it.id }) { item ->
        Column {
          FileRow(
            item = item,
            onClick = { onOpenItem(item.id) },
            subtitle = listOfNotNull(
              titles[item.sourceId],
              formatRelative(item.messageDate).takeIf { it.isNotBlank() },
            ).joinToString(" · "),
          )
        }
      }
    } else {
      item(key = "grid") {
        MediaGrid(
          items = items,
          onItemClick = { onOpenItem(it.id) },
          sourceTitles = titles,
          columns = 2,
          modifier = Modifier.padding(horizontal = Space.gutter),
        )
      }
    }
  }
}

@Composable
private fun HeroCard(
  item: CloudItem,
  sourceTitle: String?,
  onClick: () -> Unit,
) {
  Column(modifier = Modifier.clickable(onClick = onClick)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = Space.gutter)
        .height(198.dp)
        .clip(RoundedCornerShape(24.dp)),
    ) {
      MediaPlaceholder(seed = item.id, modifier = Modifier.fillMaxSize())
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(Color.Transparent, VaultColors.Canvas.copy(alpha = 0.92f)),
            ),
          ),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(18.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          VaultBadge(
            text = if (item.mediaType == MediaType.VIDEO) "Featured video" else "Featured",
            color = VaultColors.Crimson,
            solid = true,
          )
          Spacer(Modifier.width(8.dp))
          sourceTitle?.let {
            Text(
              it,
              style = MaterialTheme.typography.labelSmall,
              color = VaultColors.TextSecondary,
            )
          }
        }
        Spacer(Modifier.height(10.dp))
        Text(
          item.displayName.ifBlank { item.originalFileName },
          style = MaterialTheme.typography.headlineSmall,
          color = VaultColors.TextPrimary,
          maxLines = 2,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          listOf(item.mediaType.label, formatBytes(item.sizeBytes), formatRelative(item.messageDate))
            .joinToString(" · "),
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
    }
    Spacer(Modifier.height(14.dp))
  }
}
