package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.LibraryViewModel
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultSectionHeader
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.Folder
import app.cloudvault.android.core.model.Tag

/** Library: nested folders, tags, and channel shortcuts. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
  onOpenFolder: (String) -> Unit,
  onOpenTag: (String) -> Unit,
  onOpenChannel: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: LibraryViewModel = hiltViewModel(),
) {
  val folders by viewModel.folders.collectAsState()
  val tags by viewModel.tags.collectAsState()
  val sourceList by viewModel.sources.collectAsState()
  val sources = sourceList.filterNot { it.id == "local-vault" }
  var showCreate by remember { mutableStateOf(false) }
  var newName by remember { mutableStateOf("") }
  var editing by remember { mutableStateOf<Folder?>(null) }
  var confirmDelete by remember { mutableStateOf<Folder?>(null) }

  val roots = folders.filter { it.parentId == null }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(Space.gutter, 14.dp, Space.gutter, 130.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "folderHeader") {
      Row(verticalAlignment = Alignment.CenterVertically) {
        VaultSectionHeader(
          title = "Folders",
          subtitle = "Organize anything without moving messages",
          modifier = Modifier.weight(1f),
        )
        VaultButton(
          label = "New",
          onClick = { showCreate = true },
          icon = Icons.Filled.CreateNewFolder,
        )
      }
    }

    if (roots.isEmpty()) {
      item(key = "folderEmpty") {
        VaultEmptyState(
          icon = Icons.Filled.Folder,
          title = "No folders yet",
          subtitle = "Folders group items across channels. Telegram messages stay untouched.",
          action = { VaultButton(label = "Create folder", onClick = { showCreate = true }) },
        )
      }
    } else {
      items(roots, key = { it.id }) { folder ->
        FolderRow(
          folder = folder,
          children = folders.filter { it.parentId == folder.id },
          onClick = { onOpenFolder(folder.id) },
          onRename = { editing = folder },
          onDelete = { confirmDelete = folder },
        )
      }
    }

    if (tags.isNotEmpty()) {
      item(key = "tagHeader") {
        Spacer(Modifier.height(6.dp))
        VaultSectionHeader(title = "Tags", subtitle = "Tap to filter the library")
      }
      item(key = "tags") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          tags.forEach { tag -> TagPill(tag = tag, onClick = { onOpenTag(tag.id) }) }
        }
      }
    }

    if (sources.isNotEmpty()) {
      item(key = "channelHeader") {
        Spacer(Modifier.height(6.dp))
        VaultSectionHeader(title = "Channels", subtitle = "Jump into a source")
      }
      items(sources, key = { "src-${it.id}" }) { source ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(VaultColors.Velvet)
            .clickable { onOpenChannel(source.id) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.linearGradient(VaultColors.gradientFor(source.id))),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              source.title.take(1).uppercase(),
              color = androidx.compose.ui.graphics.Color.White,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(Modifier.width(Space.md))
          Text(
            source.title,
            style = MaterialTheme.typography.bodyLarge,
            color = VaultColors.TextPrimary,
            modifier = Modifier.weight(1f),
          )
          Text(
            if (source.isOwned()) "Storage" else "Synced",
            style = MaterialTheme.typography.labelSmall,
            color = VaultColors.TextMuted,
          )
        }
      }
    }
  }

  if (showCreate) {
    AlertDialog(
      onDismissRequest = { showCreate = false },
      title = { Text("New folder") },
      text = {
        VaultTextField(
          value = newName,
          onValueChange = { newName = it },
          label = "Folder name",
          placeholder = "Design references",
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.createFolder(newName, null)
            newName = ""
            showCreate = false
          },
          enabled = newName.isNotBlank(),
        ) { Text("Create") }
      },
      dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } },
    )
  }

  editing?.let { folder ->
    var name by remember(folder.id) { mutableStateOf(folder.name) }
    AlertDialog(
      onDismissRequest = { editing = null },
      title = { Text("Rename folder") },
      text = { VaultTextField(value = name, onValueChange = { name = it }, label = "Name") },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.renameFolder(folder.id, name)
            editing = null
          },
          enabled = name.isNotBlank(),
        ) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } },
    )
  }

  confirmDelete?.let { folder ->
    AlertDialog(
      onDismissRequest = { confirmDelete = null },
      title = { Text("Delete folder?") },
      text = { Text("Items stay in their channels. Only the folder grouping is removed.") },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.deleteFolder(folder.id)
            confirmDelete = null
          },
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Keep") } },
    )
  }
}

@Composable
private fun FolderRow(
  folder: Folder,
  children: List<Folder>,
  onClick: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
) {
  var menu by remember { mutableStateOf(false) }
  VaultCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(VaultColors.SignalBlue.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Filled.Folder, contentDescription = null, tint = VaultColors.SignalBlue, modifier = Modifier.size(20.dp))
      }
      Spacer(Modifier.width(Space.md))
      Column(modifier = Modifier.weight(1f)) {
        Text(folder.name, style = MaterialTheme.typography.bodyLarge, color = VaultColors.TextPrimary)
        Text(
          if (children.isEmpty()) "Folder" else "${children.size} subfolders",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
      Box {
        IconButton(onClick = { menu = true }) {
          Icon(Icons.Filled.MoreVert, contentDescription = "Folder actions", tint = VaultColors.TextMuted)
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
          DropdownMenuItem(text = { Text("Rename") }, onClick = { menu = false; onRename() })
          DropdownMenuItem(text = { Text("Delete") }, onClick = { menu = false; onDelete() })
        }
      }
    }
  }
}

@Composable
private fun TagPill(tag: Tag, onClick: () -> Unit) {
  VaultChip(
    label = "#${tag.name}",
    selected = false,
    onClick = onClick,
    icon = Icons.Filled.Label,
  )
}
