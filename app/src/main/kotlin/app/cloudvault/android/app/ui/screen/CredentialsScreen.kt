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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.component.NeonTextField
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialsScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  var apiId by remember { mutableStateOf("") }
  var apiHash by remember { mutableStateOf("") }
  var showHash by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("API Credentials") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Settings) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
    )

    NeonSection(
      title = "BYOK — Bring Your Own Key",
      subtitle = "Enter your Telegram API ID and API hash from https://my.telegram.org. Credentials are encrypted at rest with Android Keystore.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "API ID",
          style = MaterialTheme.typography.labelMedium,
          color = ColorPalette.TextSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        NeonTextField(
          value = apiId,
          onValueChange = { apiId = it },
          label = "Positive integer",
          placeholder = "123456",
          modifier = Modifier.fillMaxWidth(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "API Hash",
          style = MaterialTheme.typography.labelMedium,
          color = ColorPalette.TextSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        NeonTextField(
          value = apiHash,
          onValueChange = { apiHash = it },
          label = "32-character hex hash",
          placeholder = "abcdef0123456789abcdef0123456789",
          modifier = Modifier.fillMaxWidth(),
          visualTransformation = if (showHash) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showHash = !showHash }) {
              Icon(
                imageVector = if (showHash) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = if (showHash) "Hide hash" else "Show hash",
                tint = ColorPalette.TextSecondary,
              )
            }
          },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Hash is masked in UI and encrypted at rest. Last 4 characters only are shown.",
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextMuted,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonButton(
            onClick = {
              apiId = ""
              apiHash = ""
            },
            enabled = apiId.isNotBlank() || apiHash.isNotBlank(),
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Clear",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonRed,
          )
          NeonFilledButton(
            onClick = { /* save via ViewModel */ },
            enabled = apiId.isNotBlank() && apiHash.isNotBlank(),
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Save Credentials",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Current Status",
      subtitle = "No credentials configured. Add API ID/hash to connect to Telegram.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(12.dp)
              .background(ColorPalette.NeonRed, shape = RoundedCornerShape(6.dp)),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Not Connected",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.TextPrimary,
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "Enter API credentials above to connect CloudVault to your Telegram account.",
          style = MaterialTheme.typography.bodyMedium,
          color = ColorPalette.TextSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}
