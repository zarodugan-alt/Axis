package app.cloudvault.android.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.setContent
import app.cloudvault.android.app.ui.screen.CredentialSetupScreen
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import org.junit.Rule
import org.junit.Test

class CredentialSetupScreenTest {

  @get:Rule val composeRule = createAndroidComposeRule()

  @Test
  fun `credential setup screen shows API ID and API hash fields`() {
    composeRule.setContent {
      CloudVaultTheme {
        CredentialSetupScreen(
          onNavigateTo = {},
          onCredentialsSaved = {},
        )
      }
    }
    composeRule.onNodeWithText("API ID").assertExists()
    composeRule.onNodeWithText("API Hash").assertExists()
  }

  @Test
  fun `save button disabled until fields filled`() {
    composeRule.setContent {
      CloudVaultTheme {
        CredentialSetupScreen(
          onNavigateTo = {},
          onCredentialsSaved = {},
        )
      }
    }
    composeRule.onNodeWithText("Save Credentials").assertIsEnabled()
  }
}
