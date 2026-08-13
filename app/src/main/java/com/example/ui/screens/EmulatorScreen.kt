package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BBChassisViewMode
import com.example.data.model.GbcPaletteType
import com.example.ui.components.BBBoldChassis
import com.example.ui.components.GbcScreenCanvas
import com.example.ui.components.OnScreenGbcControls
import com.example.ui.theme.DarkBackground
import com.example.ui.viewmodel.EmulatorUiState
import com.example.ui.viewmodel.EmulatorViewModel

@Composable
fun EmulatorScreen(
    viewModel: EmulatorViewModel,
    uiState: EmulatorUiState,
    modifier: Modifier = Modifier
) {
    var showPaletteMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- TOP TOOLBAR & QUICK ACTIONS ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF1C1B1F)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = uiState.activeGameInfo.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD0BCFF)
                        )
                        Text(
                            text = "BB 9900/9930 • ${uiState.viewMode.name.replace('_', ' ')}",
                            fontSize = 10.sp,
                            color = Color(0xFF938F99)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // View Mode Toggle (BB Chassis vs Fullscreen Touch)
                        IconButton(
                            onClick = { viewModel.toggleViewMode() },
                            modifier = Modifier.testTag("btn_toggle_view_mode")
                        ) {
                            Icon(
                                imageVector = if (uiState.viewMode == BBChassisViewMode.AUTHENTIC_BB_BOLD) Icons.Default.PhoneAndroid else Icons.Default.AspectRatio,
                                contentDescription = "Toggle Chassis Mode",
                                tint = Color(0xFFD0BCFF)
                            )
                        }

                        // Palette Selector Button
                        Box {
                            IconButton(
                                onClick = { showPaletteMenu = true },
                                modifier = Modifier.testTag("btn_palette_picker")
                            ) {
                                Icon(Icons.Default.ColorLens, contentDescription = "Palette", tint = Color(0xFFD0BCFF))
                            }
                            DropdownMenu(
                                expanded = showPaletteMenu,
                                onDismissRequest = { showPaletteMenu = false }
                            ) {
                                GbcPaletteType.values().forEach { palette ->
                                    DropdownMenuItem(
                                        text = { Text(palette.displayName) },
                                        onClick = {
                                            viewModel.setPalette(palette)
                                            showPaletteMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // Speed Multiplier
                        IconButton(
                            onClick = { viewModel.toggleTurboSpeed() },
                            modifier = Modifier.testTag("btn_speed_multiplier")
                        ) {
                            Icon(
                                Icons.Default.Speed,
                                contentDescription = "Speed",
                                tint = if (uiState.speedMultiplier > 1.0f) Color(0xFFF2B8B5) else Color(0xFFE6E1E5)
                            )
                        }

                        // Mute Sound
                        IconButton(
                            onClick = { viewModel.toggleMute() },
                            modifier = Modifier.testTag("btn_mute_sound")
                        ) {
                            Icon(
                                imageVector = if (uiState.isSoundMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = "Mute",
                                tint = Color(0xFF938F99)
                            )
                        }
                    }
                }

                // Quick Action Chips Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { viewModel.quickSaveState() },
                        label = { Text("Save State", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.padding(1.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF313033), labelColor = Color(0xFFE6E1E5)),
                        modifier = Modifier.testTag("chip_quick_save")
                    )

                    AssistChip(
                        onClick = { viewModel.quickLoadState() },
                        label = { Text("Load State", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.padding(1.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF313033), labelColor = Color(0xFFE6E1E5)),
                        modifier = Modifier.testTag("chip_quick_load")
                    )

                    AssistChip(
                        onClick = { viewModel.toggleScanlines() },
                        label = { Text(if (uiState.showScanlines) "CRT: ON" else "CRT: OFF", fontSize = 11.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (uiState.showScanlines) Color(0xFF381E72) else Color(0xFF313033),
                            labelColor = Color(0xFFE6E1E5)
                        ),
                        modifier = Modifier.testTag("chip_toggle_scanlines")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- MAIN EMULATOR VIEWPORT ---
        if (uiState.viewMode == BBChassisViewMode.AUTHENTIC_BB_BOLD) {
            // BlackBerry Bold 9900 Chassis Mode
            BBBoldChassis(
                frameData = uiState.frameData,
                showLcdGrid = uiState.showLcdGrid,
                showScanlines = uiState.showScanlines,
                onAction = { action, isPressed -> viewModel.handleGbcAction(action, isPressed) },
                onKeypressChar = { char -> viewModel.handleKeypressChar(char) },
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        } else {
            // Fullscreen / Touch Layout Mode
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GbcScreenCanvas(
                    frameData = uiState.frameData,
                    showLcdGrid = uiState.showLcdGrid,
                    showScanlines = uiState.showScanlines
                )

                Spacer(modifier = Modifier.height(8.dp))

                OnScreenGbcControls(
                    onAction = { action, isPressed -> viewModel.handleGbcAction(action, isPressed) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
