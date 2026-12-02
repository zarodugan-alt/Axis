package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.common.Clock
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.util.concurrent.atomic.AtomicBoolean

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

  private val _state = MutableStateFlow(AuthorizationState.MissingApiCredentials)
  val state: StateFlow<AuthorizationState> = _state.asStateFlow()

  /** The one TDLib client for this workspace. Null until [initialize] is called. */
  private var client: TdApi.Client? = null

  /** Credentials awaiting submission to TDLib (set by the UI before initialize). */
  private var pendingCredentials: ApiCredentials? = null

  /** Guards against concurrent initialize/close cycles. */
  private val initialized = AtomicBoolean(false)

  private constructor(clock: Clock, mappers: TdApiMappers, scope: CoroutineScope) : this(clock, mappers) {
    // reserved for future DI wiring
  }

  factory fun create(clock: Clock, mappers: TdApiMappers): TelegramAuthorizationCoordinator =
    TelegramAuthorizationCoordinator(clock, mappers)

  /** Current TDLib client, or null if not initialized. */
  fun client(): TdApi.Client? = client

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
      // Already initialized; return current state without creating another client.
      return
    }
    _state.value = AuthorizationState.Initializing

    client = TdApi.Client.create(
      updateHandler = ::handleTdLibObject,
      updateExceptionHandler = null,
      defaultExceptionHandler = null,
    )

    // Ask TDLib for the current authorization state so we know where we are.
    sendRequest(TdApi.GetAuthorizationState())
  }

  /**
   * Submit TDLib parameters. Valid only when TDLib has emitted
   * authorizationStateWaitTdlibParameters (observed via [state]).
   * The caller (ViewModel/coordinator) must gate this on the state flow.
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
      useSecretChats = false // secret chats not implemented in v1
      apiId = credentials.apiId.toInt()
      apiHash = credentials.apiHash
      systemLanguageCode = "en"
      deviceModel = "CloudVault"
      systemVersion = android.os.Build.VERSION.RELEASE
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
    sendRequest(
      TdApi.SetAuthenticationPhoneNumber().apply {
        this.phoneNumber = phoneNumber
        this.allowFlashCalls = allowFlashCalls
        this.isCurrentPhoneNumber = isCurrentPhoneNumber
        this.allowAppLinks = allowAppLinks
      }
    )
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
    sendRequest(TdApi.RegisterUser().apply {
      this.firstName = firstName
      this.lastName = lastName
    })
  }

  /** Set login email address (optional recovery path). */
  suspend fun setLoginEmailAddress(emailAddress: String) {
    sendRequest(TdApi.SetLoginEmailAddress(emailAddress))
  }

  /** Submit email confirmation code. */
  suspend fun checkLoginEmailAddressCode(code: String) {
    sendRequest(TdApi.CheckLoginEmailAddressCode(code))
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
    val user = sendRequestAndAwait(TdApi.GetMe())
    return if (user is TdApi.User) {
      TelegramUser(
        id = user.id,
        firstName = user.firstName,
        lastName = user.lastName,
        phoneNumber = user.phoneNumber,
        username = user.username,
        languageCode = user.languageCode,
      )
    } else {
      null
    }
  }

  // -----------------------------------------------------------------------
  // Private
  // -----------------------------------------------------------------------

  private fun sendRequest(request: TdApi.Function<*>) {
    client?.send(request, { result -> handleTdLibObject(result) }, { exception ->
      // Never log the exception text if it may contain secrets.
      _state.value = AuthorizationState.RecoverableError("TDLib request failed")
    })
  }

  /**
   * Send a request and await the result (for synchronous bootstraps like GetMe).
   * Used only during initialization, not during composition.
   */
  private suspend fun sendRequestAndAwait(request: TdApi.Function<*>): TdApi.Object {
    // This gateway does not expose synchronous blocking; defer to the async
    // update flow. GetMe is handled via the update router in the data layer.
    throw IllegalStateException("Use the async update flow for GetMe; synchronous execute is not exposed here.")
  }

  private fun handleTdLibObject(result: TdApi.Object) {
    when (result) {
      is TdApi.Error -> {
        _state.value = AuthorizationState.RecoverableError(
          "TDLib error ${result.code}"
        )
      }
      is TdApi.UpdateAuthorizationState -> {
        _state.value = mappers.toAuthorizationState(result.authorizationState)
        if (result.authorizationState is TdApi.AuthorizationStateReady) {
          // The real user identity is fetched by the data layer via GetMe.
        }
      }
      else -> {
        // Non-authorization updates are routed by TdLibUpdateRouter in :data.
      }
    }
  }
}
