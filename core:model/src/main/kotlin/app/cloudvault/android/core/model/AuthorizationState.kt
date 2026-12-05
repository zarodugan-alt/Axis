package app.cloudvault.android.core.model

sealed class AuthorizationState {
  object LoggedOut : AuthorizationState()
  object WaitingTdlibParameters : AuthorizationState()
  object WaitingEncryptionKey : AuthorizationState()
  data class WaitingPhoneNumber(val phoneNumber: String?) : AuthorizationState()
  data class WaitingCode(val codeInfo: String?, val isRegistered: Boolean) : AuthorizationState()
  data class WaitingPassword(val hint: String?) : AuthorizationState()
  object Ready : AuthorizationState()
  object Closed : AuthorizationState()
}
