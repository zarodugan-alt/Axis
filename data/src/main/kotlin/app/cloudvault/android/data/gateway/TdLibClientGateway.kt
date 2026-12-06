package app.cloudvault.android.data.gateway

import app.cloudvault.android.core.common.AppDispatchers
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Owns the active TDLib [Client] for the workspace.
 *
 * Design guarantees:
 * - One client per workspace session — never a client per request.
 * - Recreates a fresh TDLib [Client] cleanly if a previous session was closed/logged out.
 * - Requests are suspend functions; each registers a [CancellableContinuation]
 *   keyed by a unique request ID.
 * - Cancellation removes the continuation so no leaked deferred requests.
 * - Never logs full request/response objects (they may contain secrets or PII).
 */
class TdLibClientGateway private constructor() {

  private val clientLock = Any()

  @Volatile private var activeClient: Client? = null

  val client: Client
    get() = synchronized(clientLock) {
      val existing = activeClient
      if (existing != null && !closed) {
        existing
      } else {
        closed = false
        try {
          Client.create(
            Client.ResultHandler { result -> onTdLibResult(result) },
            null,
            null,
          ).also {
            activeClient = it
            engineAvailable = true
          }
        } catch (error: Throwable) {
          // Native TDLib is unavailable on this ABI/build. The app stays fully
          // usable in Local Vault mode; Telegram features report a real error.
          if (error is VirtualMachineError && error !is StackOverflowError) throw error
          engineAvailable = false
          loadFailureReason = when (error) {
            is UnsatisfiedLinkError -> "libtdjni.so could not be loaded on this device"
            is NoClassDefFoundError -> "TDLib Java bindings are missing from this build"
            else -> error.message ?: error::class.java.simpleName
          }
          throw TdLibException(
            "Telegram engine is unavailable on this device build. Local Vault still works.",
            -2,
          )
        }
      }
    }

  /** True once the native TDLib client has been created successfully. */
  @Volatile var engineAvailable: Boolean = false
    private set

  /** Human-readable reason the engine failed to start, for the UI to show. */
  @Volatile var loadFailureReason: String? = null
    private set

  @Volatile private var closed = false

  /** Pending requests: requestId -> continuation. */
  private val pendingRequests = ConcurrentHashMap<Long, CancellableContinuation<TdApi.Object>>()

  private val nextRequestId = AtomicLong(0)

  /** Incoming TDLib updates, published in arrival order (last auth state replayed). */
  private val _updates = MutableSharedFlow<TdApi.Object>(replay = 4, extraBufferCapacity = 256)
  val updates: SharedFlow<TdApi.Object> = _updates

  /** Last sanitized TDLib error (no secrets/PII). */
  private val _lastError = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 16)
  val lastError: SharedFlow<String> = _lastError

  companion object {
    @Volatile private var instance: TdLibClientGateway? = null

    fun getInstance(): TdLibClientGateway =
      instance ?: synchronized(this) { instance ?: TdLibClientGateway().also { instance = it } }
  }

  /**
   * Execute a TDLib request as a cancellable suspend function.
   * Throws [TdLibException] for TDLib [TdApi.Error] results.
   */
  suspend fun <T : TdApi.Object> execute(request: TdApi.Function<T>): T =
    withContext(AppDispatchers.io) {
      val currentClient = client
      suspendCancellableCoroutine<TdApi.Object> { continuation ->
        val id = nextRequestId.incrementAndGet()
        pendingRequests[id] = continuation
        continuation.invokeOnCancellation { pendingRequests.remove(id) }
        currentClient.send(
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

  private fun onTdLibResult(result: TdApi.Object) {
    when (result) {
      is TdApi.UpdateAuthorizationState -> {
        if (result.authorizationState is TdApi.AuthorizationStateClosed) {
          synchronized(clientLock) {
            activeClient = null
            closed = true
          }
        }
        _updates.tryEmit(result)
      }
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
      else -> Unit
    }
  }

  /** Close the TDLib client and abandon pending requests. Idempotent. */
  suspend fun close() {
    val existing = synchronized(clientLock) { activeClient }
    if (existing != null && !closed) {
      runCatching { execute(TdApi.Close()) }
    }
    synchronized(clientLock) {
      closed = true
      activeClient = null
    }
    pendingRequests.values.forEach { it.cancel() }
    pendingRequests.clear()
  }

  /** Log out then close. Idempotent. */
  suspend fun logout() {
    val existing = synchronized(clientLock) { activeClient }
    if (existing != null && !closed) {
      runCatching { execute(TdApi.LogOut()) }
    }
    close()
  }
}

/** Typed TDLib failure. */
class TdLibException(override val message: String, val code: Int = -1) : Exception(message)
