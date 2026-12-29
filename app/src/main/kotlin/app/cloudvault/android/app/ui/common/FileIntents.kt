package app.cloudvault.android.app.ui.common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

/**
 * Helpers that make every action real: SAF picking for upload/export, and
 * system viewers/share sheets for cached media.
 */

/**
 * Opens Android's document picker with multi-selection explicitly enabled and
 * collects both ClipData (multi-select) and the single-URI fallback.
 */
@Composable
fun rememberMultiFilePicker(onPicked: (List<Uri>) -> Unit): () -> Unit {
  val context = LocalContext.current
  val launcher: ManagedActivityResultLauncher<Intent, ActivityResult> =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
      val data = result.data ?: return@rememberLauncherForActivityResult
      val uris = buildList<Uri> {
        data.clipData?.let { clip ->
          for (index in 0 until clip.itemCount) clip.getItemAt(index).uri?.let(::add)
        }
        data.data?.let { uri -> if (uri !in this) add(uri) }
      }.distinct()
      uris.forEach { uri ->
        runCatching {
          context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      }
      if (uris.isNotEmpty()) onPicked(uris)
    }

  return remember(context, launcher) {
    {
      launcher.launch(
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
          addCategory(Intent.CATEGORY_OPENABLE)
          type = "*/*"
          putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        },
      )
    }
  }
}

/** Remembers a "create document" picker for exports (backup JSON, media copies). */
@Composable
fun rememberCreateDocument(
  mimeType: String,
  onCreated: (Uri) -> Unit,
): ManagedActivityResultLauncher<String, Uri?> =
  rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
    if (uri != null) onCreated(uri)
  }

/** Builds a readable, shareable content URI for an app-private cached file. */
fun fileProviderUri(context: Context, path: String, mimeType: String): Uri? {
  val file = File(path)
  if (!file.exists()) return null
  val authority = "${context.packageName}.fileprovider"
  return runCatching {
    FileProvider.getUriForFile(context, authority, file)
  }.onFailure {
    return null
  }.getOrNull()?.also { uri ->
    context.grantUriPermission(
      context.packageName,
      uri,
      Intent.FLAG_GRANT_READ_URI_PERMISSION,
    )
  }
}

/** Opens a cached file with the system viewer (or share sheet fallback). */
fun openWithSystem(context: Context, path: String, mimeType: String): Boolean {
  val uri = fileProviderUri(context, path, mimeType) ?: return false
  val intent = Intent(Intent.ACTION_VIEW).apply {
    setDataAndType(uri, mimeType.ifBlank { "application/octet-stream" })
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  return runCatching { context.startActivity(intent) }.isSuccess
}

/** Shares a cached file through the Android share sheet. */
fun shareFile(context: Context, path: String, mimeType: String): Boolean {
  val uri = fileProviderUri(context, path, mimeType) ?: return false
  val send = Intent(Intent.ACTION_SEND).apply {
    type = mimeType.ifBlank { "application/octet-stream" }
    putExtra(Intent.EXTRA_STREAM, uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  val chooser = Intent.createChooser(send, "Share file").apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  return runCatching { context.startActivity(chooser) }.isSuccess
}

/** Share sheet for a source/channel link. */
fun shareText(context: Context, text: String): Boolean {
  val send = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, text)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  val chooser = Intent.createChooser(send, "Share").apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  return runCatching { context.startActivity(chooser) }.isSuccess
}

/** Opens an external https link (my.telegram.org, t.me, ...). */
@Composable
fun rememberLinkOpener(): (String) -> Unit {
  val context = LocalContext.current
  return remember(context) {
    { url ->
      runCatching {
        context.startActivity(
          Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
      }
      Unit
    }
  }
}
