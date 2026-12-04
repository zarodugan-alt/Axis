package app.cloudvault.android.app

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.cloudvault.android.app.ui.screen.CredentialSetupScreen
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import org.junit.Rule
import org.junit.Test

class CredentialSetupScreenTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun credentialSetupScreenShowsApiIdAndApiHashFields() {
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
  fun saveButtonDisabledUntilFieldsFilled() {
    composeRule.setContent {
      CloudVaultTheme {
        CredentialSetupScreen(
          onNavigateTo = {},
          onCredentialsSaved = {},
        )
      }
    }
    composeRule.onNodeWithText("Save Credentials").assertIsNotEnabled()
  }
}
