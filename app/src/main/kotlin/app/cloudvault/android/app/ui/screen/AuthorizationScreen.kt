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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonTextField
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@Composable
fun AuthorizationScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onAuthReady: () -> Unit = {},
) {
  var phoneNumber by remember { mutableStateOf("") }
  var code by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var step by remember { mutableStateOf(AuthStep.Phone) }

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
        imageVector = Icons.AutoMirrored.Filled.Login,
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
      fontWeight = FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = when (step) {
        AuthStep.Phone -> "Enter your phone number. Telegram will send a login code to this number."
        AuthStep.Code -> "Enter the code sent to your phone number."
        AuthStep.Password -> "Enter your Telegram cloud password (two-step verification)."
      },
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(32.dp))

    NeonCard(modifier = Modifier.fillMaxWidth(0.85f)) {
      Column(modifier = Modifier.padding(24.dp)) {
        when (step) {
          AuthStep.Phone -> NeonTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = "Phone Number",
            placeholder = "+1 555-000-0000",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          )
          AuthStep.Code -> NeonTextField(
            value = code,
            onValueChange = { code = it },
            label = "Login Code",
            placeholder = "12345",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          )
          AuthStep.Password -> NeonTextField(
            value = password,
            onValueChange = { password = it },
            label = "Cloud Password",
            placeholder = "••••••••",
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                  imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                  contentDescription = null,
                  tint = ColorPalette.TextSecondary,
                )
              }
            },
          )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonButton(
            onClick = {
              step = when (step) {
                AuthStep.Password -> AuthStep.Code
                AuthStep.Code -> AuthStep.Phone
                AuthStep.Phone -> AuthStep.Phone
              }
            },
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
            onClick = {
              when (step) {
                AuthStep.Phone -> step = AuthStep.Code
                AuthStep.Code -> step = AuthStep.Password
                AuthStep.Password -> {
                  onAuthReady()
                  onNavigateTo(NavDestination.Home)
                }
              }
            },
            enabled = isValid(step, phoneNumber, code, password),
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

private fun isValid(step: AuthStep, phone: String, code: String, password: String): Boolean =
  when (step) {
    AuthStep.Phone -> phone.isNotBlank()
    AuthStep.Code -> code.isNotBlank()
    AuthStep.Password -> password.isNotBlank()
  }

private enum class AuthStep {
  Phone, Code, Password
}
