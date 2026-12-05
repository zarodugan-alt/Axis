package app.cloudvault.android.app.ui.screen

import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.SettingsViewModel
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/**
 * Real biometric app lock. When enabled in Settings → Security, the app content
 * stays hidden behind a lock screen until a successful biometric/device-
 * credential authentication. Disabled settings render content immediately.
 */
@Composable
fun AppLockGate(
  content: @Composable () -> Unit,
  viewModel: SettingsViewModel = hiltViewModel(),
) {
  val security by viewModel.security.collectAsState()
  val context = LocalContext.current
  val activity = context as? FragmentActivity

  val biometricAvailable = remember(context) {
    activity != null && BiometricManager.from(context)
      .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
      BiometricManager.BIOMETRIC_SUCCESS
  }

  val lockRequired = security.biometricEnabled && biometricAvailable
  var unlocked by remember(lockRequired) { mutableStateOf(!lockRequired) }
  var error by remember { mutableStateOf<String?>(null) }

  fun prompt() {
    if (activity == null) {
      unlocked = true
      return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
      activity,
      executor,
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          error = null
          unlocked = true
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
            errorCode == BiometricPrompt.ERROR_CANCELED
          ) {
            error = "Authentication cancelled — tap Unlock to try again."
          } else {
            error = errString.toString()
          }
        }
      },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
      .setTitle("Unlock CloudVault")
      .setSubtitle("Your vault is protected by device biometrics")
      .setNegativeButtonText("Cancel")
      .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
      .build()
    prompt.authenticate(info)
  }

  LaunchedEffect(lockRequired) {
    if (lockRequired && !unlocked) prompt()
  }

  BackHandler(enabled = lockRequired && !unlocked) { /* block back while locked */ }

  if (!lockRequired || unlocked) {
    content()
    return
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = Space.xxl),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier
          .size(84.dp)
          .clip(RoundedCornerShape(28.dp))
          .background(
            Brush.linearGradient(
              listOf(VaultColors.SignalBlue.copy(alpha = 0.35f), VaultColors.Violet.copy(alpha = 0.3f)),
            ),
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          Icons.Filled.Lock,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(34.dp),
        )
      }
      Spacer(Modifier.height(22.dp))
      Text(
        "CloudVault is locked",
        style = MaterialTheme.typography.headlineSmall,
        color = VaultColors.TextPrimary,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        error ?: "Use your fingerprint or face to unlock your vault.",
        style = MaterialTheme.typography.bodySmall,
        color = if (error != null) MaterialTheme.colorScheme.error else VaultColors.TextMuted,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(24.dp))
      VaultButton(
        label = "Unlock",
        onClick = { prompt() },
        icon = Icons.Filled.Fingerprint,
      )
    }
  }
}
