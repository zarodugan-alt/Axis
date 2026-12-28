package app.cloudvault.android.app.ui.screen

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import app.cloudvault.android.app.ui.common.openWithSystem
import app.cloudvault.android.app.ui.common.rememberCreateDocument
import app.cloudvault.android.app.ui.common.shareFile
import app.cloudvault.android.app.ui.components.LocalThumbnail
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatDuration
import app.cloudvault.android.app.ui.components.label
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.ItemDetailViewModel
import app.cloudvault.android.core.designsystem.component.MediaPlaceholder
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultTextButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.MediaType
import java.io.File
import kotlinx.coroutines.delay

/**
 * Item detail: in-app playback for cached video/audio, image preview, full
 * metadata, tag/folder assignment, download and system share/open actions.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ItemDetailScreen(
  itemId: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ItemDetailViewModel = hiltViewModel(),
) {
  val item by viewModel.item.collectAsState()
  val tags by viewModel.tags.collectAsState()
  val allTags by viewModel.allTags.collectAsState()
  val folders by viewModel.folders.collectAsState()
  val folderIds by viewModel.folderIds.collectAsState()
  val message by viewModel.message.collectAsState()
  val busy by viewModel.busy.collectAsState()

  val context = LocalContext.current
  var showTagDialog by remember { mutableStateOf(false) }
  var newTag by remember { mutableStateOf("") }
  var playing by remember(itemId) { mutableStateOf(false) }
  val streaming by viewModel.streaming.collectAsState()
  val streamingPath by viewModel.streamingPath.collectAsState()
  val archiveImages by viewModel.archiveImages.collectAsState()
  val slideshowIntervalSeconds by viewModel.zipSlideshowIntervalSeconds.collectAsState()
  var showZipSlideshow by remember(itemId) { mutableStateOf(false) }
  var openSlideshowWhenReady by remember(itemId) { mutableStateOf(false) }

  LaunchedEffect(archiveImages, openSlideshowWhenReady) {
    if (openSlideshowWhenReady && archiveImages.isNotEmpty()) {
      showZipSlideshow = true
      openSlideshowWhenReady = false
    }
  }

  // Kick off playback as soon as the cache fill completes.
  androidx.compose.runtime.LaunchedEffect(streamingPath) {
    if (streamingPath != null) {
      playing = true
      viewModel.consumedStreamingPath()
    }
  }

  val exportLauncher = rememberCreateDocument(
    mimeType = item?.mimeType ?: "application/octet-stream",
  ) { uri -> viewModel.exportTo(uri.toString()) }

  LaunchedEffect(itemId) {
    viewModel.load(itemId)
    viewModel.clearArchiveSlideshow()
  }

  val current = item
  if (current == null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Loading item…", style = MaterialTheme.typography.bodySmall, color = VaultColors.TextMuted)
    }
    return
  }

  // `localFilePath` covers both the media cache and files the user imported locally.
  val cachedPath = current.localFilePath?.takeIf { File(it).exists() }
  val archiveThumb = current.thumbnailCachePath?.takeIf { File(it).exists() }
  val isZipArchive = current.mediaType == MediaType.ARCHIVE && current.extension.equals("zip", ignoreCase = true)
  LaunchedEffect(itemId, current.id, isZipArchive) {
    if (current.id == itemId && isZipArchive) {
      // Opening a ZIP item starts the slideshow as soon as its first-image
      // thumbnail and bounded gallery extraction are ready.
      openSlideshowWhenReady = true
      viewModel.prepareArchiveSlideshow(itemId)
    }
  }
  val isPlayable = current.mediaType == MediaType.VIDEO ||
    current.mediaType == MediaType.AUDIO ||
    current.mediaType == MediaType.ANIMATION

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .verticalScroll(rememberScrollState()),
  ) {
    // ---- Media stage ----
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .background(Color.Black),
    ) {
      when {
        isPlayable && cachedPath != null && playing -> {
          VideoStage(path = cachedPath, isAudio = current.mediaType == MediaType.AUDIO)
        }
        isZipArchive && archiveThumb != null -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .clickable {
                if (archiveImages.isNotEmpty()) {
                  showZipSlideshow = true
                } else {
                  openSlideshowWhenReady = true
                  viewModel.prepareArchiveSlideshow(itemId)
                }
              },
          ) {
            AsyncImage(
              model = File(archiveThumb),
              contentDescription = "First image in ${current.originalFileName}",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.58f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = "Start ZIP slideshow", tint = Color.White)
            }
            VaultBadge(
              text = "ZIP · tap to view ${archiveImages.size.takeIf { it > 0 } ?: "images"}",
              color = VaultColors.SignalBlue,
              modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            )
          }
        }
        current.mediaType == MediaType.PHOTO || current.mediaType == MediaType.VIDEO ||
          current.mediaType == MediaType.ANIMATION -> {
          MediaPlaceholder(seed = current.id, modifier = Modifier.fillMaxSize())
          LocalThumbnail(item = current, modifier = Modifier.fillMaxSize())
          if (isPlayable && (cachedPath != null || !streaming)) {
            Box(
              modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.5f)),
              contentAlignment = Alignment.Center,
            ) {
              IconButton(onClick = { if (cachedPath != null) playing = true else viewModel.play(itemId) }) {
                Icon(
                  Icons.Filled.PlayArrow,
                  contentDescription = "Play",
                  tint = Color.White,
                  modifier = Modifier.size(32.dp),
                )
              }
            }
          }
        }
        else -> {
          MediaPlaceholder(seed = current.id, modifier = Modifier.fillMaxSize())
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              current.extension.uppercase().ifBlank { "FILE" },
              style = MaterialTheme.typography.displaySmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              formatBytes(current.sizeBytes),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.75f),
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)),
          contentAlignment = Alignment.Center,
        ) {
          IconButton(onClick = onBack) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White,
            )
          }
        }
        Spacer(Modifier.weight(1f))
        if (cachedPath != null) {
          VaultBadge(text = "Cached", color = VaultColors.Mint)
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    Column(modifier = Modifier.padding(horizontal = Space.gutter)) {
      Text(
        current.displayName.ifBlank { current.originalFileName },
        style = MaterialTheme.typography.headlineSmall,
        color = VaultColors.TextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        listOfNotNull(
          current.mediaType.label,
          formatBytes(current.sizeBytes),
          formatRelative(current.messageDate).takeIf { it.isNotBlank() },
          formatDuration(current.durationSeconds),
        ).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = VaultColors.TextMuted,
      )

      current.caption?.takeIf { it.isNotBlank() }?.let { caption ->
        Spacer(Modifier.height(10.dp))
        Text(
          caption,
          style = MaterialTheme.typography.bodyLarge,
          color = VaultColors.TextSecondary,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(Modifier.height(18.dp))

      // ---- Primary actions ----
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (isZipArchive) {
          VaultButton(
            label = "Play ZIP slideshow",
            onClick = {
              if (archiveImages.isNotEmpty()) {
                showZipSlideshow = true
              } else {
                openSlideshowWhenReady = true
                viewModel.prepareArchiveSlideshow(itemId)
              }
            },
            icon = Icons.Filled.PlayCircle,
            loading = busy,
            modifier = Modifier.weight(1f),
          )
        } else if (isPlayable) {
          VaultButton(
            label = if (cachedPath != null) "Play" else "Stream",
            onClick = {
              if (cachedPath != null) {
                playing = true
              } else {
                // Streams into the evictable media cache — no permanent download.
                viewModel.play(itemId)
              }
            },
            icon = if (cachedPath != null) Icons.Filled.PlayArrow else Icons.Filled.PlayCircle,
            loading = streaming,
            modifier = Modifier.weight(1f),
          )
        } else {
          VaultButton(
            label = if (cachedPath != null) "Open" else "Download",
            onClick = {
              if (cachedPath != null) {
                openWithSystem(context, cachedPath, current.mimeType)
              } else {
                viewModel.download()
              }
            },
            icon = if (cachedPath != null) Icons.Filled.OpenInNew else Icons.Filled.CloudDownload,
            loading = busy,
            modifier = Modifier.weight(1f),
          )
        }
        VaultButton(
          label = "Save as",
          onClick = { exportLauncher.launch(current.originalFileName.ifBlank { "download" }) },
          icon = Icons.Filled.Download,
          accent = VaultColors.Slate,
          contentColor = VaultColors.TextPrimary,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(10.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        VaultButton(
          label = "Share",
          onClick = {
            if (cachedPath != null) {
              shareFile(context, cachedPath, current.mimeType)
            } else {
              viewModel.download()
            }
          },
          icon = Icons.Filled.Share,
          accent = VaultColors.Velvet,
          contentColor = VaultColors.TextSecondary,
          modifier = Modifier.weight(1f),
        )
        VaultButton(
          label = "Add tag",
          onClick = { showTagDialog = true },
          icon = Icons.Filled.Label,
          accent = VaultColors.Velvet,
          contentColor = VaultColors.TextSecondary,
          modifier = Modifier.weight(1f),
        )
      }

      if (message != null) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            message.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextSecondary,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = viewModel::resetMessage) { Text("Dismiss") }
        }
      }

      // ---- Tags ----
      Spacer(Modifier.height(22.dp))
      SectionLabel("Tags")
      Spacer(Modifier.height(8.dp))
      if (tags.isEmpty() && allTags.isEmpty()) {
        Text(
          "No tags yet — add one to build your own taxonomy.",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      } else {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val applied = tags.map { it.id }.toSet()
          allTags.forEach { tag ->
            VaultChip(
              label = "#${tag.name}",
              selected = applied.contains(tag.id),
              icon = Icons.Filled.Label,
              onClick = { viewModel.toggleTag(tag.id) },
            )
          }
        }
      }

      // ---- Folders ----
      if (folders.isNotEmpty()) {
        Spacer(Modifier.height(22.dp))
        SectionLabel("Folders")
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          folders.forEach { folder ->
            VaultChip(
              label = folder.name,
              selected = folderIds.contains(folder.id),
              icon = Icons.Filled.GridView,
              onClick = { viewModel.toggleFolder(folder.id) },
            )
          }
        }
      }

      // ---- Details ----
      Spacer(Modifier.height(22.dp))
      SectionLabel("Details")
      Spacer(Modifier.height(8.dp))
      VaultCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
          DetailRow("File name", current.originalFileName)
          DetailRow("MIME type", current.mimeType)
          DetailRow("Size", formatBytes(current.sizeBytes))
          DetailRow("Type", current.mediaType.label)
          current.width?.let { width ->
            current.height?.let { height -> DetailRow("Dimensions", "$width × $height") }
          }
          formatDuration(current.durationSeconds)?.let { DetailRow("Duration", it) }
          DetailRow("Saved", formatRelative(current.messageDate))
          DetailRow("Availability", current.availability.name.lowercase().replaceFirstChar { it.uppercase() })
          current.sha256?.let { DetailRow("SHA-256", it.take(16) + "…") }
        }
      }

      Spacer(Modifier.height(12.dp))
      VaultTextButton(
        label = "Open with another app",
        onClick = { cachedPath?.let { openWithSystem(context, it, current.mimeType) } },
        enabled = cachedPath != null,
        icon = Icons.Filled.OpenInNew,
      )

      Spacer(Modifier.height(40.dp))
    }
  }

  if (showTagDialog) {
    AlertDialog(
      onDismissRequest = { showTagDialog = false },
      title = { Text("Add a tag") },
      text = {
        Column {
          app.cloudvault.android.core.designsystem.component.VaultTextField(
            value = newTag,
            onValueChange = { newTag = it },
            label = "Tag name",
            placeholder = "reference",
          )
          if (allTags.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Existing tags", style = MaterialTheme.typography.labelSmall, color = VaultColors.TextMuted)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              allTags.forEach { tag ->
                VaultChip(
                  label = "#${tag.name}",
                  selected = tags.any { it.id == tag.id },
                  onClick = {
                    viewModel.toggleTag(tag.id)
                    showTagDialog = false
                  },
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (newTag.isNotBlank()) viewModel.createTag(newTag)
            newTag = ""
            showTagDialog = false
          },
          enabled = newTag.isNotBlank(),
        ) { Text("Add") }
      },
      dismissButton = { TextButton(onClick = { showTagDialog = false }) { Text("Close") } },
    )
  }

  if (showZipSlideshow && archiveImages.isNotEmpty()) {
    ZipImageSlideshow(
      images = archiveImages,
      intervalSeconds = slideshowIntervalSeconds,
      onDismiss = {
        showZipSlideshow = false
        viewModel.clearArchiveSlideshow()
      },
    )
  }
}

@Composable
private fun ZipImageSlideshow(
  images: List<String>,
  intervalSeconds: Long,
  onDismiss: () -> Unit,
) {
  var index by remember(images) { mutableIntStateOf(0) }
  var playing by remember(images) { mutableStateOf(true) }
  val safeIndex = index.coerceIn(0, images.lastIndex)

  LaunchedEffect(images, safeIndex, playing, intervalSeconds) {
    if (playing && images.size > 1) {
      delay(intervalSeconds.coerceIn(2L, 10L) * 1_000L)
      index = (safeIndex + 1) % images.size
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(26.dp))
        .background(VaultColors.Canvas)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("ZIP slideshow", style = MaterialTheme.typography.titleMedium, color = VaultColors.TextPrimary)
          Text(
            "Image ${safeIndex + 1} of ${images.size} · every ${intervalSeconds}s",
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
        }
        TextButton(onClick = onDismiss) { Text("Done") }
      }
      Spacer(Modifier.height(10.dp))
      Crossfade(targetState = images[safeIndex], label = "zipSlideshowImage") { imagePath ->
        AsyncImage(
          model = File(imagePath),
          contentDescription = "ZIP image ${safeIndex + 1}",
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black),
        )
      }
      Spacer(Modifier.height(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { index = (safeIndex - 1 + images.size) % images.size }) {
          Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous image", tint = VaultColors.TextPrimary)
        }
        IconButton(onClick = { playing = !playing }) {
          Icon(
            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (playing) "Pause slideshow" else "Play slideshow",
            tint = VaultColors.SignalBlue,
          )
        }
        IconButton(onClick = { index = (safeIndex + 1) % images.size }) {
          Icon(Icons.Filled.ChevronRight, contentDescription = "Next image", tint = VaultColors.TextPrimary)
        }
      }
    }
  }
}

@Composable
private fun SectionLabel(text: String) {
  Text(
    text.uppercase(),
    style = MaterialTheme.typography.labelSmall,
    color = VaultColors.TextMuted,
    fontWeight = FontWeight.SemiBold,
  )
}

@Composable
private fun DetailRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = Space.lg, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.bodySmall,
      color = VaultColors.TextMuted,
      modifier = Modifier.width(108.dp),
    )
    Text(
      value.ifBlank { "—" },
      style = MaterialTheme.typography.bodySmall,
      color = VaultColors.TextPrimary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
  }
}

/** Minimal, lifecycle-safe ExoPlayer surface for cached video/audio. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun VideoStage(path: String, isAudio: Boolean) {
  val context = LocalContext.current
  val player = remember(path) {
    ExoPlayer.Builder(context).build().apply {
      setMediaItem(MediaItem.fromUri(File(path).toUri()))
      prepare()
      playWhenReady = true
    }
  }
  DisposableEffect(player) {
    onDispose { player.release() }
  }
  AndroidView(
    modifier = Modifier.fillMaxSize(),
    factory = { viewContext ->
      PlayerView(viewContext).apply {
        this.player = player
        useController = true
        setShowSubtitleButton(false)
        if (isAudio) setShutterBackgroundColor(android.graphics.Color.BLACK)
      }
    },
    update = { view -> view.player = player },
  )
}
