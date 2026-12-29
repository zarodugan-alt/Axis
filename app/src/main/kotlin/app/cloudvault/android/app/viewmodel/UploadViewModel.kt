package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.domain.DuplicateUploadException
import app.cloudvault.android.domain.TransferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Current progress for one bounded batch. */
data class UploadBatchProgress(val completed: Int, val total: Int, val failures: Int, val duplicates: Int)

private enum class UploadItemOutcome { QUEUED, DUPLICATE, FAILED }

/** Orchestrates bounded multi-file uploads into a chosen Telegram channel. */
@HiltViewModel
class UploadViewModel @Inject constructor(
  private val transferUseCase: TransferUseCase,
) : ViewModel() {

  private val _selectedSourceId = MutableStateFlow<String?>(null)
  val selectedSourceId: StateFlow<String?> = _selectedSourceId.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  private val _batchProgress = MutableStateFlow<UploadBatchProgress?>(null)
  val batchProgress: StateFlow<UploadBatchProgress?> = _batchProgress.asStateFlow()

  @Volatile private var batchInProgress = false

  fun selectSource(sourceId: String?) {
    _selectedSourceId.value = sourceId
  }

  /** Queues distinct files with bounded concurrency; duplicate content is skipped per destination channel. */
  fun uploadAll(uris: List<String>, caption: String?, onDone: (failedUris: List<String>, queuedCount: Int) -> Unit) {
    if (batchInProgress) return
    val sourceId = _selectedSourceId.value
    val distinctUris = uris.distinct().take(MAX_UPLOAD_BATCH_SIZE)
    if (sourceId == null || distinctUris.isEmpty()) {
      onDone(distinctUris, 0)
      return
    }

    batchInProgress = true
    _busy.value = true
    _batchProgress.value = UploadBatchProgress(completed = 0, total = distinctUris.size, failures = 0, duplicates = 0)
    _message.value = "Preparing ${distinctUris.size} file(s)…"
    viewModelScope.launch {
      var completed = 0
      var failuresSoFar = 0
      var duplicatesSoFar = 0
      try {
        val semaphore = Semaphore(UPLOAD_CONCURRENCY)
        val results = distinctUris.map { uri ->
          async {
            val outcome = semaphore.withPermit {
              try {
                transferUseCase.uploadFromUri(
                  sourceId,
                  uri,
                  caption?.takeIf { it.isNotBlank() },
                )
                UploadItemOutcome.QUEUED
              } catch (cancelled: CancellationException) {
                throw cancelled
              } catch (_: DuplicateUploadException) {
                UploadItemOutcome.DUPLICATE
              } catch (_: Exception) {
                UploadItemOutcome.FAILED
              }
            }
            completed += 1
            if (outcome == UploadItemOutcome.FAILED) failuresSoFar += 1
            if (outcome == UploadItemOutcome.DUPLICATE) duplicatesSoFar += 1
            _batchProgress.value = UploadBatchProgress(
              completed = completed,
              total = distinctUris.size,
              failures = failuresSoFar,
              duplicates = duplicatesSoFar,
            )
            outcome
          }
        }.awaitAll()
        val failed = distinctUris.filterIndexed { index, _ -> results[index] == UploadItemOutcome.FAILED }
        val queued = results.count { it == UploadItemOutcome.QUEUED }
        val duplicates = results.count { it == UploadItemOutcome.DUPLICATE }
        _message.value = when {
          failed.isEmpty() && duplicates == 0 -> "Queued $queued upload(s)"
          failed.isEmpty() -> "Queued $queued · skipped $duplicates duplicate or uncertain file(s); check this channel before retrying"
          queued == 0 && duplicates == 0 -> "All ${failed.size} upload(s) failed. Check the channel and retry."
          else -> "$queued queued · $duplicates duplicate or uncertain file(s) skipped · ${failed.size} failed. Only failed files are left selected."
        }
        onDone(failed, queued)
      } finally {
        batchInProgress = false
        _busy.value = false
      }
    }
  }

  companion object {
    const val MAX_UPLOAD_BATCH_SIZE = 1_000
    private const val UPLOAD_CONCURRENCY = 2
  }
}
