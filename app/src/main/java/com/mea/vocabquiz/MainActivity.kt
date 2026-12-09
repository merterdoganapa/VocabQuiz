package com.mea.vocabquiz

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import com.mea.core_data.notifications.LaunchDestination
import com.mea.core_data.notifications.LaunchTarget
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.settings.ThemeMode
import com.mea.core_ui.theme.LexiconTheme
import com.mea.vocabquiz.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** The only Activity: hosts the Compose navigation graph. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settings: SettingsStore

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readLaunchTarget(intent)
    }

    /** A tapped notification carries the screen it wants; the main screen picks it up once it is showing. */
    private fun readLaunchTarget(intent: Intent?) {
        LaunchDestination.fromWire(intent?.getStringExtra(LaunchTarget.EXTRA))?.let(LaunchTarget::set)
        // Remove it so a rotation or recreation does not replay the same navigation.
        intent?.removeExtra(LaunchTarget.EXTRA)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readLaunchTarget(intent)

        setContent {
            val mode by settings.themeMode.collectAsState()
            val dark = when (mode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }

            // Status and navigation bar icons must follow the chosen theme, not the device's.
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }

            LexiconTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavHost(startWithLogout = false)
                }
            }
        }
    }
}
