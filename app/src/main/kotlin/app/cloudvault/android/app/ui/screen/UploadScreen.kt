package app.cloudvault.android.app.ui.screen

import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.VideoFile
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
import app.cloudvault.android.app.ui.common.rememberMultiFilePicker
import app.cloudvault.android.app.viewmodel.ChannelsViewModel
import app.cloudvault.android.app.viewmodel.UploadViewModel
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.component.VaultProgress
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.data.workspace.AppWorkspace

/**
 * Upload flow: pick destination channel, pick real files via the system picker,
 * and start genuine Telegram transfers to a selected writable channel.
 */
@Composable
fun UploadScreen(
  onBack: () -> Unit,
  onStarted: () -> Unit,
  initialSourceId: String? = null,
  modifier: Modifier = Modifier,
  viewModel: UploadViewModel = hiltViewModel(),
  channelsViewModel: ChannelsViewModel = hiltViewModel(),
) {
  val sources by channelsViewModel.sources.collectAsState()
  val message by viewModel.message.collectAsState()
  val busy by viewModel.busy.collectAsState()
  val batchProgress by viewModel.batchProgress.collectAsState()
  val selectedId by viewModel.selectedSourceId.collectAsState()
  var caption by remember { mutableStateOf("") }
  var picked by remember { mutableStateOf<List<String>>(emptyList()) }
  var selectionNotice by remember { mutableStateOf<String?>(null) }

  val writable = sources.filter {
    it.id != AppWorkspace.LEGACY_LOCAL_SOURCE_ID && it.isWritable && it.isConnected
  }
  androidx.compose.runtime.LaunchedEffect(initialSourceId, writable) {
    val preferred = initialSourceId?.let { id -> writable.firstOrNull { it.id == id } }
    val current = selectedId?.let { id -> writable.firstOrNull { it.id == id } }
    val destination = preferred ?: current ?: writable.firstOrNull()
    if (destination?.id != selectedId) viewModel.selectSource(destination?.id)
  }

  BackHandler(enabled = busy) { }

  val picker = rememberMultiFilePicker { uris ->
    val existing = picked.toSet()
    val added = uris.map(Uri::toString).distinct().filterNot(existing::contains)
    val remaining = UploadViewModel.MAX_UPLOAD_BATCH_SIZE - picked.size
    picked = picked + added.take(remaining)
    selectionNotice = if (added.size > remaining) {
      "Only the first ${UploadViewModel.MAX_UPLOAD_BATCH_SIZE} files are accepted in one batch."
    } else {
      null
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .imePadding(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, enabled = !busy) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = VaultColors.TextPrimary)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text("Upload", style = MaterialTheme.typography.titleLarge, color = VaultColors.TextPrimary)
        Text(
          "Files upload uncompressed, retaining their original quality",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = Space.gutter, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item(key = "pick") {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(
                Brush.linearGradient(
                  listOf(VaultColors.SignalBlue.copy(alpha = 0.2f), VaultColors.Violet.copy(alpha = 0.16f)),
                ),
              )
              .padding(20.dp),
          ) {
            Column {
              Icon(
                Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = VaultColors.SignalBlue,
                modifier = Modifier.size(30.dp),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                "Choose up to 1,000 files",
                style = MaterialTheme.typography.titleMedium,
                color = VaultColors.TextPrimary,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                "Videos, photos, audio, documents or archives",
                style = MaterialTheme.typography.bodySmall,
                color = VaultColors.TextSecondary,
              )
              Spacer(Modifier.height(14.dp))
              VaultButton(
                label = if (picked.isEmpty()) "Select multiple files" else "Add more files",
                onClick = {
                  if (picked.size < UploadViewModel.MAX_UPLOAD_BATCH_SIZE) {
                    picker()
                  }
                },
                icon = Icons.Filled.CloudUpload,
                enabled = picked.size < UploadViewModel.MAX_UPLOAD_BATCH_SIZE,
              )
              Spacer(Modifier.height(8.dp))
              Text(
                "Select several items in the Android picker (long-press the first, then tap the others). You can add more selections up to 1,000 files.",
                style = MaterialTheme.typography.bodySmall,
                color = VaultColors.TextMuted,
              )
            }
          }
          if (picked.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text("${picked.size} file(s) selected", style = MaterialTheme.typography.labelMedium, color = VaultColors.TextSecondary)
            picked.take(6).forEach { path ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Filled.Description,
                  contentDescription = null,
                  tint = VaultColors.TextMuted,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  Uri.parse(path).lastPathSegment?.substringAfterLast(':') ?: "Selected file",
                  style = MaterialTheme.typography.bodySmall,
                  color = VaultColors.TextSecondary,
                  modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.TextButton(
                  onClick = { picked = picked - path },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                  Text(
                    "Remove",
                    style = MaterialTheme.typography.labelSmall,
                    color = VaultColors.SignalBlue,
                  )
                }
              }
            }
            if (picked.size > 6) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  "+${picked.size - 6} more selected",
                  style = MaterialTheme.typography.labelSmall,
                  color = VaultColors.TextMuted,
                  modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.TextButton(onClick = { picked = emptyList(); selectionNotice = null }) {
                  Text("Clear all", color = VaultColors.SignalBlue)
                }
              }
            }
          }
          selectionNotice?.let { notice ->
            Spacer(Modifier.height(6.dp))
            Text(notice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
          }
          Spacer(Modifier.height(16.dp))
          Text(
            "CHANNEL FOLDER",
            style = MaterialTheme.typography.labelSmall,
            color = VaultColors.TextMuted,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(Modifier.height(8.dp))
        }
      }

      if (writable.isEmpty()) {
        item(key = "empty") {
          VaultEmptyState(
            icon = Icons.Filled.VideoFile,
            title = "No writable channel",
            subtitle = "Create a Telegram channel first. Each channel acts as a cloud folder for your files.",
          )
        }
      } else {
        items(writable, key = { it.id }) { source ->
          DestinationRow(
            source = source,
            selected = source.id == selectedId,
            onClick = { viewModel.selectSource(source.id) },
          )
        }
      }

      item(key = "caption") {
        Column {
          Spacer(Modifier.height(8.dp))
          VaultTextField(
            value = caption,
            onValueChange = { caption = it },
            label = "Caption (optional)",
            placeholder = "Add a note to your files",
            singleLine = false,
          )
          Spacer(Modifier.height(14.dp))
          VaultButton(
            label = if (picked.isEmpty()) "Select files first" else "Upload ${picked.size} file(s)",
            onClick = {
              viewModel.uploadAll(picked, caption) { failed, queued ->
                picked = failed
                if (failed.isEmpty()) {
                  caption = ""
                  if (queued > 0) onStarted()
                }
              }
            },
            enabled = picked.isNotEmpty() && selectedId != null && !busy,
            loading = busy,
            icon = Icons.Filled.CloudUpload,
            modifier = Modifier.fillMaxWidth(),
          )
          if (busy) {
            batchProgress?.let { progress ->
              Spacer(Modifier.height(10.dp))
              Text(
                "Processed ${progress.completed} of ${progress.total}" +
                  (if (progress.duplicates > 0) " · ${progress.duplicates} duplicate(s) skipped" else "") +
                  (if (progress.failures > 0) " · ${progress.failures} failed" else ""),
                style = MaterialTheme.typography.labelSmall,
                color = VaultColors.TextMuted,
              )
              VaultProgress(
                progress = progress.completed.toFloat() / progress.total.coerceAtLeast(1),
                height = 4.dp,
              )
            }
          }
          if (message != null) {
            Spacer(Modifier.height(10.dp))
            Text(
              message.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = VaultColors.TextSecondary,
            )
          }
          Spacer(Modifier.height(20.dp))
        }
      }
    }
  }
}

@Composable
private fun DestinationRow(
  source: StorageSource,
  selected: Boolean,
  onClick: () -> Unit,
) {
  VaultCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
    borderColor = if (selected) VaultColors.SignalBlue else VaultColors.Hairline,
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(13.dp))
          .background(Brush.linearGradient(VaultColors.gradientFor(source.id))),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          source.title.take(1).uppercase(),
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.width(Space.md))
      Column(modifier = Modifier.weight(1f)) {
        Text(source.title, style = MaterialTheme.typography.bodyLarge, color = VaultColors.TextPrimary)
        Text(
          if (source.isWritable) "Telegram channel · uploads go here" else "Connected channel · read-only",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
      if (selected) VaultBadge(text = "Selected", color = VaultColors.SignalBlue)
    }
  }
}
