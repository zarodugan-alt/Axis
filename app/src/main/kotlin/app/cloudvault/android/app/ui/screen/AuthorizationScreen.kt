package app.cloudvault.android.app.ui.screen

import android.app.Activity
import android.view.WindowManager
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
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.common.TelegramLoginQrCode
import app.cloudvault.android.app.viewmodel.AuthViewModel
import app.cloudvault.android.core.designsystem.component.VaultBanner
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthenticationCodeDeliveryMethod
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
          body = "Add your Telegram API ID and hash to browse channels, organize files, and upload to your account.",
        )
        Spacer(Modifier.height(18.dp))
        VaultButton(label = "Add credentials", onClick = onBack, modifier = Modifier.fillMaxWidth())
      }

      is AuthorizationState.Initializing -> AuthLoading("Starting Telegram engine…")
      is AuthorizationState.WaitingForOtherDeviceConfirmation -> {
        val activity = LocalContext.current as? Activity
        DisposableEffect(activity?.window) {
          val window = activity?.window
          val wasSecure = window?.attributes?.flags
            ?.and(WindowManager.LayoutParams.FLAG_SECURE)
            ?.let { it != 0 } == true
          window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
          onDispose {
            if (!wasSecure) window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
          }
        }
        AuthHeading(
          title = "Sign in with your Telegram account",
          body = "On a device already signed in to Telegram, open Settings → Devices → Link Desktop Device, then scan this QR code. No SMS is needed.",
          icon = Icons.Filled.QrCode2,
        )
        Spacer(Modifier.height(20.dp))
        TelegramLoginQrCode(link = current.link, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(16.dp))
        AuthLoading("Waiting for Telegram approval…")
        TextButton(
          onClick = viewModel::onCancelQrCode,
          enabled = !busy,
          modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
          Text("Use phone number instead", color = VaultColors.SignalBlue)
        }
      }

      is AuthorizationState.WaitingForPhoneNumber -> {
        AuthHeading(
          title = "Enter your phone number",
          body = "Use the full international number with + and the country calling code (for example, +44 20 1234 5678). Telegram may deliver the login code inside Telegram on another signed-in device instead of by SMS.",
        )
        var phone by rememberSaveable { mutableStateOf("") }
        val phoneDigitCount = phone.count(Char::isDigit)
        val phoneIsInternational = phone.startsWith("+") && phoneDigitCount in 8..15
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = phone,
          onValueChange = {
            phone = it.filterIndexed { index, ch -> ch.isDigit() || (ch == '+' && index == 0) }.take(16)
          },
          label = "Phone number",
          placeholder = "+44 20 1234 5678",
          leadingIcon = { Icon(Icons.Filled.PhoneIphone, contentDescription = null) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        )
        if (phone.isNotBlank() && !phoneIsInternational) {
          Spacer(Modifier.height(6.dp))
          Text(
            "Include +, country calling code, and 8–15 digits.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Send code",
          onClick = { viewModel.onSubmitPhone(phone) },
          enabled = phoneIsInternational && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
          onClick = viewModel::onRequestQrCode,
          enabled = !busy,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Sign in with Telegram QR code", color = VaultColors.SignalBlue)
        }
      }

      is AuthorizationState.WaitingForCode -> {
        AuthHeading(
          title = "Enter the login code",
          body = current.deliveryMethod.instructions(current.phoneNumber, current.codeHint),
          icon = Icons.Filled.Sms,
        )
        var code by rememberSaveable { mutableStateOf("") }
        var secondsLeft by remember(current.timeout) {
          mutableIntStateOf((current.timeout ?: 0L).coerceIn(0L, 3600L).toInt())
        }
        LaunchedEffect(current.timeout) {
          while (secondsLeft > 0) {
            kotlinx.coroutines.delay(1_000)
            secondsLeft -= 1
          }
        }
        val numericCode = current.deliveryMethod !in setOf(
          AuthenticationCodeDeliveryMethod.SMS_WORD,
          AuthenticationCodeDeliveryMethod.SMS_PHRASE,
        )
        Spacer(Modifier.height(18.dp))
        VaultTextField(
          value = code,
          onValueChange = {
            code = if (numericCode) it.filter(Char::isDigit).take(current.codeLength ?: 10) else it.take(64)
          },
          label = "Code",
          placeholder = current.codeHint ?: if (numericCode) "12345" else "Enter the word or phrase",
          keyboardOptions = KeyboardOptions(
            keyboardType = if (numericCode) KeyboardType.NumberPassword else KeyboardType.Text,
            imeAction = ImeAction.Done,
          ),
        )
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Verify code",
          onClick = { viewModel.onSubmitCode(code) },
          enabled = (if (numericCode) code.length >= (current.codeLength ?: 4) else code.isNotBlank()) && !busy,
          loading = busy,
          modifier = Modifier.fillMaxWidth(),
        )
        current.nextDeliveryMethod?.let { nextMethod ->
          val resendLabel = if (secondsLeft > 0) {
            "Request ${nextMethod.shortName} in ${secondsLeft}s"
          } else {
            "Request code by ${nextMethod.shortName}"
          }
          TextButton(
            onClick = viewModel::onResendCode,
            enabled = secondsLeft == 0 && !busy,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(resendLabel, color = VaultColors.SignalBlue)
          }
        }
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

      is AuthorizationState.Ready -> AuthLoading("Signed in — opening your files…")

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
      Text("Back to files", color = VaultColors.SignalBlue, style = MaterialTheme.typography.labelLarge)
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

private val AuthenticationCodeDeliveryMethod.shortName: String
  get() = when (this) {
    AuthenticationCodeDeliveryMethod.TELEGRAM_MESSAGE -> "Telegram"
    AuthenticationCodeDeliveryMethod.SMS -> "SMS"
    AuthenticationCodeDeliveryMethod.SMS_WORD -> "SMS word"
    AuthenticationCodeDeliveryMethod.SMS_PHRASE -> "SMS phrase"
    AuthenticationCodeDeliveryMethod.PHONE_CALL -> "phone call"
    AuthenticationCodeDeliveryMethod.FLASH_CALL -> "flash call"
    AuthenticationCodeDeliveryMethod.MISSED_CALL -> "missed call"
    AuthenticationCodeDeliveryMethod.FRAGMENT -> "Fragment"
    AuthenticationCodeDeliveryMethod.FIREBASE -> "phone verification"
    AuthenticationCodeDeliveryMethod.UNKNOWN -> "another method"
  }

private fun AuthenticationCodeDeliveryMethod.instructions(phoneNumber: String, codeHint: String?): String {
  val number = phoneNumber.ifBlank { "the number you entered" }
  val hint = codeHint?.let { " (Telegram's hint: $it)" }.orEmpty()
  return when (this) {
    AuthenticationCodeDeliveryMethod.TELEGRAM_MESSAGE ->
      "Telegram sent the code in a Telegram message, usually the verified Telegram service chat. Check Telegram on an already signed-in device; this is not an SMS to $number."
    AuthenticationCodeDeliveryMethod.SMS -> "Telegram sent an SMS to $number. Check that number's messages and spam/blocked folders."
    AuthenticationCodeDeliveryMethod.SMS_WORD -> "Telegram sent a word by SMS to $number. Enter the word shown in the message$hint."
    AuthenticationCodeDeliveryMethod.SMS_PHRASE -> "Telegram sent a phrase by SMS to $number. Enter the phrase shown in the message$hint."
    AuthenticationCodeDeliveryMethod.PHONE_CALL -> "Telegram is delivering the code in a phone call to $number. Answer the call and enter the spoken digits."
    AuthenticationCodeDeliveryMethod.FLASH_CALL -> "Telegram is verifying $number with a brief call. Check the incoming caller number and follow the code instructions shown by Telegram."
    AuthenticationCodeDeliveryMethod.MISSED_CALL -> "Telegram is verifying $number with a missed call. Use the caller-number digits as directed by Telegram."
    AuthenticationCodeDeliveryMethod.FRAGMENT -> "Telegram says this code is available through Fragment for the phone number's owner."
    AuthenticationCodeDeliveryMethod.FIREBASE -> "Telegram selected phone verification for $number. Check for an SMS or call and make sure this app has network access."
    AuthenticationCodeDeliveryMethod.UNKNOWN -> "Check Telegram on any already signed-in device first, then check SMS and calls for $number. Telegram chooses the delivery method."
  }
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
