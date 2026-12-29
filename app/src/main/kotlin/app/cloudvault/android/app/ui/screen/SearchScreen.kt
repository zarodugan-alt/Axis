package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.components.FileRow
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.SearchViewModel
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.MediaType

/** Instant search over the encrypted index: filenames, captions, types. */
@Composable
fun SearchScreen(
  onOpenItem: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SearchViewModel = hiltViewModel(),
) {
  var text by remember { mutableStateOf(viewModel.query.value) }
  val results by viewModel.results.collectAsState()
  val titles by viewModel.sourceTitles.collectAsState()
  var type by remember { mutableStateOf<MediaType?>(null) }
  val focusRequester = remember { FocusRequester() }
  val keyboard = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) { focusRequester.requestFocus() }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = VaultColors.TextPrimary)
      }
      Row(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(50))
          .background(VaultColors.Velvet)
          .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextField(
          value = text,
          onValueChange = {
            text = it
            viewModel.onQueryChange(it)
          },
          placeholder = { Text("Search files, captions, channels") },
          modifier = Modifier
            .weight(1f)
            .focusRequester(focusRequester),
          singleLine = true,
          leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = VaultColors.TextMuted)
          },
          trailingIcon = {
            if (text.isNotEmpty()) {
              IconButton(onClick = {
                text = ""
                viewModel.onQueryChange("")
              }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = VaultColors.TextMuted)
              }
            }
          },
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
          shape = RoundedCornerShape(50),
          colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = VaultColors.TextPrimary,
            unfocusedTextColor = VaultColors.TextPrimary,
            cursorColor = VaultColors.SignalBlue,
          ),
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = Space.gutter),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf(
        null to "All",
        MediaType.VIDEO to "Video",
        MediaType.PHOTO to "Photos",
        MediaType.DOCUMENT to "Docs",
        MediaType.AUDIO to "Audio",
      ).forEach { (mediaType, label) ->
        VaultChip(
          label = label,
          selected = type == mediaType,
          onClick = {
            type = mediaType
            viewModel.onTypeChange(mediaType)
          },
        )
      }
    }

    Spacer(Modifier.height(12.dp))

    val listState = rememberLazyListState()
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 130.dp),
    ) {
      item(key = "count") {
        Text(
          if (text.isBlank()) "Start typing to search" else "${results.size} results",
          style = MaterialTheme.typography.labelSmall,
          color = VaultColors.TextMuted,
          modifier = Modifier.padding(horizontal = Space.gutter, vertical = 6.dp),
        )
      }
      if (results.isEmpty() && text.isNotBlank()) {
        item(key = "empty") {
          VaultEmptyState(
            icon = Icons.Filled.SearchOff,
            title = "No matches",
            subtitle = "Try a shorter phrase, or search by file extension like pdf or mp4.",
          )
        }
      }
      items(results, key = { it.id }) { item ->
        FileRow(
          item = item,
          onClick = {
            keyboard?.hide()
            onOpenItem(item.id)
          },
          subtitle = listOfNotNull(
            titles[item.sourceId],
            formatRelative(item.messageDate).takeIf { it.isNotBlank() },
          ).joinToString(" · "),
        )
      }
    }
  }
}
