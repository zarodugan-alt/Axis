package app.cloudvault.android.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.cloudvault.android.app.navigation.AppNavigator
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      CloudVaultTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
          AppNavigator(
            onAuthReady = { /* handled by ViewModel navigation */ },
            onLogout = { /* handled by ViewModel navigation */ },
          )
        }
      }
    }
  }
}
