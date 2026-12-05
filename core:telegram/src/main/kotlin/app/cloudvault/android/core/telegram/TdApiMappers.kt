package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import org.drinkless.tdlib.TdApi

object TdApiMappers {

  fun toModelState(state: TdApi.AuthorizationState): AuthorizationState {
    return when (state) {
      is TdApi.AuthorizationState.WaitingTdlibParameters ->
        AuthorizationState.WaitingEncryptionKey
      is TdApi.AuthorizationState.WaitingPhoneNumber ->
        AuthorizationState.WaitingPhoneNumber(state.phoneNumber)
      is TdApi.AuthorizationState.WaitingCode ->
        AuthorizationState.WaitingCode(null, state.isRegistered)
      is TdApi.AuthorizationState.WaitingPassword ->
        AuthorizationState.WaitingPassword(state.passwordHint)
      is TdApi.AuthorizationState.Ready ->
        AuthorizationState.Ready
      is TdApi.AuthorizationState.Closed ->
        AuthorizationState.Closed
      is TdApi.AuthorizationState.LoggingOut ->
        AuthorizationState.LoggedOut
      else -> AuthorizationState.LoggedOut
    }
  }

  fun toTdLibParameters(credentials: ApiCredentials): TdApi.TdlibParameters {
    return TdApi.TdlibParameters(
      apiId = credentials.apiId.toInt(),
      apiHash = credentials.apiHash,
      deviceModel = "CloudVault Android",
      systemVersion = "1.0",
      applicationVersion = "1.0.0",
      systemLanguageCode = "en",
      useMessageDatabase = true,
      useSecretChats = false,
      useTestDc = false,
      databaseDirectory = "",
      filesDirectory = "",
      ignoreFileNames = false,
      databaseEncryptionKey = ByteArray(0),
    )
  }
}
