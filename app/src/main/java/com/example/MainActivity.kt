package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.audio.LocalSoundEffects
import com.example.audio.SoundEffectsManager
import com.example.ui.GolpoSetuApp
import com.example.ui.state.GolpoSetuViewModel
import com.example.ui.theme.GolpoSetuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute before setContent, ViewModels, or any Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        val app = application as GolpoSetuApplication
        setContent {
            val vm: GolpoSetuViewModel = viewModel(
                factory = GolpoSetuViewModel.Factory(app.repository),
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val sfxManager = remember { SoundEffectsManager(applicationContext) }

            LaunchedEffect(uiState.readerSettings.sfxEnabled, uiState.readerSettings.hapticsEnabled) {
                sfxManager.sfxEnabled = uiState.readerSettings.sfxEnabled
                sfxManager.hapticsEnabled = uiState.readerSettings.hapticsEnabled
            }

            CompositionLocalProvider(LocalSoundEffects provides sfxManager) {
                GolpoSetuTheme(
                    darkTheme = false,
                    fontStyle = uiState.readerSettings.fontStyle,
                ) {
                    GolpoSetuApp(viewModel = vm)
                }
            }
        }
    }
}
