package app.cloudvault.android.data.repository

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import app.cloudvault.android.domain.AuthorizationUseCase
import app.cloudvault.android.data.gateway.TdLibClientGateway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi

/**
 * Real implementation of [AuthorizationUseCase]. Wraps [TdLibClientGateway]
 * and translates TDLib authorization states into the app-owned model.
 *
 * TDLib is the only Telegram transport; no REST, no Bot API, no custom client.
 *
 * The [authorizationState] flow is cold; ViewModels should call
 * .stateIn(viewModelScope, SharingStarted.WhileSubscribed, initialValue) on it.
 */
class TelegramGatewayRepository(private val gateway: TdLibClientGateway) : AuthorizationUseCase {

  override val authorizationState: Flow<AuthorizationState> = flow {
    gateway.updates.collect { update ->
      if (update is TdApi.UpdateAuthorizationState) {
        emit(mapAuthorizationState(update.authorizationState))
      }
    }
  }

  private var credentials: ApiCredentials? = null

  override suspend fun setCredentials(creds: ApiCredentials) {
    credentials = creds
  }

  override suspend fun initialize() {
    withContext(AppDispatchers.io) {
      gateway.client.send(TdApi.GetAuthorizationState(), { result ->
        if (result is TdApi.AuthorizationState) {
          // Initial state observed; updates continue via the update flow.
        }
      }, { exception ->
        // Swallow — state flow will reflect the real authorization state.
      })
    }
  }

  override suspend fun submitTdLibParameters(creds: ApiCredentials) {
    credentials = creds
    // The coordinator/gateway gates SetTdlibParameters on waitTdlibParameters.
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

  /** Fetch the current Telegram user identity after reaching Ready. */
  suspend fun getMe(): TelegramUser? {
    val result = gateway.execute(TdApi.GetMe())
    return if (result is TdApi.User) {
      TelegramUser(
        id = result.id,
        firstName = result.firstName,
        lastName = result.lastName,
        phoneNumber = result.phoneNumber,
        username = result.username,
        languageCode = result.languageCode,
      )
    } else {
      null
    }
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
      is TdApi.AuthorizationStateWaitEmailAddress ->
        AuthorizationState.WaitingForEmailAddress(null)
      is TdApi.AuthorizationStateWaitEmailCode ->
        AuthorizationState.WaitingForEmailCode(state.emailAddress)
      is TdApi.AuthorizationStateReady ->
        AuthorizationState.Ready(TelegramUser(0, null, null, null, null, null))
      is TdApi.AuthorizationStateLoggingOut -> AuthorizationState.LoggingOut
      is TdApi.AuthorizationStateClosing -> AuthorizationState.Closing
      is TdApi.AuthorizationStateClosed -> AuthorizationState.Closed
      else -> AuthorizationState.RecoverableError("Unknown TDLib authorization state")
    }
}
