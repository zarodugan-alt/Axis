package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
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
import app.cloudvault.android.app.viewmodel.FolderDetailViewModel
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultTopBar
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/** Contents of a CloudVault folder. */
@Composable
fun FolderDetailScreen(
  folderId: String,
  onBack: () -> Unit,
  onOpenItem: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: FolderDetailViewModel = hiltViewModel(),
) {
  LaunchedEffect(folderId) { viewModel.bind(folderId) }
  val folder by viewModel.folder.collectAsState()
  val items by viewModel.items.collectAsState()
  val breadcrumbs by viewModel.breadcrumbs.collectAsState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
  ) {
    VaultTopBar(
      title = folder?.name ?: "Folder",
      subtitle = breadcrumbs.joinToString(" › ") { it.name }.ifBlank { null },
      onBack = onBack,
    )
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 130.dp),
    ) {
      item(key = "summary") {
        Column(modifier = Modifier.padding(horizontal = Space.gutter, vertical = 6.dp)) {
          Text(
            "${items.size} items · ${formatBytes(items.sumOf { it.sizeBytes })}",
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
          Spacer(Modifier.height(8.dp))
        }
      }
      if (items.isEmpty()) {
        item(key = "empty") {
          VaultEmptyState(
            icon = Icons.Filled.FolderOpen,
            title = "This folder is empty",
            subtitle = "Open any item and toggle this folder on to collect it here.",
          )
        }
      }
      items(items, key = { it.id }) { item ->
        FileRow(item = item, onClick = { onOpenItem(item.id) })
      }
    }
  }
}
