package app.cloudvault.android.app

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatDuration
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import app.cloudvault.android.core.designsystem.theme.VaultColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Compose smoke tests for the design system shell that every screen uses.
 * Screens themselves are driven by Hilt ViewModels, so the shared primitives
 * are exercised here instead of with fake state.
 */
class DesignSystemSmokeTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun componentsRenderInsideTheme() {
    composeRule.setContent {
      CloudVaultTheme(darkTheme = true) {
        Column {
          VaultCard { Text("Premium card") }
          VaultChip(label = "Videos", selected = true, onClick = {})
          VaultBadge(text = "Offline", color = VaultColors.Mint)
        }
      }
    }
    composeRule.onNodeWithText("Premium card").assertIsDisplayed()
    composeRule.onNodeWithText("Videos").assertIsDisplayed()
    composeRule.onNodeWithText("Offline").assertIsDisplayed()
  }

  @Test
  fun byteFormattingIsHumanReadable() {
    assertEquals("0 B", formatBytes(0))
    assertEquals("512 B", formatBytes(512))
    assertEquals("1.5 KB", formatBytes(1536))
    assertEquals("2.0 MB", formatBytes(2L * 1024 * 1024))
  }

  @Test
  fun durationFormattingHandlesHours() {
    assertEquals("0:45", formatDuration(45))
    assertEquals("2:05", formatDuration(125))
    assertEquals("1:01:01", formatDuration(3661))
  }
}
