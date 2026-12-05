package app.cloudvault.android.app.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.AuthViewModel
import app.cloudvault.android.core.designsystem.component.VaultBanner
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.component.VaultTextButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthorizationState

/**
 * Real login flow driven entirely by TDLib states: phone → code → 2FA password →
 * email verification → registration → ready. No local step simulation.
 */
@Composable
fun AuthorizationScreen(
  onAuthenticated: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: AuthViewModel = hiltViewModel(),
) {
  val state by viewModel.authorizationState.collectAsState()
  val error by viewModel.error.collectAsState()
  val busy by viewModel.busy.collectAsState()

  LaunchedEffect(state) {
    if (state is AuthorizationState.Ready) onAuthenticated()
  }

  BackHandler(enabled = true) { onBack() }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .verticalScroll(rememberScrollState())
      .imePadding()
      .padding(horizontal = Space.gutter),
  ) {
    Spacer(Modifier.height(40.dp))
    Box(
      modifier = Modifier
        .size(60.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(VaultColors.SignalBlue, VaultColors.Violet))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
    Spacer(Modifier.height(18.dp))

    when (val current = state) {
      is AuthorizationState.MissingApiCredentials -> {
        AuthHeading(
          title = "Credentials needed",
          body = "Add your Telegram API ID and hash to continue. You can also keep using the local vault.",
        )
        Spacer(Modifier.height(18.dp))
        VaultButton(label = "Add credentials", onClick = onBack, modifier = Modifier.fillMaxWidth())
      }

      is AuthorizationState.Initializing -> AuthLoading("Starting Telegram engine…")
      AuthorizationState.WaitingForOtherDeviceConfirmation -> {
        AuthHeading(
          title = "Confirm on your phone",
          body = "Open Telegram on another device and approve this login from the Active Sessions screen.",
        )
        Spacer(Modifier.height(20.dp))
        AuthLoading("Waiting for confirmation…")
      }

      is AuthorizationState.WaitingForPhoneNumber -> {
        AuthHeading(
          title = "Enter your phone number",
          body = "We'll send a login code to your Telegram account. Include your country code.",
        )
        var phone by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = phone,
          onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(18) },
          label = "Phone number",
          placeholder = "+1 555 0100",
          leadingIcon = { Icon(Icons.Filled.PhoneIphone, contentDescription = null) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Send code",
          onClick = { viewModel.onSubmitPhone(phone) },
          enabled = phone.count { it.isDigit() } >= 6 && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      is AuthorizationState.WaitingForCode -> {
        AuthHeading(
          title = "Enter the login code",
          body = "We sent a code to ${current.phoneNumber.ifBlank { "your Telegram app" }}.",
          icon = Icons.Filled.Sms,
        )
        var code by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = code,
          onValueChange = { code = it.filter(Char::isDigit).take(6) },
          label = "Code",
          placeholder = "12345",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Verify code",
          onClick = { viewModel.onSubmitCode(code) },
          enabled = code.length >= 4 && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
        VaultTextButton(label = "Use a different number", onClick = { viewModel.onRetry() })
      }

      is AuthorizationState.WaitingForPassword -> {
        AuthHeading(
          title = "Two-step verification",
          body = current.hint?.takeIf { it.isNotBlank() }?.let { "Hint: $it" }
            ?: "Enter your Telegram cloud password.",
          icon = Icons.Filled.Lock,
        )
        var password by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = password,
          onValueChange = { password = it },
          label = "Cloud password",
          visualTransformation = PasswordVisualTransformation(),
          leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Unlock",
          onClick = { viewModel.onSubmitPassword(password) },
          enabled = password.isNotBlank() && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      is AuthorizationState.WaitingForRegistration -> {
        AuthHeading(
          title = "Create your profile",
          body = "Telegram needs a name for this account.",
        )
        var first by rememberSaveable { mutableStateOf("") }
        var last by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(value = first, onValueChange = { first = it }, label = "First name")
        Spacer(Modifier.height(10.dp))
        VaultTextField(value = last, onValueChange = { last = it }, label = "Last name (optional)")
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Continue",
          onClick = { viewModel.onRegister(first, last) },
          enabled = first.isNotBlank() && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      is AuthorizationState.WaitingForEmailAddress -> {
        AuthHeading(
          title = "Add a recovery email",
          body = "Telegram asked for a login email address for this account.",
          icon = Icons.Filled.MarkEmailRead,
        )
        var email by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = email,
          onValueChange = { email = it.trim() },
          label = "Email address",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Continue",
          onClick = { viewModel.onSubmitEmail(email) },
          enabled = email.contains("@") && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      is AuthorizationState.WaitingForEmailCode -> {
        AuthHeading(
          title = "Check your inbox",
          body = "Enter the code we sent to ${current.emailAddress.ifBlank { "your email" }}.",
          icon = Icons.Filled.MarkEmailRead,
        )
        var code by rememberSaveable { mutableStateOf("") }
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = code,
          onValueChange = { code = it.filter(Char::isDigit).take(8) },
          label = "Email code",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Verify",
          onClick = { viewModel.onSubmitEmailCode(code) },
          enabled = code.length >= 4 && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      is AuthorizationState.Ready -> AuthLoading("Signed in — opening your vault…")

      AuthorizationState.LoggingOut, AuthorizationState.Closing, AuthorizationState.Closed -> {
        AuthHeading(title = "Session closed", body = "Sign in again to sync your channels.")
        Spacer(Modifier.height(18.dp))
        VaultButton(label = "Sign in", onClick = viewModel::onRetry, modifier = Modifier.fillMaxWidth())
      }

      is AuthorizationState.RecoverableError -> {
        AuthHeading(title = "Something went wrong", body = current.message)
        Spacer(Modifier.height(18.dp))
        VaultButton(label = "Try again", onClick = viewModel::onRetry, modifier = Modifier.fillMaxWidth())
      }

      is AuthorizationState.FatalLocalDataError -> {
        AuthHeading(title = "Local data problem", body = current.message)
        Spacer(Modifier.height(18.dp))
        VaultButton(label = "Retry", onClick = viewModel::onRetry, modifier = Modifier.fillMaxWidth())
      }
    }

    error?.let {
      Spacer(Modifier.height(14.dp))
      VaultBanner(message = it, onDismiss = viewModel::clearError)
    }

    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Filled.Lock,
        contentDescription = null,
        tint = VaultColors.TextMuted,
        modifier = Modifier.size(13.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        "Your login codes and password are never stored.",
        style = MaterialTheme.typography.labelSmall,
        color = VaultColors.TextMuted,
      )
    }
    Spacer(Modifier.height(10.dp))
    TextButton(onClick = onBack) {
      Text("Back to local vault", color = VaultColors.SignalBlue, style = MaterialTheme.typography.labelLarge)
    }
    Spacer(Modifier.height(40.dp))
  }
}

@Composable
private fun AuthHeading(title: String, body: String, icon: ImageVector? = null) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = VaultColors.SignalBlue, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(title, style = MaterialTheme.typography.headlineSmall, color = VaultColors.TextPrimary)
  }
  Spacer(Modifier.height(8.dp))
  Text(
    body,
    style = MaterialTheme.typography.bodyMedium,
    color = VaultColors.TextSecondary,
    textAlign = TextAlign.Start,
  )
}

@Composable
private fun AuthLoading(label: String) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    CircularProgressIndicator(color = VaultColors.SignalBlue, strokeWidth = 2.5.dp)
    Spacer(Modifier.height(14.dp))
    Text(label, style = MaterialTheme.typography.bodySmall, color = VaultColors.TextMuted)
  }
}
