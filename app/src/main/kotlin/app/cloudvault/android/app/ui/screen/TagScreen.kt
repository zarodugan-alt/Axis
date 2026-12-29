package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.components.FileRow
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.viewmodel.TagViewModel
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultTopBar
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/** All items carrying a single tag. */
@Composable
fun TagScreen(
  tagId: String,
  onBack: () -> Unit,
  onOpenItem: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: TagViewModel = hiltViewModel(),
) {
  LaunchedEffect(tagId) { viewModel.bind(tagId) }
  val items by viewModel.items.collectAsState()
  val tag by viewModel.tag.collectAsState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
  ) {
    VaultTopBar(
      title = tag?.let { "#${it.name}" } ?: "Tag",
      subtitle = "${items.size} items",
      onBack = onBack,
    )
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 60.dp),
    ) {
      item(key = "summary") {
        Column(modifier = Modifier.padding(horizontal = Space.gutter, vertical = 6.dp)) {
          Text(
            formatBytes(items.sumOf { it.sizeBytes }),
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
          Spacer(Modifier.height(8.dp))
        }
      }
      if (items.isEmpty()) {
        item(key = "empty") {
          VaultEmptyState(
            icon = Icons.Filled.LocalOffer,
            title = "No items with this tag",
            subtitle = "Open an item and add this tag from its detail page.",
          )
        }
      }
      items(items, key = { it.id }) { item ->
        FileRow(item = item, onClick = { onOpenItem(item.id) })
      }
    }
  }
}
