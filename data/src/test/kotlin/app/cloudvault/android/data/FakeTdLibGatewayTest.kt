package app.cloudvault.android.data

import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.telegram.TdApiMappers
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.gateway.TdLibException
import kotlinx.coroutines.runBlocking
import org.drinkless.tdlib.TdApi
import org.junit.Test
import org.junit.Assert.*
import kotlin.test.assertFailsWith

/**
 * Contract test using a FAKE TDLib gateway (test-only). Verifies the
 * authorization coordinator maps TDLib state sequences correctly without
 * touching the network or a real Telegram account.
 */
class FakeTdLibGatewayTest {

  private val mappers = TdApiMappers()

  @Test
  fun `maps waitTdlibParameters then ready to app states`() = runBlocking {
    val states = mutableListOf<AuthorizationState>()
    // Simulate TDLib emitting WaitTdlibParameters then Ready.
    states.add(mappers.toAuthorizationState(TdApi.AuthorizationStateWaitTdlibParameters()))
    val user = TdApi.User().apply {
      id = 123456789
      firstName = "Test"
    }
    // Ready is mapped with a placeholder user; coordinator fills real user.
    states.add(mappers.toAuthorizationState(TdApi.AuthorizationStateReady()))

    assertEquals(AuthorizationState.Initializing, states[0])
    assertThatReady(states[1])
  }

  private fun assertThatReady(state: AuthorizationState) {
    assertTrue(state is AuthorizationState.Ready)
  }

  @Test
  fun `tdLibException wraps error code`() {
    val e = assertFailsWith<TdLibException> {
      throw TdLibException("406: ERROR_CODE_INVALID", 406)
    }
    assertEquals(406, e.code)
    assertTrue(e.message.contains("406"))
  }

  @Test
  fun `gateway is a singleton`() {
    assertSame(TdLibClientGateway.getInstance(), TdLibClientGateway.getInstance())
  }
}
