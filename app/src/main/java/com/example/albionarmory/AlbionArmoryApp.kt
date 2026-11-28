package com.example.albionarmory

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.albionarmory.ui.components.AlbionTopAppBar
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AlbionTopAppBar(
                    darkTheme = darkTheme,
                    onThemeToggle = {
                        darkTheme = !darkTheme
                    }
                )
            }
        ) { innerPadding ->
            AppNavigation(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}