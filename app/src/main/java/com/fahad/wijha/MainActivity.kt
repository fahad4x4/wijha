package com.fahad.wijha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.core.settings.resolveDarkTheme
import com.fahad.wijha.ui.navigation.WijhaNavHost
import com.fahad.wijha.ui.settings.AppLanguage
import com.fahad.wijha.ui.settings.AppSettingsViewModel
import com.fahad.wijha.ui.theme.WijhaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WijhaApp()
        }
    }
}

@Composable
private fun WijhaApp(viewModel: AppSettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isDark = resolveDarkTheme(settings.theme, isSystemInDarkTheme())

    AppLanguage(language = settings.language) {
        WijhaTheme(darkTheme = isDark) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                WijhaNavHost(
                    isNightMode = isDark,
                    onToggleNightMode = { viewModel.toggleNightMode(isDark) },
                )
            }
        }
    }
}
