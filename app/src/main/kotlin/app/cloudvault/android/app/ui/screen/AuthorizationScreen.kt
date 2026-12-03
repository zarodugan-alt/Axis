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
fun AuthorizationScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onAuthorized: () -> Unit,
) {
  var phoneNumber by remember { mutableStateOf("") }
  var code by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  val step by remember { mutableStateOf(AuthStep.Phone) }

  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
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
        imageVector = androidx.compose.material.icons.Icons.Default.Login,
        contentDescription = null,
        tint = Color.Black,
        modifier = Modifier.size(32.dp),
      )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = when (step) {
        AuthStep.Phone -> "Sign In to Telegram"
        AuthStep.Code -> "Enter Login Code"
        AuthStep.Password -> "Enter 2FA Password"
      },
      style = MaterialTheme.typography.displayMedium,
      color = ColorPalette.TextPrimary,
      fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = when (step) {
        AuthStep.Phone -> "Enter your phone number. Telegram will send a login code to this number.",
        AuthStep.Code -> "Enter the code sent to your phone number.",
        AuthStep.Password -> "Enter your Telegram cloud password (two-step verification).",
      },
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(32.dp))

    NeonCard(modifier = Modifier.fillMaxWidth(0.85f)) {
      Column(modifier = Modifier.padding(24.dp)) {
        when (step) {
          AuthStep.Phone -> phoneField()
          AuthStep.Code -> codeField()
          AuthStep.Password -> passwordField()
        }
        Spacer(modifier = Modifier.height(20.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonButton(
            onClick = { /* back via ViewModel */ },
            enabled = step != AuthStep.Phone,
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Back",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.TextMuted,
          )
          NeonFilledButton(
            onClick = { /* submit via ViewModel */ },
            enabled = isValid(step),
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = when (step) {
                  AuthStep.Phone -> "Send Code"
                  AuthStep.Code -> "Verify Code"
                  AuthStep.Password -> "Sign In"
                },
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    if (step == AuthStep.Code || step == AuthStep.Password) {
      NeonButton(
        onClick = { onNavigateTo(NavDestination.Bootstrap) },
        modifier = Modifier.width(200.dp),
        label = {
          Text(
            text = "Cancel",
            style = MaterialTheme.typography.labelMedium,
          )
        },
        accent = ColorPalette.TextMuted,
      )
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

private fun phoneField() = NeonTextField(
  value = "",
  onValueChange = {},
  label = "Phone Number",
  placeholder = "+1 555-000-0000",
  modifier = Modifier.fillMaxWidth(),
  keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
    keyboardType = androidx.compose.foundation.text.KeyboardType.Phone
  ),
)

private fun codeField() = NeonTextField(
  value = "",
  onValueChange = {},
  label = "Login Code",
  placeholder = "12345",
  modifier = Modifier.fillMaxWidth(),
  keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
    keyboardType = androidx.compose.foundation.text.KeyboardType.Number
  ),
)

private fun passwordField() = NeonTextField(
  value = "",
  onValueChange = {},
  label = "Cloud Password",
  placeholder = "••••••••",
  modifier = Modifier.fillMaxWidth(),
  visualTransformation = androidx.compose.foundation.text.VisualTransformation.Password(),
  trailingIcon = {
    IconButton(onClick = {}) {
      Icon(
        imageVector = androidx.compose.material.icons.Icons.Default.VisibilityOff,
        contentDescription = null,
        tint = ColorPalette.TextSecondary,
      )
    }
  },
)

private fun isValid(step: AuthStep): Boolean = true // placeholder; replaced by ViewModel validation

private enum class AuthStep {
  Phone, Code, Password
}
