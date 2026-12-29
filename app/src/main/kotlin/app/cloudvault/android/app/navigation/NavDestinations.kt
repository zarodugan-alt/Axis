package app.cloudvault.android.app.navigation

/**
 * Type-safe navigation destinations for CloudVault.
 *
 * Routes are defined here and consumed by [AppNavigator]; all state lives in
 * ViewModels so process death never loses user intent.
 */
sealed class NavDestination(val route: String) {
  /** Launch screen: restores a session or routes into the shell. */
  data object Bootstrap : NavDestination("bootstrap")

  /** Telegram API credentials (BYOK). */
  data object CredentialSetup : NavDestination("credential-setup")

  /** Phone / code / 2FA / email authorization flow. */
  data object Authorization : NavDestination("authorization")

  /** Persistent shell with the five tabs. */
  data object Shell : NavDestination("shell")

  /** Instant search. */
  data object Search : NavDestination("search")

  /** Transfer queue as a standalone screen. */
  data object Transfers : NavDestination("transfers")

  /** Settings hub. */
  data object Settings : NavDestination("settings")

  /** Credential management. */
  data object Credentials : NavDestination("credentials")

  /** Security center. */
  data object Security : NavDestination("security")
}
