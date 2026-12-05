package com.ndadiscipline.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.model.AppThemeMode
import com.ndadiscipline.tracker.ui.navigation.NdaDisciplineAppRoot
import com.ndadiscipline.tracker.ui.theme.NdaDisciplineTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NdaDisciplineApplication).container

        setContent {
            val themeMode by container.preferencesRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = AppThemeMode.TACTICAL_DARK)

            NdaDisciplineTheme(themeMode = themeMode) {
                NdaDisciplineAppRoot(container = container)
            }
        }
    }
}
