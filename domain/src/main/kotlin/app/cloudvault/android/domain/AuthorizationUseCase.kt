package app.cloudvault.android.domain

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import kotlinx.coroutines.flow.Flow

/**
 * Use case: Telegram authorization lifecycle (login, session restore, logout).
 * Depends only on app-owned models; TDLib is hidden behind the data layer.
 */
interface AuthorizationUseCase {

  /** Current authorization state flow. */
  val authorizationState: Flow<AuthorizationState>

  /** Submit API credentials to begin authorization. */
  suspend fun setCredentials(credentials: ApiCredentials)

  /** Load encrypted stored credentials if present. */
  suspend fun loadStoredCredentials(): ApiCredentials?

  /** Clear stored API credentials. */
  suspend fun clearStoredCredentials()

  /** Initialize TDLib and begin the authorization flow. */
  suspend fun initialize()

  /** Submit TDLib parameters (only after waitTdlibParameters). */
  suspend fun submitTdLibParameters(credentials: ApiCredentials)

  /** Submit phone number to request a login code. */
  suspend fun submitPhoneNumber(phoneNumber: String)

  /** Submit email address when Telegram requests email login setup. */
  suspend fun submitEmailAddress(emailAddress: String)

  /** Submit email verification code. */
  suspend fun checkEmailCode(code: String)

  /** Request the next available login-code delivery method after TDLib's timeout. */
  suspend fun resendAuthenticationCode()

  /** Start Telegram's QR login flow using an already signed-in Telegram session. */
  suspend fun requestQrCodeAuthentication()

  /** Abandon an unapproved QR login and restart at phone entry. */
  suspend fun cancelQrCodeAuthentication()

  /** Submit a login code. */
  suspend fun checkAuthenticationCode(code: String)

  /** Submit two-factor password. */
  suspend fun checkAuthenticationPassword(password: String)

  /** Complete registration (first/last name). */
  suspend fun registerUser(firstName: String, lastName: String)

  /** Log out and close the TDLib client. */
  suspend fun logout()

  /** Erase all local databases, cache, and stored credentials. */
  suspend fun eraseAllLocalData()

  /** Close the TDLib client. */
  suspend fun close()
}
