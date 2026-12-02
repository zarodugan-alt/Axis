package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun CredentialSetupScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onCredentialsSaved: () -> Unit,
) {
  var apiId by remember { mutableStateOf("") }
  var apiHash by remember { mutableStateOf("") }
  var saveOnDevice by remember { mutableStateOf(true) }

  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text("Telegram API Credentials", style = MaterialTheme.typography.titleLarge)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Enter your API ID and API hash from https://my.telegram.org. " +
        "Credentials are encrypted at rest and never sent to any server.",
      style = MaterialTheme.typography.bodyMedium,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
      value = apiId,
      onValueChange = { apiId = it },
      label = { Text("API ID") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(0.8f),
      trailingIcon = {
        Text(apiId.filter { it.isDigit() }, style = MaterialTheme.typography.bodySmall)
      },
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = apiHash,
      onValueChange = { apiHash = it },
      label = { Text("API Hash") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(0.8f),
      visualTransformation = androidx.compose.foundation.text.VisualTransformation.Password(),
    )
    Spacer(modifier = Modifier.height(16.dp))

    Checkbox(
      checked = saveOnDevice,
      onCheckedChange = { saveOnDevice = it },
      label = { Text("Save on this device (encrypted)") },
    )
    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = {
        // local validation then save; real impl calls ViewModel
        onCredentialsSaved()
      },
      enabled = apiId.isNotBlank() && apiHash.isNotBlank(),
      modifier = Modifier.fillMaxWidth(0.8f),
    ) {
      Text("Save Credentials")
    }
  }
}
