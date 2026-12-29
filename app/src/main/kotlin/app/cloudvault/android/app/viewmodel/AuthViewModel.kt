package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.CredentialValidationResult
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import app.cloudvault.android.domain.AuthorizationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Drives the real Telegram authorization flow. */
@HiltViewModel
class AuthViewModel @Inject constructor(
  private val authorizationUseCase: AuthorizationUseCase,
  private val credentialsStore: TelegramCredentialsStore,
) : ViewModel() {

  val authorizationState: StateFlow<AuthorizationState> =
    authorizationUseCase.authorizationState.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = AuthorizationState.MissingApiCredentials,
    )

  private val _hasStoredCredentials = MutableStateFlow(false)
  val hasStoredCredentials: StateFlow<Boolean> = _hasStoredCredentials.asStateFlow()

  private val _maskedHash = MutableStateFlow<String?>(null)
  val maskedHash: StateFlow<String?> = _maskedHash.asStateFlow()

  private val _error = MutableStateFlow<String?>(null)
  val error: StateFlow<String?> = _error.asStateFlow()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  init {
    viewModelScope.launch {
      credentialsStore.hasStoredCredentialsFlow.collect { _hasStoredCredentials.value = it }
    }
    viewModelScope.launch {
      val stored = runCatching { authorizationUseCase.loadStoredCredentials() }.getOrNull()
      _maskedHash.value = stored?.maskedHash()
    }
    viewModelScope.launch {
      authorizationUseCase.authorizationState.collect { state ->
        _error.value = (state as? AuthorizationState.RecoverableError)?.message
      }
    }
  }

  /** Called from BootstrapScreen to resume a stored session. */
  fun bootstrap() {
    viewModelScope.launch {
      val stored = runCatching { authorizationUseCase.loadStoredCredentials() }.getOrNull()
      _maskedHash.value = stored?.maskedHash()
      if (stored != null) {
        _busy.value = true
        runCatching { authorizationUseCase.initialize() }
        _busy.value = false
      }
    }
  }

  fun onCredentialsEntered(apiId: String, apiHash: String, onDone: (String?) -> Unit) {
    val credentials = ApiCredentials(apiId.trim().toLongOrNull() ?: 0L, apiHash.trim())
    when (val validation = TelegramCredentialsStore.validateCredentials(credentials)) {
      is CredentialValidationResult.Invalid -> onDone(validation.reason)
      CredentialValidationResult.Valid -> {
        viewModelScope.launch {
          _busy.value = true
          runCatching { authorizationUseCase.setCredentials(credentials) }
            .onSuccess {
              _maskedHash.value = credentials.maskedHash()
              _error.value = null
              onDone(null)
            }
            .onFailure { onDone(it.message ?: "Could not save credentials") }
          _busy.value = false
        }
      }
    }
  }

  fun onSubmitPhone(phone: String) {
    if (phone.isBlank()) return
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.submitPhoneNumber(normalizePhone(phone))
      _busy.value = false
    }
  }

  fun onRequestQrCode() {
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.requestQrCodeAuthentication()
      _busy.value = false
    }
  }

  fun onCancelQrCode() {
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.cancelQrCodeAuthentication()
      _busy.value = false
    }
  }

  fun onResendCode() {
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.resendAuthenticationCode()
      _busy.value = false
    }
  }

  fun onSubmitCode(code: String) {
    if (code.isBlank()) return
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.checkAuthenticationCode(code.trim())
      _busy.value = false
    }
  }

  fun onSubmitPassword(password: String) {
    if (password.isBlank()) return
    viewModelScope.launch {
      _busy.value = true
      authorizationUseCase.checkAuthenticationPassword(password)
      _busy.value = false
    }
  }

  fun onSubmitEmail(email: String) {
    if (email.isBlank()) return
    viewModelScope.launch { authorizationUseCase.submitEmailAddress(email.trim()) }
  }

  fun onSubmitEmailCode(code: String) {
    if (code.isBlank()) return
    viewModelScope.launch { authorizationUseCase.checkEmailCode(code.trim()) }
  }

  fun onRegister(firstName: String, lastName: String) {
    viewModelScope.launch { authorizationUseCase.registerUser(firstName.trim(), lastName.trim()) }
  }

  fun onRetry() {
    viewModelScope.launch {
      _error.value = null
      _busy.value = true
      authorizationUseCase.initialize()
      _busy.value = false
    }
  }

  fun onLogout() {
    viewModelScope.launch { authorizationUseCase.logout() }
  }

  fun clearError() {
    _error.value = null
  }

  /** Normalizes common local formats into E.164-ish input TDLib accepts. */
  private fun normalizePhone(input: String): String {
    val trimmed = input.trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
    return if (trimmed.startsWith("+")) trimmed else "+$trimmed"
  }
}
