package app.cloudvault.android.app.viewmodel

import app.cloudvault.android.domain.SourceUseCase
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.viewmodel.InitViewModelFactory
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeViewModel @Inject constructor(
  private val sourceUseCase: SourceUseCase,
) : androidx.lifecycle.ViewModel() {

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
  ) : InitViewModelFactory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
      return HomeViewModel(useCase) as T
    }
  }
}
