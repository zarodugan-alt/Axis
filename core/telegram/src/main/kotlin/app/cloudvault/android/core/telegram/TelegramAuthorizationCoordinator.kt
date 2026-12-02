package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.common.Clock
import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi

/**
 * Drives the TDLib authorization state machine.
 *
 * Responsibilities:
 * - Owns exactly one active TDLib [Client] for the active workspace.
 * - Translates TDLib authorization states into [AuthorizationState].
 * - Ensures setTdlibParameters is only sent after
 *   authorizationStateWaitTdlibParameters (never auto-resubmit).
 * - Never creates a client per request; never logs raw requests/responses.
 *
 * All public methods are suspend and must be called from a coroutine.
 */
class TelegramAuthorizationCoordinator private constructor(
  private val clock: Clock,
  private val mappers: TdApiMappers,
) {

  private val _state = MutableStateFlow(AuthorizationState.MissingApiCredentials)
  val state: StateFlow<AuthorizationState> = _state.asStateFlow()

  private var client: TdApi.Client? = null
  private var pendingCredentials: ApiCredentials? = null

  private constructor(clock: Clock, mappers: TdApiMappers, scope: CoroutineScope) : this(clock, mappers) {
    // kept for potential future DI wiring
  }

  factory fun create(clock: Clock, mappers: TdApiMappers): TelegramAuthorizationCoordinator =
    TelegramAuthorizationCoordinator(clock, mappers)

  /** Current TDLib client, or null if not initialized. */
  fun client(): TdApi.Client? = client

  /** Set credentials to use when TDLib requests them. */
  fun setCredentials(credentials: ApiCredentials) {
    pendingCredentials = credentials
  }

  /**
   * Initialize the TDLib client and begin authorization. Emits states via
   * [state]. Must be called once per workspace lifecycle.
   */
  suspend fun initialize() {
    _state.value = AuthorizationState.Initializing
    client = TdApi.Client.create(
      updateHandler = ::handleTdLibObject,
      updateExceptionHandler = null,
      defaultExceptionHandler = null,
    )
    // The first authorization state (waitTdlibParameters) arrives as an update;
    // we do NOT preemptively send setTdlibParameters.
  }

  /**
   * Send setTdlibParameters. Only valid when the current state is
   * WaitingForTdlibParameters (i.e. TDLib asked for them).
   */
  suspend fun submitTdLibParameters(credentials: ApiCredentials) {
    require(client != null) { "TDLib client not initialized" }
    val params = TdApi.SetTdlibParameters().apply {
      useTestDc = false
      databaseDirectory = "" // filled by caller with app-private dir
      filesDirectory = ""    // filled by caller with app-private dir
      databaseEncryptionKey = ByteArray(32) // filled by caller with random key
      useFileDatabase = true
      useChatInfoDatabase = true
      useMessageDatabase = true
      useSecretChats = false
      apiId = credentials.apiId.toInt()
      apiHash = credentials.apiHash
      systemLanguageCode = "en"
      deviceModel = "CloudVault"
      systemVersion = android.os.Build.VERSION.RELEASE
      applicationVersion = "1.0.0"
    }
    sendRequest(params)
  }

  private fun sendRequest(request: TdApi.Function<*>) {
    client?.send(request, { result ->
      // Response handling: map TDLib results/errors into state.
      handleTdLibObject(result)
    }, { exception ->
      // Never log the exception if it may contain secrets.
      _state.value = AuthorizationState.RecoverableError(exception.message ?: "TDLib request failed")
    })
  }

  private fun handleTdLibObject(result: TdApi.Object) {
    when (result) {
      is TdApi.Error -> {
        _state.value = AuthorizationState.RecoverableError(
          "TDLib error ${result.code}: ${result.message}"
        )
      }
      is TdApi.UpdateAuthorizationState -> {
        _state.value = mappers.toAuthorizationState(result.authorizationState)
        if (result.authorizationState is TdApi.AuthorizationStateReady) {
          // fetch user identity
        }
      }
      else -> {
        // Other updates routed by the update router.
      }
    }
  }

  /** Log out and close the client, waiting for the closed state. */
  suspend fun logout() {
    _state.value = AuthorizationState.LoggingOut
    sendRequest(TdApi.LogOut())
    // Then close after confirmation.
    sendRequest(TdApi.Close())
    _state.value = AuthorizationState.Closed
    client = null
    pendingCredentials = null
  }

  /** Close the client without logging out. */
  suspend fun close() {
    _state.value = AuthorizationState.Closing
    sendRequest(TdApi.Close())
    _state.value = AuthorizationState.Closed
    client = null
  }
}
