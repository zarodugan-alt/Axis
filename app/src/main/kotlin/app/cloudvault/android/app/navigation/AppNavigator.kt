package app.cloudvault.android.app.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.cloudvault.android.app.ui.screen.AuthorizationScreen
import app.cloudvault.android.app.ui.screen.BootstrapScreen
import app.cloudvault.android.app.ui.screen.ChannelDetailScreen
import app.cloudvault.android.app.ui.screen.ChannelsScreen
import app.cloudvault.android.app.ui.screen.CreateChannelSheet
import app.cloudvault.android.app.ui.screen.CredentialSetupScreen
import app.cloudvault.android.app.ui.screen.CredentialsScreen
import app.cloudvault.android.app.ui.screen.MODE_CONNECT
import app.cloudvault.android.app.ui.screen.MODE_CREATE
import app.cloudvault.android.app.ui.screen.FeedScreen
import app.cloudvault.android.app.ui.screen.FolderDetailScreen
import app.cloudvault.android.app.ui.screen.ItemDetailScreen
import app.cloudvault.android.app.ui.screen.LibraryScreen
import app.cloudvault.android.app.ui.screen.SearchScreen
import app.cloudvault.android.app.ui.screen.TagScreen
import app.cloudvault.android.app.ui.screen.SecurityScreen
import app.cloudvault.android.app.ui.screen.SettingsScreen
import app.cloudvault.android.app.ui.screen.TransfersScreen
import app.cloudvault.android.app.ui.screen.UploadScreen
import app.cloudvault.android.app.ui.shell.ShellTab
import app.cloudvault.android.app.ui.shell.ShellTransferRibbon
import app.cloudvault.android.app.ui.shell.VaultBottomBar
import app.cloudvault.android.app.ui.shell.VaultTopBar as ShellTopBar
import app.cloudvault.android.app.viewmodel.ChannelsViewModel
import app.cloudvault.android.app.viewmodel.SettingsViewModel
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthorizationState

/**
 * Single navigation graph with a persistent media-style shell:
 * top bar + tab content + bottom navigation, plus full-screen sub-routes.
 */
@Composable
fun AppNavigator() {
  val navController = rememberNavController()

  NavHost(
    navController = navController,
    startDestination = NavDestination.Bootstrap.route,
    enterTransition = { fadeIn(tween(180)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(220)) },
    exitTransition = { fadeOut(tween(140)) },
    popEnterTransition = { fadeIn(tween(180)) },
    popExitTransition = { fadeOut(tween(140)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) },
  ) {
    composable(NavDestination.Bootstrap.route) {
      BootstrapScreen(
        onReady = {
          navController.navigate(NavDestination.Shell.route) {
            popUpTo(NavDestination.Bootstrap.route) { inclusive = true }
          }
        },
        onNeedsCredentials = { navController.navigate(NavDestination.CredentialSetup.route) },
        onNeedsAuthorization = { navController.navigate(NavDestination.Authorization.route) },
      )
    }

    composable(NavDestination.CredentialSetup.route) {
      CredentialSetupScreen(
        onBack = { navController.popBackStack() },
        onCredentialsSaved = {
          navController.navigate(NavDestination.Authorization.route) {
            popUpTo(NavDestination.Bootstrap.route) { inclusive = true }
          }
        },
      )
    }

    composable(NavDestination.Authorization.route) {
      AuthorizationScreen(
        onAuthenticated = {
          navController.navigate(NavDestination.Shell.route) {
            popUpTo(0) { inclusive = true }
          }
        },
        onBack = {
          navController.navigate(NavDestination.Shell.route) {
            popUpTo(0) { inclusive = true }
          }
        },
      )
    }

    composable(NavDestination.Shell.route) {
      MainShell(
        onOpenItem = { id -> navController.navigate("item/${Uri.encode(id)}") },
        onOpenChannel = { id -> navController.navigate("channel/${Uri.encode(id)}") },
        onOpenFolder = { id -> navController.navigate("folder/${Uri.encode(id)}") },
        onOpenTag = { id -> navController.navigate("tag/${Uri.encode(id)}") },
        onOpenSearch = { navController.navigate(NavDestination.Search.route) },
        onOpenSettings = { navController.navigate(NavDestination.Settings.route) },
        onUpload = { navController.navigate("upload") },
        onCreateChannel = { navController.navigate(NavDestination.CredentialSetup.route) },
        onLoggedOut = {
          navController.navigate(NavDestination.Bootstrap.route) { popUpTo(0) { inclusive = true } }
        },
      )
    }

    composable(NavDestination.Search.route) {
      SearchScreen(
        onOpenItem = { id -> navController.navigate("item/${Uri.encode(id)}") },
        onBack = { navController.popBackStack() },
      )
    }

    composable(
      route = "item/{itemId}",
      arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
    ) { entry ->
      ItemDetailScreen(
        itemId = entry.arguments?.getString("itemId").orEmpty(),
        onBack = { navController.popBackStack() },
      )
    }

    composable(
      route = "channel/{sourceId}",
      arguments = listOf(navArgument("sourceId") { type = NavType.StringType }),
    ) { entry ->
      val sourceId = entry.arguments?.getString("sourceId").orEmpty()
      ChannelDetailScreen(
        sourceId = sourceId,
        onBack = { navController.popBackStack() },
        onOpenItem = { id -> navController.navigate("item/${Uri.encode(id)}") },
        onUpload = { navController.navigate("upload?sourceId=${Uri.encode(sourceId)}") },
        onSearch = { navController.navigate(NavDestination.Search.route) },
      )
    }

    composable(
      route = "folder/{folderId}",
      arguments = listOf(navArgument("folderId") { type = NavType.StringType }),
    ) { entry ->
      FolderDetailScreen(
        folderId = entry.arguments?.getString("folderId").orEmpty(),
        onBack = { navController.popBackStack() },
        onOpenItem = { id -> navController.navigate("item/${Uri.encode(id)}") },
      )
    }

    composable(
      route = "tag/{tagId}",
      arguments = listOf(navArgument("tagId") { type = NavType.StringType }),
    ) { entry ->
      TagScreen(
        tagId = entry.arguments?.getString("tagId").orEmpty(),
        onBack = { navController.popBackStack() },
        onOpenItem = { id -> navController.navigate("item/${Uri.encode(id)}") },
      )
    }

    composable(
      route = "upload?sourceId={sourceId}",
      arguments = listOf(
        navArgument("sourceId") { type = NavType.StringType; defaultValue = "" },
      ),
    ) { entry ->
      UploadScreen(
        initialSourceId = entry.arguments?.getString("sourceId")?.takeIf { it.isNotBlank() },
        onBack = { navController.popBackStack() },
        onStarted = {
          navController.popBackStack(NavDestination.Shell.route, inclusive = false)
        },
      )
    }

    composable(NavDestination.Transfers.route) {
      ShellScaffold(title = "Transfers", onBack = { navController.popBackStack() }) {
        TransfersScreen()
      }
    }

    composable(NavDestination.Settings.route) {
      SettingsScreen(
        onEditCredentials = { navController.navigate(NavDestination.Credentials.route) },
        onOpenSecurity = { navController.navigate(NavDestination.Security.route) },
        onOpenTransfers = { navController.navigate(NavDestination.Transfers.route) },
        onLoggedOut = {
          navController.navigate(NavDestination.Bootstrap.route) { popUpTo(0) { inclusive = true } }
        },
      )
    }

    composable(NavDestination.Credentials.route) {
      CredentialsScreen(
        onBack = { navController.popBackStack() },
        onEditCredentials = { navController.navigate(NavDestination.CredentialSetup.route) },
        onLoggedOut = {
          navController.navigate(NavDestination.Bootstrap.route) { popUpTo(0) { inclusive = true } }
        },
      )
    }

    composable(NavDestination.Security.route) {
      SecurityScreen(onBack = { navController.popBackStack() })
    }
  }
}

/** Wraps a sub-screen with a title bar for standalone routes. */
@Composable
private fun ShellScaffold(
  title: String,
  onBack: () -> Unit,
  content: @Composable () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(VaultColors.Canvas)) {
    app.cloudvault.android.core.designsystem.component.VaultTopBar(title = title, onBack = onBack)
    content()
  }
}

/**
 * The persistent app shell: media-style top bar, tab content, bottom navigation,
 * and a floating transfer ribbon.
 */
@Composable
private fun MainShell(
  onOpenItem: (String) -> Unit,
  onOpenChannel: (String) -> Unit,
  onOpenFolder: (String) -> Unit,
  onOpenTag: (String) -> Unit,
  onOpenSearch: () -> Unit,
  onOpenSettings: () -> Unit,
  onUpload: () -> Unit,
  onCreateChannel: () -> Unit,
  onLoggedOut: () -> Unit,
) {
  var tab by remember { mutableStateOf(ShellTab.FEED) }
  var channelSheetMode by remember { mutableStateOf<Int?>(null) }
  val authViewModel: app.cloudvault.android.app.viewmodel.AuthViewModel = hiltViewModel()
  val settingsViewModel: SettingsViewModel = hiltViewModel()
  val channelsViewModel: ChannelsViewModel = hiltViewModel()
  val auth by settingsViewModel.authState.collectAsState()
  val authState by authViewModel.authorizationState.collectAsState()
  val sources by channelsViewModel.sources.collectAsState()

  val ready = (authState as? AuthorizationState.Ready) ?: (auth as? AuthorizationState.Ready)
  val accountName = ready?.telegramUser?.let { user ->
    listOfNotNull(user.firstName, user.lastName).joinToString(" ").ifBlank { "Telegram" }
  } ?: "Local vault"
  val syncLabel = when {
    ready != null && sources.isNotEmpty() -> "Synced · ${sources.size} channel${if (sources.size == 1) "" else "s"}"
    ready != null -> "Signing in…"
    else -> "Local vault · offline ready"
  }

  Box(modifier = Modifier.fillMaxSize().background(VaultColors.Canvas)) {
    Column(modifier = Modifier.fillMaxSize()) {
      ShellTopBar(
        syncLabel = syncLabel,
        syncOnline = ready != null,
        onSearch = onOpenSearch,
        onUpload = onUpload,
        onAvatar = { tab = ShellTab.SETTINGS },
        accountLabel = accountName,
      )
      Box(modifier = Modifier.weight(1f)) {
        when (tab) {
          ShellTab.FEED -> FeedScreen(
            onOpenItem = onOpenItem,
            onUpload = onUpload,
          )
          ShellTab.CHANNELS -> ChannelsScreen(
            onOpenChannel = onOpenChannel,
            onCreateChannel = { channelSheetMode = MODE_CREATE },
            onConnectChannel = { channelSheetMode = MODE_CONNECT },
          )
          ShellTab.LIBRARY -> LibraryScreen(
            onOpenFolder = onOpenFolder,
            onOpenTag = onOpenTag,
            onOpenChannel = onOpenChannel,
          )
          ShellTab.TRANSFERS -> TransfersScreen()
          ShellTab.SETTINGS -> SettingsScreen(
            onEditCredentials = onOpenSettings,
            onOpenSecurity = onOpenSettings,
            onOpenTransfers = { tab = ShellTab.TRANSFERS },
            onLoggedOut = onLoggedOut,
          )
        }
      }
    }

    Column(
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      ShellTransferRibbon(
        onOpenTransfers = { tab = ShellTab.TRANSFERS },
        modifier = Modifier.padding(bottom = 10.dp),
      )
      VaultBottomBar(
        selected = tab,
        onSelect = { tab = it },
        onUpload = onUpload,
      )
    }

    channelSheetMode?.let { sheetMode ->
      CreateChannelSheet(
        initialMode = sheetMode,
        onDismiss = { channelSheetMode = null },
        onCreate = { title, description, done -> channelsViewModel.createChannel(title, description, done) },
        onConnect = { identifier, done -> channelsViewModel.connect(identifier, done) },
      )
    }
  }
}
