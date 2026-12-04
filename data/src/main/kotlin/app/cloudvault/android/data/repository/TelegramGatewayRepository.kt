package app.cloudvault.android.data.repository

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import app.cloudvault.android.core.telegram.TdApiMappers
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.domain.AuthorizationUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi

/**
 * Real implementation of [AuthorizationUseCase]. Wraps [TdLibClientGateway]
 * and translates TDLib authorization states into the app-owned model.
 */
class TelegramGatewayRepository(
  private val gateway: TdLibClientGateway,
  private val mappers: TdApiMappers = TdApiMappers(),
) : AuthorizationUseCase {

  override val authorizationState: Flow<AuthorizationState> = flow {
    gateway.updates.collect { update ->
      if (update is TdApi.UpdateAuthorizationState) {
        emit(mappers.toAuthorizationState(update.authorizationState))
      }
    }
  }

  private var credentials: ApiCredentials? = null

  override suspend fun setCredentials(credentials: ApiCredentials) {
    this.credentials = credentials
  }

  override suspend fun initialize() {
    withContext(AppDispatchers.io) {
      gateway.client.send(
        TdApi.GetAuthorizationState(),
        Client.ResultHandler { _ -> },
        Client.ExceptionHandler { _ -> },
      )
    }
  }

  override suspend fun submitTdLibParameters(credentials: ApiCredentials) {
    this.credentials = credentials
  }

  override suspend fun checkAuthenticationCode(code: String) {
    gateway.execute(TdApi.CheckAuthenticationCode(code))
  }

  override suspend fun checkAuthenticationPassword(password: String) {
    gateway.execute(TdApi.CheckAuthenticationPassword(password))
  }

  override suspend fun registerUser(firstName: String, lastName: String) {
    gateway.execute(TdApi.RegisterUser(firstName, lastName, false))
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
    return mappers.toTelegramUser(result)
  }
}
