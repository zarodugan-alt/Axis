package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.model.AuthenticationCodeDeliveryMethod
import app.cloudvault.android.core.model.AuthorizationState
import org.drinkless.tdlib.TdApi
import org.junit.Assert.assertEquals
import org.junit.Test

class TdApiMappersAuthorizationTest {

  private val mappers = TdApiMappers()

  @Test
  fun `wait code preserves delivery method and resend availability`() {
    val mapped = mappers.toAuthorizationState(
      TdApi.AuthorizationStateWaitCode(
        TdApi.AuthenticationCodeInfo(
          "+977 9812345678",
          TdApi.AuthenticationCodeTypeTelegramMessage(5),
          TdApi.AuthenticationCodeTypeSms(6),
          42,
        ),
      ),
    ) as AuthorizationState.WaitingForCode

    assertEquals("+977 9812345678", mapped.phoneNumber)
    assertEquals(AuthenticationCodeDeliveryMethod.TELEGRAM_MESSAGE, mapped.deliveryMethod)
    assertEquals(AuthenticationCodeDeliveryMethod.SMS, mapped.nextDeliveryMethod)
    assertEquals(5, mapped.codeLength)
    assertEquals(42L, mapped.timeout)
  }

  @Test
  fun `qr authorization preserves Telegram link for scanning`() {
    val link = "tg://login?token=short-lived-token"
    val mapped = mappers.toAuthorizationState(
      TdApi.AuthorizationStateWaitOtherDeviceConfirmation(link),
    ) as AuthorizationState.WaitingForOtherDeviceConfirmation

    assertEquals(link, mapped.link)
  }

  @Test
  fun `wait code preserves word code hint`() {
    val mapped = mappers.toAuthorizationState(
      TdApi.AuthorizationStateWaitCode(
        TdApi.AuthenticationCodeInfo(
          "+1234567890",
          TdApi.AuthenticationCodeTypeSmsWord("Clou"),
          null,
          0,
        ),
      ),
    ) as AuthorizationState.WaitingForCode

    assertEquals(AuthenticationCodeDeliveryMethod.SMS_WORD, mapped.deliveryMethod)
    assertEquals("Clou", mapped.codeHint)
    assertEquals(null, mapped.nextDeliveryMethod)
  }
}
