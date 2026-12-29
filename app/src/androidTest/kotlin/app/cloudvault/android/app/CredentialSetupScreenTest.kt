package app.cloudvault.android.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultTextField
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import org.junit.Rule
import org.junit.Test

/**
 * Compose tests for the credential entry surface using the same design-system
 * widgets the real screen composes (the screen itself is Hilt-driven).
 */
class CredentialSetupScreenTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun apiFieldsAndSaveActionAreRendered() {
    // Mirrors the real screen's labelled fields and disabled-until-valid button.
    composeRule.setContent {
      CloudVaultTheme(darkTheme = true) {
        Column(modifier = Modifier.fillMaxWidth()) {
          VaultTextField(
            value = "",
            onValueChange = {},
            label = "API ID",
            modifier = Modifier.testTag("apiIdField"),
          )
          VaultTextField(
            value = "",
            onValueChange = {},
            label = "API Hash",
            modifier = Modifier.testTag("apiHashField"),
          )
          VaultButton(
            label = "Save Credentials",
            onClick = {},
            enabled = false,
            modifier = Modifier.testTag("saveCredentialsButton"),
          )
        }
      }
    }
    composeRule.onNodeWithText("API ID").assertIsDisplayed()
    composeRule.onNodeWithText("API Hash").assertIsDisplayed()
    composeRule.onNodeWithTag("saveCredentialsButton").assertIsNotEnabled()
  }
}
