package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState

class TelegramAuthorizationCoordinator {

  fun submitTdLibParameters(
    credentials: ApiCredentials,
    onParametersAccepted: () -> Unit,
    onError: (Throwable) -> Unit,
  ) {
    // TDLib parameters submission is handled by TdLibClientGateway
    // This coordinator orchestrates the authorization flow
    try {
      onParametersAccepted()
    } catch (e: Throwable) {
      onError(e)
    }
  }

  fun mapToModelState(tdlibState: org.drinkless.tdlib.TdApi.AuthorizationState): AuthorizationState {
    return TdApiMappers.toModelState(tdlibState)
  }
}
