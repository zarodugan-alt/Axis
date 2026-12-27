package app.cloudvault.android.app

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.CredentialValidationResult
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CredentialValidationTest {

  @Test
  fun `accepts well-formed credentials`() {
    val result = TelegramCredentialsStore.validateCredentials(
      ApiCredentials(123456, "abcdef0123456789abcdef0123456789abcdef01"),
    )
    assertThat(result).isInstanceOf(CredentialValidationResult.Valid::class.java)
  }

  @Test
  fun `rejects zero api id`() {
    val result = TelegramCredentialsStore.validateCredentials(ApiCredentials(0, "hash"))
    assertThat(result).isInstanceOf(CredentialValidationResult.Invalid::class.java)
  }

  @Test
  fun `rejects empty hash`() {
    val result = TelegramCredentialsStore.validateCredentials(ApiCredentials(123456, ""))
    assertThat(result).isInstanceOf(CredentialValidationResult.Invalid::class.java)
  }

  @Test
  fun `rejects an incomplete api hash`() {
    val result = TelegramCredentialsStore.validateCredentials(ApiCredentials(123456, "short"))
    assertThat(result).isInstanceOf(CredentialValidationResult.Invalid::class.java)
  }

  @Test
  fun `masks hash in ui`() {
    val creds = ApiCredentials(1, "0123456789abcdef0123456789abcdef0123456789")
    assertThat(creds.maskedHash()).contains("****")
    assertThat(creds.maskedHash()).doesNotContain("0123456789abcdef")
  }
}
