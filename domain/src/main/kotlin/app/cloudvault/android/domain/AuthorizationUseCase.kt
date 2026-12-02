package app.cloudvault.android.domain

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import kotlinx.coroutines.flow.StateFlow

/**
 * Use case: Telegram authorization lifecycle (login, session restore, logout).
 * Depends only on app-owned models; TDLib is hidden behind the data layer.
 */
interface AuthorizationUseCase {

  /** Current authorization state flow. */
  val authorizationState: StateFlow<AuthorizationState>

  /** Submit API credentials to begin authorization. */
  suspend fun setCredentials(credentials: ApiCredentials)

  /** Initialize TDLib and begin the authorization flow. */
  suspend fun initialize()

  /** Submit TDLib parameters (only after waitTdlibParameters). */
  suspend fun submitTdLibParameters(credentials: ApiCredentials)

  /** Submit a login code. */
  suspend fun checkAuthenticationCode(code: String)

  /** Submit two-factor password. */
  suspend fun checkAuthenticationPassword(password: String)

  /** Complete registration (first/last name). */
  suspend fun registerUser(firstName: String, lastName: String)

  /** Log out and close the TDLib client. */
  suspend fun logout()

  /** Close the TDLib client. */
  suspend fun close()
}
