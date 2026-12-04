package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.domain.SourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
  private val sourceUseCase: SourceUseCase,
) : ViewModel() {

  fun onCreateSource(title: String, description: String?) {
    viewModelScope.launch {
      sourceUseCase.createStorageSource(title, description)
    }
  }

  fun onConnectSource(identifier: String) {
    viewModelScope.launch {
      sourceUseCase.connectSource(identifier)
    }
  }

  class Factory @Inject constructor(
    private val useCase: SourceUseCase,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return HomeViewModel(useCase) as T
    }
  }
}
