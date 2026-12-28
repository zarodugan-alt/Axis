package app.cloudvault.android.data.repository

import android.content.Context
import android.os.Build
import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.core.database.entity.WorkspaceEntity
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.TelegramUser
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import app.cloudvault.android.core.telegram.TdApiMappers
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.gateway.TdLibException
import app.cloudvault.android.data.workspace.AppWorkspace
import app.cloudvault.android.domain.AuthorizationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.cloudvault.android.data.cache.VaultCacheManager
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.Locale

/**
 * Production implementation of [AuthorizationUseCase].
 *
 * Drives the full TDLib authorization state machine:
 * - Persists/loads Keystore-encrypted API credentials via [TelegramCredentialsStore]
 * - Submits [TdApi.SetTdlibParameters] with app-private directories and an
 *   encrypted database key whenever TDLib emits `AuthorizationStateWaitTdlibParameters`
 * - Handles phone, SMS/Telegram code, 2FA password, email verification, registration
 * - Fetches `GetMe` on `AuthorizationStateReady` and ensures `workspace-1` exists in Room
 */
class TelegramGatewayRepository(
  private val context: Context,
  private val scope: CoroutineScope,
  private val gateway: TdLibClientGateway,
  private val workspaceDao: WorkspaceDao,
  private val db: AppDatabase,
  private val mappers: TdApiMappers = TdApiMappers(),
) : AuthorizationUseCase {

  private val _state = MutableStateFlow<AuthorizationState>(AuthorizationState.MissingApiCredentials)
  override val authorizationState: Flow<AuthorizationState> = _state.asStateFlow()

  @Volatile private var cachedCredentials: ApiCredentials? = null
  @Volatile private var parametersSubmittedForCurrentClient: Boolean = false

  init {
    scope.launch(AppDispatchers.io) {
      val stored = loadStoredCredentials()
      if (stored != null) {
        cachedCredentials = stored
        ensureDefaultWorkspace(0L, null)
      } else {
        _state.value = AuthorizationState.MissingApiCredentials
        ensureDefaultWorkspace(0L, null)
      }
    }

    scope.launch(AppDispatchers.io) {
      gateway.updates.collect { update ->
        if (update is TdApi.UpdateAuthorizationState) {
          handleTdAuthorizationState(update.authorizationState)
        }
      }
    }
  }

  private suspend fun ensureDefaultWorkspace(telegramUserId: Long, displayName: String?) {
    AppWorkspace.ensure(db)
    val existing = workspaceDao.findById(AppWorkspace.WORKSPACE_ID)
    val now = System.currentTimeMillis()
    if (existing == null) {
      workspaceDao.insert(
        WorkspaceEntity(
          localWorkspaceId = AppWorkspace.WORKSPACE_ID,
          telegramUserId = telegramUserId,
          credentialProfileId = "default",
          displayName = displayName ?: "Telegram Files",
          createdAt = now,
          updatedAt = now,
        ),
      )
    } else if (telegramUserId != 0L && existing.telegramUserId != telegramUserId) {
      workspaceDao.insert(
        existing.copy(
          telegramUserId = telegramUserId,
          displayName = displayName ?: existing.displayName,
          updatedAt = now,
        ),
      )
    }
  }

  private suspend fun handleTdAuthorizationState(tdState: TdApi.AuthorizationState) {
    when (tdState) {
      is TdApi.AuthorizationStateWaitTdlibParameters -> {
        _state.value = AuthorizationState.Initializing
        val creds = cachedCredentials ?: loadStoredCredentials()
        if (creds == null) {
          _state.value = AuthorizationState.MissingApiCredentials
        } else if (!parametersSubmittedForCurrentClient) {
          parametersSubmittedForCurrentClient = true
          submitTdLibParameters(creds)
        }
      }
      is TdApi.AuthorizationStateReady -> {
        val user = runCatching { getMe() }.getOrNull() ?: TelegramUser(
          id = 0L,
          firstName = "Telegram",
          lastName = "Account",
          phoneNumber = null,
          username = null,
          languageCode = Locale.getDefault().language,
        )
        val fullName = listOfNotNull(user.firstName, user.lastName).joinToString(" ").ifBlank { null }
        ensureDefaultWorkspace(user.id, fullName)
        _state.value = AuthorizationState.Ready(user)
      }
      is TdApi.AuthorizationStateClosed -> {
        parametersSubmittedForCurrentClient = false
        val creds = cachedCredentials ?: loadStoredCredentials()
        _state.value = if (creds == null) {
          AuthorizationState.MissingApiCredentials
        } else {
          AuthorizationState.Closed
        }
      }
      else -> {
        _state.value = mappers.toAuthorizationState(tdState)
      }
    }
  }

  override suspend fun loadStoredCredentials(): ApiCredentials? = withContext(AppDispatchers.io) {
    val store = TelegramCredentialsStore.init(context)
    store.loadCredentials()?.also { cachedCredentials = it }
  }

  override suspend fun clearStoredCredentials() = withContext(AppDispatchers.io) {
    val store = TelegramCredentialsStore.init(context)
    store.clearCredentials()
    cachedCredentials = null
    _state.value = AuthorizationState.MissingApiCredentials
  }

  override suspend fun setCredentials(credentials: ApiCredentials) {
    withContext(AppDispatchers.io) {
      val store = TelegramCredentialsStore.init(context)
      val validation = store.validate(credentials)
      if (validation is app.cloudvault.android.core.model.CredentialValidationResult.Invalid) {
        _state.value = AuthorizationState.RecoverableError(validation.reason)
        return@withContext
      }
      store.saveCredentials(credentials, "default")
      cachedCredentials = credentials
      parametersSubmittedForCurrentClient = false
      initialize()
    }
  }

  override suspend fun initialize() {
    withContext(AppDispatchers.io) {
      val creds = cachedCredentials ?: loadStoredCredentials()
      if (creds == null) {
        _state.value = AuthorizationState.MissingApiCredentials
        return@withContext
      }
      _state.value = AuthorizationState.Initializing
      runCatching {
        val currentState = gateway.execute(TdApi.GetAuthorizationState())
        handleTdAuthorizationState(currentState)
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Unable to initialize TDLib engine"),
        )
      }
    }
  }

  /** True once the native engine answered at least one request. */
  fun engineAvailable(): Boolean = gateway.engineAvailable

  override suspend fun submitTdLibParameters(credentials: ApiCredentials) {
    withContext(AppDispatchers.io) {
      cachedCredentials = credentials
      val store = TelegramCredentialsStore.init(context)
      val dbKey = store.getOrCreateTdLibDatabaseKey()
      val dbDir = File(context.filesDir, "tdlib_db").apply { mkdirs() }
      // Downloaded media is re-fetchable, so it belongs in the cache where Android
      // may also reclaim it. VaultCacheManager owns eviction and the budget.
      val filesDir = File(context.cacheDir, VaultCacheManager.MEDIA_DIR_NAME).apply { mkdirs() }
      val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android Device" }
      val systemVersion = "Android ${Build.VERSION.RELEASE ?: "14"}"
      val langCode = Locale.getDefault().language.ifBlank { "en" }

      runCatching {
        gateway.execute(
          TdApi.SetTdlibParameters(
            false,
            dbDir.absolutePath,
            filesDir.absolutePath,
            dbKey,
            true,
            true,
            true,
            false,
            credentials.apiId.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt(),
            credentials.apiHash.trim(),
            langCode,
            deviceModel,
            systemVersion,
            "1.0.0",
          ),
        )
      }.onFailure { err ->
        parametersSubmittedForCurrentClient = false
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Rejected API credentials or TDLib parameters"),
        )
      }
    }
  }

  override suspend fun submitPhoneNumber(phoneNumber: String) {
    withContext(AppDispatchers.io) {
      val normalized = phoneNumber.trim()
      if (normalized.isBlank()) return@withContext
      runCatching {
        val settings = TdApi.PhoneNumberAuthenticationSettings(
          false,
          false,
          false,
          false,
          false,
          null,
          emptyArray(),
        )
        gateway.execute(TdApi.SetAuthenticationPhoneNumber(normalized, settings))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Invalid phone number or rate limit"),
        )
      }
    }
  }

  override suspend fun submitEmailAddress(emailAddress: String) {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.SetAuthenticationEmailAddress(emailAddress.trim()))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Failed to submit email address"),
        )
      }
    }
  }

  override suspend fun checkEmailCode(code: String) {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(
          TdApi.CheckAuthenticationEmailCode(
            TdApi.EmailAddressAuthenticationCode(code.trim()),
          ),
        )
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Invalid email verification code"),
        )
      }
    }
  }

  override suspend fun resendAuthenticationCode() {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.ResendAuthenticationCode())
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Telegram could not resend the login code yet"),
        )
      }
    }
  }

  override suspend fun requestQrCodeAuthentication() {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.RequestQrCodeAuthentication(LongArray(0)))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Telegram could not start QR sign-in"),
        )
      }
    }
  }

  override suspend fun cancelQrCodeAuthentication() {
    withContext(AppDispatchers.io) {
      _state.value = AuthorizationState.Initializing
      runCatching { gateway.close() }
      // A QR token belongs to the unauthenticated TDLib session. Delete that
      // temporary session so a fresh client returns to phone-number entry.
      runCatching { File(context.filesDir, "tdlib_db").deleteRecursively() }
      parametersSubmittedForCurrentClient = false
      initialize()
    }
  }

  override suspend fun checkAuthenticationCode(code: String) {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.CheckAuthenticationCode(code.trim()))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Invalid login code"),
        )
      }
    }
  }

  override suspend fun checkAuthenticationPassword(password: String) {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.CheckAuthenticationPassword(password))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Invalid two-factor cloud password"),
        )
      }
    }
  }

  override suspend fun registerUser(firstName: String, lastName: String) {
    withContext(AppDispatchers.io) {
      runCatching {
        gateway.execute(TdApi.RegisterUser(firstName.trim(), lastName.trim(), false))
      }.onFailure { err ->
        _state.value = AuthorizationState.RecoverableError(
          sanitizeError(err, "Registration failed"),
        )
      }
    }
  }

  override suspend fun logout() {
    withContext(AppDispatchers.io) {
      _state.value = AuthorizationState.LoggingOut
      parametersSubmittedForCurrentClient = false
      gateway.logout()
      _state.value = if (cachedCredentials != null) {
        AuthorizationState.Closed
      } else {
        AuthorizationState.MissingApiCredentials
      }
    }
  }

  override suspend fun eraseAllLocalData() {
    withContext(AppDispatchers.io) {
      parametersSubmittedForCurrentClient = false
      runCatching { gateway.close() }
      runCatching { db.clearAllTables() }
      runCatching { AppWorkspace.ensure(db) }
      runCatching { File(context.filesDir, "tdlib_db").deleteRecursively() }
      runCatching { File(context.cacheDir, VaultCacheManager.MEDIA_DIR_NAME).deleteRecursively() }
      runCatching { File(context.filesDir, "staging").deleteRecursively() }
      runCatching { File(context.cacheDir, "exports").deleteRecursively() }
      val store = TelegramCredentialsStore.init(context)
      store.eraseAllPreferences()
      cachedCredentials = null
      ensureDefaultWorkspace(0L, null)
      _state.value = AuthorizationState.MissingApiCredentials
    }
  }

  override suspend fun close() {
    parametersSubmittedForCurrentClient = false
    gateway.close()
  }

  /** Fetch the current Telegram user identity after reaching Ready. */
  suspend fun getMe(): TelegramUser {
    val result = gateway.execute(TdApi.GetMe())
    return mappers.toTelegramUser(result)
  }

  private fun sanitizeError(err: Throwable, fallback: String): String {
    return when (err) {
      is TdLibException -> err.message.ifBlank { fallback }
      else -> err.message?.take(140)?.ifBlank { fallback } ?: fallback
    }
  }
}
