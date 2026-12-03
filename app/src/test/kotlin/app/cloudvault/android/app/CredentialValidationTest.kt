package app.cloudvault.android.app

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.CredentialValidationResult
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CredentialValidationTest {

  @Test
  fun `accepts well-formed credentials`() {
    val store = TelegramCredentialsStore.getInstance() // requires init; use validate directly
    val result = TelegramCredentialsStore::class.java
        .getDeclaredMethod("validate", ApiCredentials::class.java)
        .let { m ->
          m.isAccessible = true
          m.invoke(store, ApiCredentials(123456, "abcdef0123456789abcdef0123456789abcdef01"))
        } as CredentialValidationResult
    assertThat(result).isInstanceOf(CredentialValidationResult.Valid::class.java)
  }

  @Test
  fun `rejects zero api id`() {
    val result = validate(ApiCredentials(0, "hash"))
    assertThat(result).isInstanceOf(CredentialValidationResult.Invalid::class.java)
  }

  @Test
  fun `rejects empty hash`() {
    val result = validate(ApiCredentials(123456, ""))
    assertThat(result).isInstanceOf(CredentialValidationResult.Invalid::class.java)
  }

  @Test
  fun `masks hash in ui`() {
    val creds = ApiCredentials(1, "0123456789abcdef0123456789abcdef0123456789")
    assertThat(creds.maskedHash()).contains("****")
    assertThat(creds.maskedHash()).doesNotContain("0123456789abcdef")
  }

  private fun validate(creds: ApiCredentials): CredentialValidationResult {
    val store = TelegramCredentialsStore.getInstance()
    val m = TelegramCredentialsStore::class.java.getDeclaredMethod("validate", ApiCredentials::class.java)
    m.isAccessible = true
    return m.invoke(store, creds) as CredentialValidationResult
  }
}
