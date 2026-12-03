package app.cloudvault.android.app.viewmodel

import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.domain.AuthorizationUseCase
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.viewmodel.InitViewModelFactory
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class AuthViewModel @Inject constructor(
  private val authorizationUseCase: AuthorizationUseCase,
) : androidx.lifecycle.ViewModel() {

  val authorizationState: StateFlow<AuthorizationState> = authorizationUseCase.authorizationState

  fun onCredentialsEntered(apiId: String, apiHash: String) {
    viewModelScope.launch {
      val credentials = ApiCredentials(apiId.toLongOrNull() ?: 0L, apiHash)
      authorizationUseCase.setCredentials(credentials)
    }
  }

  fun onInitialize() {
    viewModelScope.launch { authorizationUseCase.initialize() }
  }

  fun onSubmitTdLibParameters(apiId: String, apiHash: String) {
    viewModelScope.launch {
      authorizationUseCase.submitTdLibParameters(
        ApiCredentials(apiId.toLongOrNull() ?: 0L, apiHash)
      )
    }
  }

  fun onCheckCode(code: String) {
    viewModelScope.launch { authorizationUseCase.checkAuthenticationCode(code) }
  }

  fun onCheckPassword(password: String) {
    viewModelScope.launch { authorizationUseCase.checkAuthenticationPassword(password) }
  }

  fun onRegister(firstName: String, lastName: String) {
    viewModelScope.launch { authorizationUseCase.registerUser(firstName, lastName) }
  }

  fun onLogout() {
    viewModelScope.launch { authorizationUseCase.logout() }
  }

  class Factory @Inject constructor(
    private val useCase: AuthorizationUseCase,
  ) : InitViewModelFactory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
      return AuthViewModel(useCase) as T
    }
  }
}
