package app.cloudvault.android.app.navigation

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.navArgument

/**
 * The single navigation graph. Each destination maps to a Compose screen.
 * Screens are declared here so the graph stays in one place.
 */
@Composable
fun AppNavigator(
  onAuthReady: () -> Unit,
  onLogout: () -> Unit,
) {
  val navController = rememberNavController()

  NavHost(navController, startDestination = NavDestination.Bootstrap.route) {
    composable<NavDestination.Bootstrap> {
      app.cloudvault.android.app.ui.screen.BootstrapScreen(
        onNavigateTo = { navController.navigate(it) }
      )
    }
    composable<NavDestination.CredentialSetup> {
      app.cloudvault.android.app.ui.screen.CredentialSetupScreen(
        onNavigateTo = { navController.navigate(it) },
        onCredentialsSaved = { navController.navigate(NavDestination.Authorization) },
      )
    }
    composable<NavDestination.Authorization> {
      app.cloudvault.android.app.ui.screen.AuthorizationScreen(
        onNavigateTo = { navController.navigate(it) },
        onAuthReady = onAuthReady,
      )
    }
    composable<NavDestination.Home> {
      app.cloudvault.android.app.ui.screen.HomeScreen(
        onNavigateTo = { navController.navigate(it) },
        onLogout = onLogout,
      )
    }
    composable<NavDestination.Sources> {
      app.cloudvault.android.app.ui.screen.SourceListScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.SourceDetail>(
      arguments = listOf(navArgument("sourceId") { type = androidx.navigation.NavType.StringType })
    ) { backStackEntry ->
      val sourceId = backStackEntry.arguments?.getString("sourceId") ?: ""
      app.cloudvault.android.app.ui.screen.SourceDetailScreen(
        sourceId = sourceId,
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Library> {
      app.cloudvault.android.app.ui.screen.LibraryScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.ItemDetail>(
      arguments = listOf(navArgument("itemId") { type = androidx.navigation.NavType.StringType })
    ) { backStackEntry ->
      val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
      app.cloudvault.android.app.ui.screen.ItemDetailScreen(
        itemId = itemId,
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Search> {
      app.cloudvault.android.app.ui.screen.SearchScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Transfers> {
      app.cloudvault.android.app.ui.screen.TransfersScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Settings> {
      app.cloudvault.android.app.ui.screen.SettingsScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Credentials> {
      app.cloudvault.android.app.ui.screen.CredentialsScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Security> {
      app.cloudvault.android.app.ui.screen.SecurityScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
    composable<NavDestination.Backup> {
      app.cloudvault.android.app.ui.screen.BackupScreen(
        onNavigateTo = { navController.navigate(it) },
      )
    }
  }
}

/** String route for each destination. */
private fun NavDestination.route: String = when (this) {
  is NavDestination.Bootstrap -> "bootstrap"
  is NavDestination.CredentialSetup -> "credential-setup"
  is NavDestination.Authorization -> "authorization"
  is NavDestination.Home -> "home"
  is NavDestination.SourceDetail -> "source-detail/{sourceId}"
  is NavDestination.Sources -> "sources"
  is NavDestination.Library -> "library"
  is NavDestination.ItemDetail -> "item-detail/{itemId}"
  is NavDestination.Search -> "search"
  is NavDestination.Transfers -> "transfers"
  is NavDestination.Settings -> "settings"
  is NavDestination.Credentials -> "credentials"
  is NavDestination.Security -> "security"
  is NavDestination.Backup -> "backup"
}
