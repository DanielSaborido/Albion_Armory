package com.example.albionarmory

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.albionarmory.ui.navigation.AppNavigation
import com.example.albionarmory.ui.theme.AlbionArmoryTheme

@Composable
fun AlbionArmoryApp() {
    val isDark = isSystemInDarkTheme()
    var darkTheme by rememberSaveable {
        mutableStateOf(isDark)
    }

    AlbionArmoryTheme(
        darkTheme = darkTheme
    ) {
        AppNavigation(
            darkTheme = darkTheme,
            onThemeToggle = { darkTheme = !darkTheme }
        )
    }
}