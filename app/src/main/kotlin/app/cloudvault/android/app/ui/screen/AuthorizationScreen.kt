package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun AuthorizationScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onAuthReady: () -> Unit,
) {
  var phoneNumber by remember { mutableStateOf("") }
  var code by remember { mutableStateOf("") }

  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text("Telegram Authorization", style = MaterialTheme.typography.titleLarge)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Log in to your Telegram account. The code is sent by Telegram, " +
        "not by CloudVault. Codes and passwords are kept in memory only.",
      style = MaterialTheme.typography.bodyMedium,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
      value = phoneNumber,
      onValueChange = { phoneNumber = it },
      label = { Text("Phone number (international format)") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(0.8f),
      keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
        keyboardType = androidx.compose.foundation.text.KeyboardType.Phone
      ),
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = code,
      onValueChange = { code = it },
      label = { Text("Login code") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(0.8f),
      keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
        keyboardType = androidx.compose.foundation.text.KeyboardType.Number
      ),
    )
    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = { onAuthReady() },
      enabled = phoneNumber.isNotBlank() && code.isNotBlank(),
      modifier = Modifier.fillMaxWidth(0.8f),
    ) {
      Text("Sign In")
    }
    Spacer(modifier = Modifier.height(12.dp))
    TextButton(onClick = { onNavigateTo(NavDestination.Bootstrap) }) {
      Text("Back")
    }
  }
}
