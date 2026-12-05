package app.cloudvault.android.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@Composable
fun NeonCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(ColorPalette.SurfaceDark)
      .border(1.dp, ColorPalette.NeonPurple, RoundedCornerShape(12.dp))
      .padding(16.dp),
    content = content,
  )
}

@Composable
fun NeonButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  text: String,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .background(ColorPalette.NeonPurple)
      .padding(vertical = 12.dp, horizontal = 24.dp)
      .height(52.dp),
    content = {
      Text(
        text = text,
        color = ColorPalette.TextPrimary,
        modifier = Modifier.align(center),
      )
    },
  )
}
