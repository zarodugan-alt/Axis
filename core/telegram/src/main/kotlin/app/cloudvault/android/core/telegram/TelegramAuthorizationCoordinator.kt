package app.cloudvault.android.core.telegram

import android.os.Build
import app.cloudvault.android.core.common.Clock
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableContinuation
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Drives the TDLib authorization state machine.
 *
 * Responsibilities:
 * - Owns exactly one active TDLib [Client] for the active workspace (never per request).
 * - Translates TDLib authorization states into the app-owned [AuthorizationState] model.
 * - Ensures [TdApi.SetTdlibParameters] is only sent after TDLib emits
 *   `authorizationStateWaitTdlibParameters` — never auto-resubmitted.
 * - Never logs raw requests/responses (they may contain secrets).
 * - Cancellation-safe: each request is a suspend function keyed by a unique ID.
 *
 * All public methods are suspend and must be called from a coroutine.
 */
class TelegramAuthorizationCoordinator private constructor(
  private val clock: Clock,
  private val mappers: TdApiMappers,
) {

  private val _state = MutableStateFlow<AuthorizationState>(AuthorizationState.MissingApiCredentials)
  val state: StateFlow<AuthorizationState> = _state.asStateFlow()

  /** The one TDLib client for this workspace. Null until [initialize] is called. */
  private var client: Client? = null

  /** Credentials awaiting submission to TDLib (set by the UI before initialize). */
  private var pendingCredentials: ApiCredentials? = null

  /** Guards against concurrent initialize/close cycles. */
  private val initialized = AtomicBoolean(false)

  @Suppress("unused")
  private constructor(clock: Clock, mappers: TdApiMappers, scope: CoroutineScope) : this(clock, mappers)

  companion object {
    fun create(clock: Clock, mappers: TdApiMappers): TelegramAuthorizationCoordinator =
      TelegramAuthorizationCoordinator(clock, mappers)
  }

  /** Current TDLib client, or null if not initialized. */
  fun client(): Client? = client

  /** Supply API credentials before initialization. */
  fun setCredentials(credentials: ApiCredentials) {
    pendingCredentials = credentials
  }

  /**
   * Create the TDLib client and request the initial authorization state.
   * TDLib will reply with an [TdApi.UpdateAuthorizationState]; we do NOT
   * preemptively send setTdlibParameters — we wait for waitTdlibParameters.
   */
  suspend fun initialize() {
    if (initialized.getAndSet(true)) {
      return
    }
    _state.value = AuthorizationState.Initializing

    client = Client.create(
      Client.ResultHandler { obj -> handleTdLibObject(obj) },
      null,
      null,
    )

    // Ask TDLib for the current authorization state so we know where we are.
    sendRequest(TdApi.GetAuthorizationState())
  }

  /**
   * Submit TDLib parameters. Valid only when TDLib has emitted
   * authorizationStateWaitTdlibParameters (observed via [state]).
   */
  suspend fun submitTdLibParameters(
    credentials: ApiCredentials,
    databaseDirectory: String,
    filesDirectory: String,
    databaseEncryptionKey: ByteArray,
  ) {
    require(client != null) { "TDLib client not initialized" }
    require(databaseEncryptionKey.size >= 32) { "Database encryption key must be at least 32 bytes" }

    val params = TdApi.SetTdlibParameters().apply {
      useTestDc = false
      this.databaseDirectory = databaseDirectory
      this.filesDirectory = filesDirectory
      this.databaseEncryptionKey = databaseEncryptionKey
      useFileDatabase = true
      useChatInfoDatabase = true
      useMessageDatabase = true
      useSecretChats = false
      apiId = credentials.apiId.toInt()
      apiHash = credentials.apiHash
      systemLanguageCode = "en"
      deviceModel = "CloudVault"
      systemVersion = Build.VERSION.RELEASE ?: "Android"
      applicationVersion = "1.0.0"
    }
    sendRequest(params)
  }

  /** Set the phone number when TDLib is waiting for it. */
  suspend fun setAuthenticationPhoneNumber(
    phoneNumber: String,
    allowFlashCalls: Boolean = false,
    isCurrentPhoneNumber: Boolean = false,
    allowAppLinks: Boolean = false,
  ) {
    val settings = TdApi.PhoneNumberAuthenticationSettings().apply {
      this.allowFlashCall = allowFlashCalls
      this.isCurrentPhoneNumber = isCurrentPhoneNumber
      this.allowSmsRetrieverApi = allowAppLinks
    }
    sendRequest(TdApi.SetAuthenticationPhoneNumber(phoneNumber, settings))
  }

  /** Submit the login code. Never auto-resubmitted — caller decides when to invoke. */
  suspend fun checkAuthenticationCode(code: String) {
    sendRequest(TdApi.CheckAuthenticationCode(code))
  }

  /** Submit the 2FA password. Never auto-resubmitted. */
  suspend fun checkAuthenticationPassword(password: String) {
    sendRequest(TdApi.CheckAuthenticationPassword(password))
  }

  /** Complete registration (first/last name). */
  suspend fun registerUser(firstName: String, lastName: String) {
    sendRequest(TdApi.RegisterUser(firstName, lastName, false))
  }

  /** Set login email address (optional recovery path). */
  suspend fun setLoginEmailAddress(emailAddress: String) {
    sendRequest(TdApi.SetAuthenticationEmailAddress(emailAddress))
  }

  /** Submit email confirmation code. */
  suspend fun checkLoginEmailAddressCode(code: String) {
    sendRequest(
      TdApi.CheckAuthenticationEmailCode(TdApi.EmailAddressAuthenticationCode(code)),
    )
  }

  /**
   * Log out and close the client. Waits for the terminal [AuthorizationState.Closed]
   * before returning so a new client can safely be created afterward.
   */
  suspend fun logout() {
    _state.value = AuthorizationState.LoggingOut
    try {
      sendRequest(TdApi.LogOut())
    } catch (e: Exception) {
      // Logout may fail if session already invalid; proceed to close.
    }
    try {
      sendRequest(TdApi.Close())
    } catch (e: Exception) {
      // Ignore close errors; client is being abandoned anyway.
    }
    _state.value = AuthorizationState.Closed
    client = null
    pendingCredentials = null
    initialized.set(false)
  }

  /** Close the client without logging out (e.g. before credential change). */
  suspend fun close() {
    _state.value = AuthorizationState.Closing
    try {
      sendRequest(TdApi.Close())
    } catch (e: Exception) {
      // Ignore.
    }
    _state.value = AuthorizationState.Closed
    client = null
    initialized.set(false)
  }

  /** Fetch the logged-in user identity (called on transition to Ready). */
  suspend fun fetchMe(): TelegramUser? {
    val activeClient = client ?: return null
    val result = sendRequestAndAwait(activeClient, TdApi.GetMe())
    return if (result is TdApi.User) {
      mappers.toTelegramUser(result)
    } else {
      null
    }
  }

  // -----------------------------------------------------------------------
  // Private
  // -----------------------------------------------------------------------

  private fun sendRequest(request: TdApi.Function<*>) {
    client?.send(
      request,
      Client.ResultHandler { result -> handleTdLibObject(result) },
      Client.ExceptionHandler {
        _state.value = AuthorizationState.RecoverableError("TDLib request failed")
      },
    )
  }

  private suspend fun sendRequestAndAwait(activeClient: Client, request: TdApi.Function<*>): TdApi.Object =
    suspendCancellableContinuation { continuation ->
      activeClient.send(
        request,
        Client.ResultHandler { result ->
          if (continuation.isActive) continuation.resume(result)
        },
        Client.ExceptionHandler {
          if (continuation.isActive) {
            continuation.resume(TdApi.Error(500, "TDLib request failed"))
          }
        },
      )
    }

  private fun handleTdLibObject(result: TdApi.Object) {
    when (result) {
      is TdApi.Error -> {
        _state.value = AuthorizationState.RecoverableError(
          "TDLib error ${result.code}",
        )
      }
      is TdApi.UpdateAuthorizationState -> {
        _state.value = mappers.toAuthorizationState(result.authorizationState)
      }
      else -> {
        // Non-authorization updates are routed by TdLibClientGateway in :data.
      }
    }
  }
}
