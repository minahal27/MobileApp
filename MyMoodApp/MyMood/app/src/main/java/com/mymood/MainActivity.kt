package com.mymood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mymood.ui.navigation.NavGraph
import com.mymood.ui.theme.MyMoodTheme
import com.mymood.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settingsVm: SettingsViewModel = viewModel(factory = AppModule.settingsVmFactory(applicationContext))
            val isDark by settingsVm.isDark.collectAsState()

            MyMoodTheme(darkTheme = isDark) {
                NavGraph(
                    authVmFactory = AppModule.authVmFactory(applicationContext),
                    moodVmFactory = AppModule.moodVmFactory(applicationContext),
                    settingsVmFactory = AppModule.settingsVmFactory(applicationContext),
                )
            }
        }
    }
}
