package app.cloudvault.android.data.gateway

import app.cloudvault.android.core.common.AppDispatchers
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.suspendCancellableContinuation
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Owns exactly one active TDLib [Client] for the active workspace.
 *
 * Design guarantees:
 * - One client per workspace lifetime — never a client per request.
 * - Requests are suspend functions; each registers a [CancellableContinuation]
 *   keyed by a unique request ID.
 * - TDLib responses arrive via [Client.ResultHandler.onResult] and resume the
 *   matching continuation (correlation by request ID).
 * - Cancellation removes the continuation so no leaked deferred requests.
 * - Never logs full request/response objects (they may contain secrets or PII).
 * - Rejects requests when the client is closed or not initialized.
 */
class TdLibClientGateway private constructor() {

  private val clientCreated = AtomicBoolean(false)

  val client: Client by lazy {
    clientCreated.set(true)
    Client.create(
      Client.ResultHandler { result -> onTdLibResult(result) },
      null,
      null,
    )
  }

  private var closed = false

  /** Pending requests: requestId -> continuation. */
  private val pendingRequests = ConcurrentHashMap<Long, CancellableContinuation<TdApi.Object>>()

  private val nextRequestId = AtomicLong(0)

  /** Incoming TDLib updates, published in arrival order. */
  private val _updates = MutableSharedFlow<TdApi.Object>(replay = 0, extraBufferCapacity = 128)
  val updates: SharedFlow<TdApi.Object> = _updates

  /** Last sanitized TDLib error (no secrets/PII). */
  private val _lastError = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 0)
  val lastError: SharedFlow<String> = _lastError

  companion object {
    @Volatile private var instance: TdLibClientGateway? = null

    fun getInstance(): TdLibClientGateway =
      instance ?: synchronized(this) { instance ?: TdLibClientGateway().also { instance = it } }
  }

  /**
   * Execute a TDLib request as a cancellable suspend function.
   * Throws [TdLibException] for TDLib [TdApi.Error] results.
   * Rejects with [IllegalArgumentException] if the gateway is closed.
   */
  suspend fun <T : TdApi.Object> execute(request: TdApi.Function<T>): T =
    withContext(AppDispatchers.io) {
      require(!closed) { "TDLib client gateway is closed" }
      suspendCancellableContinuation<TdApi.Object> { continuation ->
        val id = nextRequestId.incrementAndGet()
        pendingRequests[id] = continuation
        continuation.invokeOnCancellation { pendingRequests.remove(id) }
        client.send(
          request,
          Client.ResultHandler { result ->
            val cont = pendingRequests.remove(id)
            if (cont != null && cont.isActive) {
              cont.resume(result)
            }
          },
          Client.ExceptionHandler { exception ->
            val cont = pendingRequests.remove(id)
            if (cont != null && cont.isActive) {
              cont.resumeWithException(TdLibException(exception?.message ?: "TDLib request failed"))
            }
          },
        )
      }.let { result ->
        if (result is TdApi.Error) {
          throw TdLibException("${result.code}: ${result.message}", result.code)
        }
        @Suppress("UNCHECKED_CAST")
        result as T
      }
    }

  /**
   * Route an incoming TDLib object. Updates are published to [updates] in
   * arrival order to preserve TDLib's update ordering. Errors go to [lastError].
   */
  private fun onTdLibResult(result: TdApi.Object) {
    when (result) {
      is TdApi.UpdateAuthorizationState,
      is TdApi.UpdateConnectionState,
      is TdApi.UpdateOption,
      is TdApi.UpdateNewChat,
      is TdApi.UpdateSupergroup,
      is TdApi.UpdateSupergroupFullInfo,
      is TdApi.UpdateChatTitle,
      is TdApi.UpdateChatPhoto,
      is TdApi.UpdateChatPermissions,
      is TdApi.UpdateChatMember,
      is TdApi.UpdateChatHasProtectedContent,
      is TdApi.UpdateNewMessage,
      is TdApi.UpdateMessageContent,
      is TdApi.UpdateMessageEdited,
      is TdApi.UpdateDeleteMessages,
      is TdApi.UpdateMessageSendSucceeded,
      is TdApi.UpdateMessageSendFailed,
      is TdApi.UpdateFile,
      is TdApi.UpdateFileGenerationStart,
      is TdApi.UpdateFileGenerationStop -> {
        _updates.tryEmit(result)
      }
      is TdApi.Error -> {
        _lastError.tryEmit("TDLib error ${result.code}")
      }
      else -> {
        // Responses handled via continuation by execute().
      }
    }
  }

  /** Close the TDLib client and abandon pending requests. Idempotent. */
  suspend fun close() {
    if (clientCreated.get() && !closed) {
      try {
        execute(TdApi.Close())
      } catch (e: Exception) {
        // Ignore close errors.
      }
    }
    closed = true
    pendingRequests.values.forEach { it.cancel() }
    pendingRequests.clear()
  }

  /** Log out then close. Idempotent. */
  suspend fun logout() {
    if (clientCreated.get() && !closed) {
      try {
        execute(TdApi.LogOut())
      } catch (e: Exception) {
        // Ignore logout errors; proceed to close.
      }
    }
    close()
  }
}

/** Typed TDLib failure. */
class TdLibException(override val message: String, val code: Int = -1) : Exception(message)
