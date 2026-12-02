package app.cloudvault.android.data.repository

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import app.cloudvault.android.domain.AuthorizationUseCase
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.gateway.TdLibException
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi

/**
 * Real implementation of [AuthorizationUseCase]. Wraps [TdLibClientGateway]
 * and translates TDLib authorization states into the app-owned model.
 *
 * TDLib is the only Telegram transport; no REST, no Bot API, no custom client.
 */
class TelegramGatewayRepository(
  private val gateway: TdLibClientGateway,
) : AuthorizationUseCase {

  override val authorizationState: StateFlow<AuthorizationState> = flow {
    gateway.updates.collect { update ->
      if (update is TdApi.UpdateAuthorizationState) {
        emit(mapAuthorizationState(update.authorizationState))
      }
    }
  }.stateIn(
    coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob()),
    started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
    initialValue = AuthorizationState.MissingApiCredentials,
  )

  private var credentials: ApiCredentials? = null

  override suspend fun setCredentials(creds: ApiCredentials) {
    credentials = creds
  }

  override suspend fun initialize() {
    gateway.client.send(TdApi.GetAuthorizationState(), { result ->
      if (result is TdApi.AuthorizationState) {
        // initial state
      }
    })
  }

  override suspend fun submitTdLibParameters(creds: ApiCredentials) {
    credentials = creds
    gateway.execute(TdApi.SetTdlibParameters().apply {
      useTestDc = false
      databaseDirectory = ""
      filesDirectory = ""
      databaseEncryptionKey = ByteArray(32)
      useFileDatabase = true
      useChatInfoDatabase = true
      useMessageDatabase = true
      useSecretChats = false
      apiId = creds.apiId.toInt()
      apiHash = creds.apiHash
      systemLanguageCode = "en"
      deviceModel = "CloudVault"
      systemVersion = android.os.Build.VERSION.RELEASE
      applicationVersion = "1.0.0"
    })
  }

  override suspend fun checkAuthenticationCode(code: String) {
    gateway.execute(TdApi.CheckAuthenticationCode(code))
  }

  override suspend fun checkAuthenticationPassword(password: String) {
    gateway.execute(TdApi.CheckAuthenticationPassword(password))
  }

  override suspend fun registerUser(firstName: String, lastName: String) {
    gateway.execute(TdApi.RegisterUser().apply {
      this.firstName = firstName
      this.lastName = lastName
    })
  }

  override suspend fun logout() {
    gateway.logout()
  }

  override suspend fun close() {
    gateway.close()
  }

  private fun mapAuthorizationState(state: TdApi.AuthorizationState): AuthorizationState =
    when (state) {
      is TdApi.AuthorizationStateWaitTdlibParameters -> AuthorizationState.Initializing
      is TdApi.AuthorizationStateWaitPhoneNumber ->
        AuthorizationState.WaitingForPhoneNumber(state.phoneNumber)
      is TdApi.AuthorizationStateWaitCode ->
        AuthorizationState.WaitingForCode(state.phoneNumber, state.timeout.toLong())
      is TdApi.AuthorizationStateWaitOtherDeviceConfirmation ->
        AuthorizationState.WaitingForOtherDeviceConfirmation
      is TdApi.AuthorizationStateWaitRegistration ->
        AuthorizationState.WaitingForRegistration(state.termsOfService)
      is TdApi.AuthorizationStateWaitPassword ->
        AuthorizationState.WaitingForPassword(state.passwordHint)
      is TdApi.AuthorizationStateReady ->
        AuthorizationState.Ready(TelegramUser(0, null, null, null, null, null))
      is TdApi.AuthorizationStateLoggingOut -> AuthorizationState.LoggingOut
      is TdApi.AuthorizationStateClosing -> AuthorizationState.Closing
      is TdApi.AuthorizationStateClosed -> AuthorizationState.Closed
      else -> AuthorizationState.RecoverableError("Unknown TDLib authorization state")
    }
}
