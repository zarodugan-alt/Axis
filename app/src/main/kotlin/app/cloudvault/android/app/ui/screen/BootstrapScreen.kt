package app.cloudvault.android.app.ui.screen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.AuthViewModel
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthorizationState
import kotlinx.coroutines.delay

/**
 * Launch screen: resumes a stored Telegram session, or routes the user to the
 * locally-usable vault immediately (offline-first, never a dead end).
 */
@Composable
fun BootstrapScreen(
  onReady: () -> Unit,
  onNeedsCredentials: () -> Unit,
  onNeedsAuthorization: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: AuthViewModel = hiltViewModel(),
) {
  val state by viewModel.authorizationState.collectAsState()
  val hasCredentials by viewModel.hasStoredCredentials.collectAsState()

  LaunchedEffect(Unit) { viewModel.bootstrap() }

  LaunchedEffect(state, hasCredentials) {
    when (state) {
      is AuthorizationState.Ready -> onReady()
      is AuthorizationState.WaitingForPhoneNumber,
      is AuthorizationState.WaitingForCode,
      is AuthorizationState.WaitingForPassword,
      is AuthorizationState.WaitingForRegistration,
      is AuthorizationState.WaitingForEmailAddress,
      is AuthorizationState.WaitingForEmailCode,
      is AuthorizationState.WaitingForOtherDeviceConfirmation,
      AuthorizationState.Initializing,
      -> {
        // Give the engine a moment to settle before routing to auth.
        delay(600)
        onNeedsAuthorization()
      }
      else -> Unit
    }
  }

  val transition = rememberInfiniteTransition(label = "bootstrapGlow")
  val pulse by transition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
    label = "pulse",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            listOf(VaultColors.SignalBlue.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.22f),
            radius = size.width * 0.9f,
          ),
          radius = size.width * 0.9f,
          center = Offset(size.width * 0.5f, size.height * 0.22f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(VaultColors.Violet.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(size.width * 0.15f, size.height * 0.75f),
            radius = size.width * 0.7f,
          ),
          radius = size.width * 0.7f,
          center = Offset(size.width * 0.15f, size.height * 0.75f),
        )
      },
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = Space.xxl),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier
          .size(92.dp)
          .graphicsLayer {
            scaleX = pulse
            scaleY = pulse
          }
          .clip(RoundedCornerShape(30.dp))
          .background(Brush.linearGradient(listOf(VaultColors.SignalBlue, VaultColors.Violet))),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          Icons.Filled.CloudUpload,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(42.dp),
        )
      }
      Spacer(Modifier.height(26.dp))
      Text(
        "CloudVault",
        style = MaterialTheme.typography.displaySmall,
        color = VaultColors.TextPrimary,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        "Your media, organized like a feed.\nBacked by channels you own.",
        style = MaterialTheme.typography.bodyMedium,
        color = VaultColors.TextSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(Modifier.height(34.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FeatureChip(Icons.Filled.PlayCircle, "Play", Modifier.weight(1f))
        FeatureChip(Icons.Filled.Storage, "Organize", Modifier.weight(1f))
        FeatureChip(Icons.Filled.Lock, "Encrypted", Modifier.weight(1f))
      }

      Spacer(Modifier.height(44.dp))

      when (val current = state) {
        is AuthorizationState.RecoverableError -> {
          Text(
            current.message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(12.dp))
          VaultButton(label = "Retry connection", onClick = viewModel::onRetry)
        }
        AuthorizationState.Initializing -> {
          Text(
            "Connecting your vault…",
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
        }
        else -> {
          VaultButton(
            label = if (hasCredentials) "Open my vault" else "Set up your vault",
            onClick = { if (hasCredentials) onReady() else onNeedsCredentials() },
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(10.dp))
          VaultButton(
            label = "Use local vault only",
            onClick = onReady,
            accent = VaultColors.Velvet,
            contentColor = VaultColors.TextSecondary,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      Spacer(Modifier.height(20.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Filled.OfflineBolt,
          contentDescription = null,
          tint = VaultColors.Mint,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          "Works fully offline with your local vault",
          style = MaterialTheme.typography.labelSmall,
          color = VaultColors.TextMuted,
        )
      }
    }
  }
}

@Composable
private fun FeatureChip(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(VaultColors.Velvet.copy(alpha = 0.9f))
      .padding(vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(icon, contentDescription = null, tint = VaultColors.SignalBlue, modifier = Modifier.size(19.dp))
    Spacer(Modifier.height(6.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = VaultColors.TextSecondary)
  }
}
