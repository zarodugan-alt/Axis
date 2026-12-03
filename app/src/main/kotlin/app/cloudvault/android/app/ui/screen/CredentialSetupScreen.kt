package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun CredentialSetupScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onCredentialsSaved: () -> Unit,
) {
  var apiId by remember { mutableStateOf("") }
  var apiHash by remember { mutableStateOf("") }
  var showHash by remember { mutableStateOf(false) }
  val isValid = apiId.filter { it.isDigit() }.toLongOrNull()?.let { it in 1L..2_147_483_647L } == true && apiHash.isNotBlank()

  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    // Neon header
    Box(
      modifier = Modifier
        .size(64.dp)
        .background(
          ColorPalette.NeonCyan,
          shape = RoundedCornerShape(16.dp),
        ),
        contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = androidx.compose.material.icons.Icons.Default.Api,
        contentDescription = null,
        tint = Color.Black,
        modifier = Modifier.size(32.dp),
      )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = "API Credentials",
      style = MaterialTheme.typography.displayMedium,
      color = ColorPalette.TextPrimary,
      fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Enter your Telegram API ID and API hash. Credentials are encrypted at rest with Android Keystore — never sent to any server.",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(32.dp))

    NeonCard(modifier = Modifier.fillMaxWidth(0.85f)) {
      Column(modifier = Modifier.padding(24.dp)) {
        NeonTextField(
          value = apiId,
          onValueChange = { apiId = it },
          label = "API ID",
          placeholder = "123456",
          modifier = Modifier.fillMaxWidth(),
          keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = androidx.compose.foundation.text.KeyboardType.Number
          ),
        )
        Spacer(modifier = Modifier.height(20.dp))

        NeonTextField(
          value = apiHash,
          onValueChange = { apiHash = it },
          label = "API Hash",
          placeholder = "abcdef0123456789abcdef0123456789",
          modifier = Modifier.fillMaxWidth(),
          visualTransformation = if (showHash) null else androidx.compose.foundation.text.VisualTransformation.Password(),
          trailingIcon = {
            IconButton(onClick = { showHash = !showHash }) {
              Icon(
                imageVector = if (showHash)
                  androidx.compose.material.icons.Icons.Default.Visibility
                else
                  androidx.compose.material.icons.Icons.Default.VisibilityOff,
                contentDescription = if (showHash) "Hide hash" else "Show hash",
                tint = ColorPalette.TextSecondary,
              )
            }
          },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = apiHash.maskedHash(),
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextMuted,
        )
        Spacer(modifier = Modifier.height(20.dp))
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Row(
      modifier = Modifier.fillMaxWidth(0.85f),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      NeonButton(
        onClick = { apiId = ""; apiHash = "" },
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
        onClick = {
          onCredentialsSaved()
        },
        enabled = isValid,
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

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = "Get credentials at my.telegram.org",
      style = MaterialTheme.typography.bodySmall,
      color = ColorPalette.TextMuted,
    )
  }
}

private fun String.maskedHash(): String {
  val hash = trim()
  return if (hash.length <= 4) "****" else "****${hash.substring(hash.length - 4)}"
}
