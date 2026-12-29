package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.component.VaultBanner
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.component.VaultTextButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/** Sheet modes so callers can open directly on the tab the user tapped. */
const val MODE_CREATE: Int = 0
const val MODE_CONNECT: Int = 1

/** Bottom sheet for creating a private storage channel or connecting an existing one. */
@Composable
fun CreateChannelSheet(
  onDismiss: () -> Unit,
  onCreate: (title: String, description: String?, done: (String?) -> Unit) -> Unit,
  onConnect: (identifier: String, done: (String?) -> Unit) -> Unit,
  initialMode: Int = MODE_CREATE,
) {
  // Seeded from the button the user actually tapped so the sheet opens on the right tab.
  var mode by remember(initialMode) { mutableStateOf(initialMode) }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var identifier by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }
  var busy by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.6f)),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(0.dp),
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
        .background(VaultColors.Velvet)
        .imePadding()
        .padding(horizontal = Space.xl, vertical = Space.lg),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(VaultColors.SignalBlue, VaultColors.Violet))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            if (mode == MODE_CREATE) Icons.Filled.Add else Icons.Filled.Link,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(Modifier.width(10.dp))
        Text(
          if (mode == MODE_CREATE) "New storage channel" else "Connect a channel",
          style = MaterialTheme.typography.titleMedium,
          color = VaultColors.TextPrimary,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = VaultColors.TextMuted)
        }
      }

      Spacer(Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        VaultChip(label = "Create", selected = mode == MODE_CREATE, onClick = { mode = MODE_CREATE })
        VaultChip(label = "Connect existing", selected = mode == MODE_CONNECT, onClick = { mode = MODE_CONNECT })
      }
      Spacer(Modifier.height(16.dp))

      if (mode == MODE_CREATE) {
        VaultTextField(
          value = title,
          onValueChange = { title = it },
          label = "Channel name",
          placeholder = "My Media Vault",
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )
        Spacer(Modifier.height(10.dp))
        VaultTextField(
          value = description,
          onValueChange = { description = it },
          label = "Description (optional)",
          singleLine = false,
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Create private channel",
          onClick = {
            busy = true
            error = null
            onCreate(title, description.takeIf { it.isNotBlank() }) { failure ->
              busy = false
              if (failure == null) onDismiss() else error = failure
            }
          },
          enabled = title.isNotBlank() && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
          "Creates a private broadcast channel owned by your Telegram account. Only CloudVault uploads there.",
          style = MaterialTheme.typography.labelSmall,
          color = VaultColors.TextMuted,
        )
      } else {
        VaultTextField(
          value = identifier,
          onValueChange = { identifier = it },
          label = "Channel username or invite link",
          placeholder = "@channel or https://t.me/+invite",
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Connect & index",
          onClick = {
            busy = true
            error = null
            onConnect(identifier) { failure ->
              busy = false
              if (failure == null) onDismiss() else error = failure
            }
          },
          enabled = identifier.isNotBlank() && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
          "Public channels and invite links are read-only sources. CloudVault indexes their documents, photos, videos and audio.",
          style = MaterialTheme.typography.labelSmall,
          color = VaultColors.TextMuted,
        )
      }

      error?.let {
        Spacer(Modifier.height(12.dp))
        VaultBanner(message = it, onDismiss = { error = null })
      }

      Spacer(Modifier.height(10.dp))
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = VaultColors.TextMuted)
      }
    }
  }
}
