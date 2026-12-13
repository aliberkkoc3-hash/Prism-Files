package com.prismfiles.app.core

import android.os.Environment
import androidx.compose.runtime.*
import com.prismfiles.app.states.Screen
import com.prismfiles.app.ui.*
import java.io.File

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf(Screen.Loading) }
    var startDir by remember { mutableStateOf(Environment.getExternalStorageDirectory()) }

    when (currentScreen) {
        Screen.Loading -> LoadingScreen(onFinished = { currentScreen = Screen.Info })
        Screen.Info -> InfoScreen(onContinue = { currentScreen = Screen.MainMenu })
        Screen.MainMenu -> MainMenuScreen(
            onOpenStorage = { dir: File ->
                startDir = dir
                currentScreen = Screen.Explorer
            },
            onOpenStudio = { currentScreen = Screen.Studio },
            onOpenCredits = { currentScreen = Screen.Credits }
        )
        Screen.Explorer -> FileExplorerScreen(
            initialDir = startDir,
            onBackToMenu = { currentScreen = Screen.MainMenu }
        )
        Screen.Studio -> PrismStudioScreen(
            onClose = { currentScreen = Screen.MainMenu }
        )
        Screen.Credits -> CreditsScreen(
            onBack = { currentScreen = Screen.MainMenu }
        )
    }
}
