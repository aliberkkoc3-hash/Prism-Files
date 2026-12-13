package com.prismfiles.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.prismfiles.app.backend.FontLoader
import com.prismfiles.app.core.AppNavigator
import com.prismfiles.app.ui.PrismTheme
import com.prismfiles.app.core.CrashHandler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rikka.shizuku.ShizukuProvider.enableMultiProcessSupport(false)
        CrashHandler.install(this)
        setContent {
            MaterialTheme(
                colorScheme = PrismTheme.ColorScheme,
                typography = FontLoader.getTypography(assets)
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = PrismTheme.BgDark) {
                    AppNavigator()
                }
            }
        }
    }
}
