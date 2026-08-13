package com.example

import android.view.KeyEvent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.BBHardwareTweaksScreen
import com.example.ui.screens.EmulatorScreen
import com.example.ui.screens.GameLibraryScreen
import com.example.ui.screens.HighScoresAndSavesScreen
import com.example.ui.theme.BBBoldTheme
import com.example.ui.viewmodel.EmulatorViewModel

enum class MainTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    EMULATOR("BB GBC", Icons.Default.SportsEsports),
    GAMES("Library", Icons.Default.FolderSpecial),
    TWEAKS("BB Tweaks", Icons.Default.Memory),
    SCORES("Saves & Scores", Icons.Default.EmojiEvents)
}

class MainActivity : ComponentActivity() {

    private val emulatorViewModel: EmulatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BBBoldTheme {
                val uiState by emulatorViewModel.uiState.collectAsState()
                var currentTab by remember { mutableStateOf(MainTab.EMULATOR) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFF1C1B1F),
                            contentColor = Color(0xFFE6E1E5)
                        ) {
                            MainTab.values().forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.title) },
                                    label = { Text(tab.title) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF381E72),
                                        selectedTextColor = Color(0xFFD0BCFF),
                                        indicatorColor = Color(0xFFD0BCFF),
                                        unselectedIconColor = Color(0xFF938F99),
                                        unselectedTextColor = Color(0xFF938F99)
                                    ),
                                    modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    when (currentTab) {
                        MainTab.EMULATOR -> {
                            EmulatorScreen(
                                viewModel = emulatorViewModel,
                                uiState = uiState,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MainTab.GAMES -> {
                            GameLibraryScreen(
                                viewModel = emulatorViewModel,
                                uiState = uiState,
                                onGameSelectedAndPlay = { currentTab = MainTab.EMULATOR },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MainTab.TWEAKS -> {
                            BBHardwareTweaksScreen(
                                viewModel = emulatorViewModel,
                                uiState = uiState,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MainTab.SCORES -> {
                            HighScoresAndSavesScreen(
                                viewModel = emulatorViewModel,
                                uiState = uiState,
                                onRestoreSaveAndPlay = { currentTab = MainTab.EMULATOR },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (emulatorViewModel.handlePhysicalKeyEvent(keyCode, isKeyDown = true)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (emulatorViewModel.handlePhysicalKeyEvent(keyCode, isKeyDown = false)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}
