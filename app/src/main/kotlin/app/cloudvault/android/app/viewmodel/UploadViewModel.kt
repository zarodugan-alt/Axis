package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.data.vault.LocalVault
import app.cloudvault.android.domain.TransferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Orchestrates multi-file uploads into a chosen destination source. */
@HiltViewModel
class UploadViewModel @Inject constructor(
  private val transferUseCase: TransferUseCase,
  private val db: AppDatabase,
) : ViewModel() {

  private val _selectedSourceId = MutableStateFlow<String?>(LocalVault.SOURCE_ID)
  val selectedSourceId: StateFlow<String?> = _selectedSourceId.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  fun ensureLocalVault() {
    viewModelScope.launch { runCatching { LocalVault.ensure(db) } }
  }

  fun selectSource(sourceId: String) {
    _selectedSourceId.value = sourceId
  }

  /** Uploads every picked URI sequentially; reports success when all queued. */
  fun uploadAll(uris: List<String>, caption: String?, onDone: (Boolean) -> Unit) {
    val sourceId = _selectedSourceId.value
    if (sourceId == null || uris.isEmpty()) {
      onDone(false)
      return
    }
    viewModelScope.launch {
      _busy.value = true
      var failures = 0
      uris.forEach { uri ->
        runCatching { transferUseCase.uploadFromUri(sourceId, uri, caption?.takeIf { it.isNotBlank() }) }
          .onFailure { failures++ }
      }
      _busy.value = false
      _message.value = when {
        failures == 0 -> "Queued ${uris.size} upload(s)"
        failures == uris.size -> "Uploads failed — check the destination and try again"
        else -> "${uris.size - failures} queued, $failures failed"
      }
      onDone(failures == 0)
    }
  }
}
