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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.common.rememberLinkOpener
import app.cloudvault.android.app.viewmodel.AuthViewModel
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultBanner
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/**
 * BYOK credential entry. Saves to the Keystore-encrypted store and immediately
 * begins TDLib authorization — no fake progress, no local-only "step" state.
 */
@Composable
fun CredentialSetupScreen(
  onBack: () -> Unit,
  onCredentialsSaved: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: AuthViewModel = hiltViewModel(),
) {
  var apiId by remember { mutableStateOf("") }
  var apiHash by remember { mutableStateOf("") }
  var revealHash by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  val busy by viewModel.busy.collectAsState()
  val maskedHash by viewModel.maskedHash.collectAsState()
  val openLink = rememberLinkOpener()

  val canSave = apiId.trim().toLongOrNull() != null && apiHash.trim().isNotEmpty() && !busy

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .verticalScroll(rememberScrollState())
      .imePadding()
      .padding(horizontal = Space.gutter),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = VaultColors.TextPrimary)
      }
      Spacer(Modifier.weight(1f))
      VaultBadge(text = "Encrypted", color = VaultColors.Mint)
    }

    Spacer(Modifier.height(8.dp))
    Box(
      modifier = Modifier
        .size(58.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(VaultColors.SignalBlue, VaultColors.Violet))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
    }
    Spacer(Modifier.height(18.dp))
    Text(
      "Connect Telegram",
      style = MaterialTheme.typography.headlineMedium,
      color = VaultColors.TextPrimary,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      "CloudVault stores your media in channels you control. Register an app at my.telegram.org to get your API ID and hash.",
      style = MaterialTheme.typography.bodyMedium,
      color = VaultColors.TextSecondary,
    )
    Spacer(Modifier.height(10.dp))
    TextButton(onClick = { openLink("https://my.telegram.org/apps") }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
      Text("Open my.telegram.org/apps", color = VaultColors.SignalBlue, style = MaterialTheme.typography.labelLarge)
    }

    Spacer(Modifier.height(18.dp))

    VaultTextField(
      value = apiId,
      onValueChange = { apiId = it.filter { ch -> ch.isDigit() }.take(10) },
      label = "API ID",
      placeholder = "1234567",
      modifier = Modifier.testTag("apiIdField"),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    )
    Spacer(Modifier.height(12.dp))
    VaultTextField(
      value = apiHash,
      onValueChange = { apiHash = it.trim() },
      label = "API Hash",
      placeholder = "Paste the full API hash from my.telegram.org",
      modifier = Modifier.testTag("apiHashField"),
      visualTransformation = if (revealHash) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
      trailingIcon = {
        IconButton(onClick = { revealHash = !revealHash }) {
          Icon(
            if (revealHash) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (revealHash) "Hide hash" else "Show hash",
            tint = VaultColors.TextMuted,
          )
        }
      },
    )
    Spacer(Modifier.height(4.dp))
    Text(
      "Use the complete hash for this API ID (at least 16 characters).",
      style = MaterialTheme.typography.labelSmall,
      color = VaultColors.TextMuted,
    )

    if (error != null) {
      Spacer(Modifier.height(12.dp))
      VaultBanner(message = error.orEmpty(), onDismiss = { error = null })
    }

    Spacer(Modifier.height(18.dp))
    VaultButton(
      label = "Save Credentials",
      onClick = {
        viewModel.onCredentialsEntered(apiId, apiHash) { failure ->
          if (failure == null) {
            onCredentialsSaved()
          } else {
            error = failure
          }
        }
      },
      enabled = canSave,
      loading = busy,
      modifier = Modifier.fillMaxWidth().testTag("saveCredentialsButton"),
    )

    if (maskedHash != null) {
      Spacer(Modifier.height(10.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = VaultColors.Mint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
          "Stored credentials: $maskedHash",
          style = MaterialTheme.typography.labelSmall,
          color = VaultColors.TextMuted,
        )
      }
    }

    Spacer(Modifier.height(20.dp))
    VaultCard(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = VaultColors.Mint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
          "Your API hash is encrypted with a hardware-backed Android Keystore key. It never leaves this device and is never written to logs or backups.",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextSecondary,
        )
      }
    }
    Spacer(Modifier.height(40.dp))
  }
}
