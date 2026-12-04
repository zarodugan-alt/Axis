package app.cloudvault.android.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.cloudvault.android.app.ui.screen.AuthorizationScreen
import app.cloudvault.android.app.ui.screen.BackupScreen
import app.cloudvault.android.app.ui.screen.BootstrapScreen
import app.cloudvault.android.app.ui.screen.CredentialSetupScreen
import app.cloudvault.android.app.ui.screen.CredentialsScreen
import app.cloudvault.android.app.ui.screen.HomeScreen
import app.cloudvault.android.app.ui.screen.ItemDetailScreen
import app.cloudvault.android.app.ui.screen.LibraryScreen
import app.cloudvault.android.app.ui.screen.SearchScreen
import app.cloudvault.android.app.ui.screen.SecurityScreen
import app.cloudvault.android.app.ui.screen.SettingsScreen
import app.cloudvault.android.app.ui.screen.SourceDetailScreen
import app.cloudvault.android.app.ui.screen.SourceListScreen
import app.cloudvault.android.app.ui.screen.TransfersScreen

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
  val navigateTo: (NavDestination) -> Unit = { dest ->
    navController.navigate(dest.route)
  }

  NavHost(navController = navController, startDestination = NavDestination.Bootstrap.route) {
    composable("bootstrap") {
      BootstrapScreen(onNavigateTo = navigateTo)
    }
    composable("credential-setup") {
      CredentialSetupScreen(
        onNavigateTo = navigateTo,
        onCredentialsSaved = { navigateTo(NavDestination.Authorization) },
      )
    }
    composable("authorization") {
      AuthorizationScreen(
        onNavigateTo = navigateTo,
        onAuthReady = onAuthReady,
      )
    }
    composable("home") {
      HomeScreen(
        onNavigateTo = navigateTo,
        onLogout = onLogout,
      )
    }
    composable("sources") {
      SourceListScreen(onNavigateTo = navigateTo)
    }
    composable(
      route = "source-detail?sourceId={sourceId}",
      arguments = listOf(
        navArgument("sourceId") {
          type = NavType.StringType
          defaultValue = ""
        },
      ),
    ) { backStackEntry ->
      val sourceId = backStackEntry.arguments?.getString("sourceId") ?: ""
      SourceDetailScreen(
        sourceId = sourceId,
        onNavigateTo = navigateTo,
      )
    }
    composable("library") {
      LibraryScreen(onNavigateTo = navigateTo)
    }
    composable(
      route = "item-detail/{itemId}",
      arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
    ) { backStackEntry ->
      val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
      ItemDetailScreen(
        itemId = itemId,
        onNavigateTo = navigateTo,
      )
    }
    composable("search") {
      SearchScreen(onNavigateTo = navigateTo)
    }
    composable("transfers") {
      TransfersScreen(onNavigateTo = navigateTo)
    }
    composable("settings") {
      SettingsScreen(
        onNavigateTo = navigateTo,
        onLogout = onLogout,
      )
    }
    composable("credentials") {
      CredentialsScreen(onNavigateTo = navigateTo)
    }
    composable("security") {
      SecurityScreen(onNavigateTo = navigateTo)
    }
    composable("backup") {
      BackupScreen(onNavigateTo = navigateTo)
    }
  }
}

/** String route for each destination. */
private val NavDestination.route: String
  get() = when (this) {
    is NavDestination.Bootstrap -> "bootstrap"
    is NavDestination.CredentialSetup -> "credential-setup"
    is NavDestination.Authorization -> "authorization"
    is NavDestination.Home -> "home"
    is NavDestination.SourceDetail -> "source-detail?sourceId=${Uri.encode(sourceId)}"
    is NavDestination.Sources -> "sources"
    is NavDestination.Library -> "library"
    is NavDestination.ItemDetail -> "item-detail/${Uri.encode(itemId)}"
    is NavDestination.Search -> "search"
    is NavDestination.Transfers -> "transfers"
    is NavDestination.Settings -> "settings"
    is NavDestination.Credentials -> "credentials"
    is NavDestination.Security -> "security"
    is NavDestination.Backup -> "backup"
  }
