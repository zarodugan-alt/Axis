package app.cloudvault.android.app.ui.common

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/** Renders Telegram's short-lived login token as a scanner-friendly QR code. */
@Composable
fun TelegramLoginQrCode(link: String, modifier: Modifier = Modifier) {
  val imageBitmap = remember(link) { encodeTelegramQr(link)?.asImageBitmap() }
  if (imageBitmap != null) {
    Image(
      bitmap = imageBitmap,
      contentDescription = "Telegram sign-in QR code",
      contentScale = ContentScale.Fit,
      modifier = modifier
        .size(248.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White)
        .padding(12.dp),
    )
  } else {
    Box(
      modifier = modifier
        .size(248.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White),
      contentAlignment = Alignment.Center,
    ) {
      Text("QR code unavailable", color = Color.DarkGray)
    }
  }
}

private fun encodeTelegramQr(link: String): Bitmap? = runCatching {
  val hints = mapOf(
    EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
    EncodeHintType.MARGIN to 1,
  )
  val matrix = QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, hints)
  val pixels = IntArray(matrix.width * matrix.height)
  for (y in 0 until matrix.height) {
    for (x in 0 until matrix.width) {
      pixels[y * matrix.width + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
    }
  }
  Bitmap.createBitmap(
    pixels,
    0,
    matrix.width,
    matrix.width,
    matrix.height,
    Bitmap.Config.ARGB_8888,
  )
}.getOrNull()

private const val QR_SIZE = 512
