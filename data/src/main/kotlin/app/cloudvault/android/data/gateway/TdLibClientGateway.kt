package app.cloudvault.android.data.gateway

import app.cloudvault.android.core.common.AppDispatchers
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.suspendCancellableContinuation
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Owns exactly one active TDLib [Client] for the active workspace.
 *
 * Design:
 * - Requests are suspend functions; each request registers a
 *   CancellableContinuation keyed by a unique request ID.
 * - TDLib responses arrive via Client.ResultHandler.onResult and resume the
 *   matching continuation (correlation by request ID).
 * - Cancellation removes the continuation so no leaked deferred requests.
 * - Never creates a client per request; one client for the workspace lifetime.
 * - Never logs full request/response objects (they may contain secrets).
 */
class TdLibClientGateway private constructor() {

  private val client: TdApi.Client by lazy {
    TdApi.Client.create(
      updateHandler = ::onTdLibResult,
      updateExceptionHandler = null,
      defaultExceptionHandler = null,
    )
  }

  /** Pending requests: requestId -> continuation. */
  private val pendingRequests = ConcurrentHashMap<Long, CancellableContinuation<TdApi.Object>>()

  private val nextRequestId = AtomicLong(0)

  /** Incoming updates (authorization state, connection, messages, files…). */
  private val _updates = MutableSharedFlow<TdApi.Object>(replay = 0, extraBufferCapacity = 64)
  val updates: SharedFlow<TdApi.Object> = _updates

  /** Last TDLib error, sanitized (no secrets). */
  private val _lastError = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 0)
  val lastError: SharedFlow<String> = _lastError

  companion object {
    @Volatile private var instance: TdLibClientGateway? = null

    fun getInstance(): TdLibClientGateway =
      instance ?: synchronized(this) { instance ?: TdLibClientGateway().also { instance = it } }
  }

  /**
   * Execute a TDLib request as a cancellable suspend function.
   * The TDLib error is mapped into a typed [TdLibException].
   */
  suspend fun <T : TdApi.Object> execute(request: TdApi.Function<T>): T =
    withContext(AppDispatchers.io) {
      suspendCancellableContinuation<TdApi.Object> { continuation ->
        val id = nextRequestId.incrementAndGet()
        pendingRequests[id] = continuation
        continuation.invokeOnCancellation { pendingRequests.remove(id) }
        client.send(request, { result ->
          val cont = pendingRequests.remove(id)
          cont?.resume(result)
        }, { exception ->
          val cont = pendingRequests.remove(id)
          cont?.resumeWithException(TdLibException(exception.message ?: "TDLib request failed"))
        })
      }.let { result ->
        if (result is TdApi.Error) {
          throw TdLibException("${result.code}: ${result.message}", result.code)
        }
        @Suppress("UNCHECKED_CAST")
        result as T
      }
    }

  /**
   * Route an incoming TDLib object to update subscribers and pending request
   * continuations (id == 0 means update; non-zero is a response).
   */
  private fun onTdLibResult(result: TdApi.Object) {
    when (result) {
      is TdApi.UpdateAuthorizationState,
      is TdApi.UpdateConnectionState,
      is TdApi.UpdateOption,
      is TdApi.UpdateNewChat,
      is TdApi.UpdateSupergroup,
      is TdApi.UpdateNewMessage,
      is TdApi.UpdateMessageContent,
      is TdApi.UpdateMessageEdited,
      is TdApi.UpdateDeleteMessages,
      is TdApi.UpdateMessageSendSucceeded,
      is TdApi.UpdateMessageSendFailed,
      is TdApi.UpdateFile -> {
        // Preserve update ordering: publish to the shared flow.
        try {
          _updates.tryEmit(result)
        } catch (e: Exception) {
          // Buffer full; drop non-critical update.
        }
      }
      is TdApi.Error -> {
        _lastError.tryEmit("TDLib error ${result.code}: ${result.message}")
      }
      else -> {
        // Responses are handled by the calling coroutine via continuation.
      }
    }
  }

  /** Close the TDLib client and abandon pending requests. */
  suspend fun close() {
    pendingRequests.values.forEach { it.cancel() }
    pendingRequests.clear()
    try {
      execute(TdApi.Close())
    } catch (e: Exception) {
      // Ignore close errors.
    }
  }

  /** Log out then close. */
  suspend fun logout() {
    try {
      execute(TdApi.LogOut())
    } catch (e: Exception) {
      // Ignore logout errors; proceed to close.
    }
    close()
  }
}

/** Typed TDLib failure. */
class TdLibException(message: String, val code: Int = -1) : Exception(message)
