package app.cloudvault.android.app.navigation

/**
 * Type-safe navigation destinations for CloudVault.
 *
 * Routes are defined here and used by [AppNavigator]. All navigation is
 * handled through Navigation Compose; TDLib/Room logic lives in ViewModels.
 */
sealed class NavDestination {
  object Bootstrap : NavDestination()
  object CredentialSetup : NavDestination()
  object Authorization : NavDestination()
  object Home : NavDestination()
  data class SourceDetail(val sourceId: String = "") : NavDestination()
  object Sources : NavDestination()
  object Library : NavDestination()
  data class ItemDetail(val itemId: String) : NavDestination()
  object Search : NavDestination()
  object Transfers : NavDestination()
  object Settings : NavDestination()
  object Credentials : NavDestination()
  object Security : NavDestination()
  object Backup : NavDestination()
}
