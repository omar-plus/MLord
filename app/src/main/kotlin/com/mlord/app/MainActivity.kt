package com.mlord.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.app.navigation.MLordNavHost
import com.mlord.core.designsystem.theme.MLordTheme
import com.mlord.domain.model.AppLanguage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !mainViewModel.isReady.value }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            LaunchedEffect(settings.language) {
                applyLanguage(settings.language)
            }

            MLordTheme(
                themeMode = settings.themeMode,
                fontScale = settings.fontScale,
            ) {
                MLordNavHost(
                    settings = settings,
                    versionName = BuildConfig.VERSION_NAME,
                )
            }
        }
    }

    private fun applyLanguage(language: AppLanguage) {
        val current = AppCompatDelegate.getApplicationLocales()
        val active = if (current.isEmpty) null else current[0]?.language
        if (active != language.tag) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language.tag),
            )
        }
    }
}
