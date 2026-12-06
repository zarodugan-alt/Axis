package app.cloudvault.android.app.ui.screen

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.designsystem.theme.VaultColors.Crimson
import app.cloudvault.android.core.designsystem.theme.VaultColors.TextMuted
import app.cloudvault.android.core.designsystem.theme.VaultColors.TextPrimary
import app.cloudvault.android.core.designsystem.theme.VaultColors.TextSecondary

/**
 * Crash surface shown instead of a silent process death.
 *
 * A sideloaded app has no Play Console and no symbolicated stack traces, so the
 * only way a user can report a launch failure is if the app itself shows it.
 * The stack is selectable so it can be copied out of the device.
 */
@Composable
fun CrashScreen(
  report: CrashReport,
  onRestart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showFull by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = Space.gutter, vertical = Space.xl),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      "CloudVault stopped unexpectedly",
      style = MaterialTheme.typography.headlineSmall,
      color = TextPrimary,
    )
    Text(
      "The details below are what a developer needs to fix this. Copy and share them — " +
        "they contain no passwords or message contents.",
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(VaultColors.Velvet)
        .padding(14.dp),
    ) {
      Text("WHERE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
      Text(report.where, style = MaterialTheme.typography.bodySmall, color = Crimson, fontFamily = FontFamily.Monospace)
      Spacer(Modifier.height(10.dp))
      Text("EXCEPTION", style = MaterialTheme.typography.labelSmall, color = TextMuted)
      SelectionContainer {
        Text(
          report.summary,
          style = MaterialTheme.typography.bodySmall,
          color = TextPrimary,
          fontFamily = FontFamily.Monospace,
        )
      }
    }

    SelectionContainer {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(VaultColors.Velvet.copy(alpha = 0.6f))
          .padding(14.dp),
      ) {
        Text("STACK TRACE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        Text(
          if (showFull) report.stack else report.stack.lines().take(14).joinToString("\n"),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
          fontFamily = FontFamily.Monospace,
        )
        if (report.stack.lines().size > 14) {
          Spacer(Modifier.height(8.dp))
          VaultButton(
            label = if (showFull) "Show less" else "Show full trace",
            onClick = { showFull = !showFull },
            accent = VaultColors.Slate,
            contentColor = TextSecondary,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    Spacer(Modifier.height(4.dp))
    VaultButton(
      label = "Continue",
      onClick = onRestart,
      modifier = Modifier.fillMaxWidth(),
    )
    Text(
      "If it keeps failing, the last resort is Settings → Apps → CloudVault → Storage → Clear data. " +
        "Your files remain in your Telegram channel and can be re-indexed.",
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
    )
  }
}

/** Everything needed to reproduce a launch failure. */
data class CrashReport(
  val where: String,
  val summary: String,
  val stack: String,
  val device: String,
)

/** Builds a report from a throwable plus the device fingerprint. */
fun buildCrashReport(throwable: Throwable, where: String): CrashReport {
  val summary = buildString {
    append(throwable::class.java.name)
    throwable.message?.let { append(": ").append(it) }
  }
  val cause = generateSequence(throwable) { it.cause }.lastOrNull()
  val stack = buildString {
    appendLine("$summary")
    if (cause != null && cause !== throwable) {
      appendLine("caused by: ${cause::class.java.name}: ${cause.message}")
    }
    appendLine()
    append(throwable.stackTraceToString())
  }
  return CrashReport(
    where = where,
    summary = summary,
    stack = stack,
    device = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) " +
      "${Build.MANUFACTURER} ${Build.MODEL} ${Build.SUPPORTED_ABIS.firstOrNull().orEmpty()}",
  )
}
