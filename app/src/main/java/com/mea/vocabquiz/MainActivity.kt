package com.mea.vocabquiz

import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import com.mea.core_ui.components.MascotSheetLayer
import com.mea.core_ui.components.LocalMascotHost
import com.mea.core_ui.components.MascotHost
import com.mea.core_data.settings.DEFAULT_MASCOT_NAME
import com.mea.core_ui.components.MascotKind
import com.mea.core_ui.components.LocalMascotName
import com.mea.core_ui.components.LocalMascot
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mea.core_network.AppLanguage
import com.mea.core_ui.components.LocalMonetization
import com.mea.vocabquiz.monetization.AppMonetization
import com.mea.vocabquiz.monetization.EnergySheet
import com.mea.vocabquiz.monetization.CustomerCenterScreen
import com.mea.vocabquiz.monetization.PaywallScreen
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.mea.core_ui.components.CelebrationHost
import com.mea.core_ui.components.CelebrationLayer
import com.mea.core_ui.components.LocalCelebrationHost
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import com.mea.core_data.Analytics
import com.mea.core_data.avatar.WardrobeRepository
import com.mea.core_ui.components.LocalOutfit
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
    @Inject lateinit var analytics: Analytics
    @Inject lateinit var money: AppMonetization
    @Inject lateinit var wardrobes: WardrobeRepository

    private var language = ""

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_LANGUAGE, language)
    }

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

        // Screens hold words in the language they were loaded in, so they start over when it changes.
        language = AppLanguage.current(this)
        analytics.setLanguage(language)
        val previous = savedInstanceState?.getString(STATE_LANGUAGE)
        if (previous != null && previous != language) viewModelStore.clear()

        setContent {
            val mode by settings.themeMode.collectAsState()
            val dark = when (mode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }

            val mascot by settings.mascot.collectAsState()
            val mascotName by settings.mascotName.collectAsState()
            // Store screenshots: a debuggable build with the demo file shows made-up data and the default mascot name.
            val demoShots = remember { com.mea.feature_main.data.repository.DemoStats.enabled(this@MainActivity) }
            val wardrobe by wardrobes.wardrobe.collectAsState()
            val pro by money.isPro.collectAsState()
            val soundsOn by settings.soundEffects.collectAsState()
            val answerSounds = com.mea.core_ui.components.rememberAnswerSounds(soundsOn)
            // A change to the look goes to the account once it settles, so other phones get it without a restart.
            LaunchedEffect(wardrobe, mascot, mascotName) {
                delay(1_500)
                wardrobes.sync()
            }
            val mascotHost = remember { MascotHost(settings::wasTipShown, settings::markTipShown) }
            val celebrations = remember { CelebrationHost() }
            // Over a celebration's dark scrim the bar icons must be light whatever the theme is.
            val darkBars = dark || celebrations.isShowing

            // Status and navigation bar icons must follow the chosen theme, not the device's.
            DisposableEffect(darkBars) {
                val style = if (darkBars) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }

            LexiconTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    CompositionLocalProvider(
                        LocalCelebrationHost provides celebrations,
                        LocalMonetization provides money,
                        LocalMascot provides MascotKind.fromWire(mascot),
                        LocalMascotHost provides mascotHost,
                        LocalOutfit provides wardrobe.visible(pro),
                        com.mea.core_ui.components.LocalAnswerSounds provides answerSounds,
                        LocalMascotName provides if (demoShots) DEFAULT_MASCOT_NAME else mascotName.ifBlank { DEFAULT_MASCOT_NAME },
                    ) {
                        var languageChosen by rememberSaveable { mutableStateOf(AppLanguage.isChosen(this@MainActivity)) }
                        Box(Modifier.fillMaxSize()) {
                            if (languageChosen) {
                                AppNavHost(
                                    startWithLogout = false,
                                    analytics = analytics,
                                    onHome = {
                                        lifecycleScope.launch { wardrobes.sync() }
                                        money.onHome(this@MainActivity)
                                    },
                                    onLessonClosed = { money.onLessonClosed(this@MainActivity) },
                                    lessonsFinished = { settings.lessonsFinished },
                                    startLesson = money::startLesson,
                                    energySheet = { review -> EnergySheet(money, review) },
                                )
                                // Above the screens, below the full-screen celebrations it waits for.
                                MascotSheetLayer(mascotHost, blocked = celebrations.isShowing)
                                CelebrationLayer(celebrations)
                                val paywall by money.paywallOpen.collectAsState()
                                if (paywall) PaywallScreen(money)
                                val customerCenter by money.customerCenterOpen.collectAsState()
                                if (customerCenter) CustomerCenterScreen(money)
                            } else {
                                LanguageScreen(current = language, onContinue = { code ->
                                    val changed = code != language
                                    AppLanguage.choose(this@MainActivity, code)
                                    languageChosen = true
                                    if (changed && Build.VERSION.SDK_INT < 33) recreate()
                                })
                            }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val STATE_LANGUAGE = "language"
    }
}
