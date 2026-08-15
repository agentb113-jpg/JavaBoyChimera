package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GbcPaletteType
import com.example.ui.theme.DarkBackground
import com.example.ui.viewmodel.EmulatorUiState
import com.example.ui.viewmodel.EmulatorViewModel

@Composable
fun BBHardwareTweaksScreen(
    viewModel: EmulatorViewModel,
    uiState: EmulatorUiState,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var ramCleanedText by remember { mutableStateOf("BB Bold RAM: 768 MB Free") }
    var copyNotice by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "BlackBerry Hardware Optimizer & Tweaks",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF)
                )
                Text(
                    text = "Physical Button Input Mapper & BBOS 7.1 Native App Deployment",
                    fontSize = 12.sp,
                    color = Color(0xFF938F99)
                )
            }
        }

        // Section: Live Physical Button Press Tester
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_live_key_tester"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Keyboard, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Physical Keyboard Input Tester (BB 9900/9930)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Press any physical key on your device keyboard or hardware D-Pad to verify real-time input detection:",
                        fontSize = 11.sp,
                        color = Color(0xFF938F99)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFF2B2930),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Detected Input: ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF938F99)
                            )
                            Text(
                                text = uiState.lastPhysicalKeyPressed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD0BCFF)
                            )
                        }
                    }
                }
            }
        }

        // Section 1: GBC Display Shader Presets
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_display_shaders"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tv, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Retro Display Matrix & Shaders", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // CRT Scanlines Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "CRT Scanlines Overlay", color = Color(0xFFE6E1E5))
                        Switch(
                            checked = uiState.showScanlines,
                            onCheckedChange = { viewModel.toggleScanlines() },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFD0BCFF), checkedTrackColor = Color(0xFF381E72)),
                            modifier = Modifier.testTag("switch_scanlines")
                        )
                    }

                    // LCD Grid Matrix Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "2.8\" LCD Pixel Grid Shader", color = Color(0xFFE6E1E5))
                        Switch(
                            checked = uiState.showLcdGrid,
                            onCheckedChange = { viewModel.toggleLcdGrid() },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFD0BCFF), checkedTrackColor = Color(0xFF381E72)),
                            modifier = Modifier.testTag("switch_lcd_grid")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Active Palette Preset:", fontSize = 13.sp, color = Color(0xFF938F99))
                    Spacer(modifier = Modifier.height(6.dp))

                    GbcPaletteType.values().forEach { palette ->
                        val isSelected = uiState.activePaletteType == palette
                        Button(
                            onClick = { viewModel.setPalette(palette) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .testTag("btn_palette_${palette.name}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color(0xFFD0BCFF) else Color(0xFF313033)
                            )
                        ) {
                            Text(
                                text = palette.displayName,
                                color = if (isSelected) Color(0xFF381E72) else Color(0xFFE6E1E5),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Section 2: BlackBerry CPU Clock & RAM Cleaner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_cpu_performance"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Qualcomm MSM8655 CPU Clock Speed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Speed Multiplier: ${uiState.speedMultiplier}x (60 FPS Baseline)",
                        fontSize = 13.sp,
                        color = Color(0xFFD0BCFF),
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = { viewModel.toggleTurboSpeed() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                            modifier = Modifier.testTag("btn_overclock_cpu")
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF381E72))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Cycle Speed (1x/2x/4x)", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Memory Cleaner", fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                            Text(text = ramCleanedText, fontSize = 11.sp, color = Color(0xFF938F99))
                        }

                        Button(
                            onClick = {
                                ramCleanedText = "Purged RAM! 768 MB Free"
                                viewModel.soundSynth.speakVoice("Memory purged")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF49454F)),
                            modifier = Modifier.testTag("btn_purge_ram")
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, tint = Color(0xFFE6E1E5))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Purge RAM", color = Color(0xFFE6E1E5))
                        }
                    }
                }
            }
        }

        // Section 3: BB Bold Physical Key Mapping Cheat Sheet
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_keyboard_mapping"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Keyboard, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Physical QWERTY Hardware Mappings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    KeyMappingRow("Trackpad / D-Pad / W-A-S-D", "GBC D-Pad (Up, Down, Left, Right)")
                    KeyMappingRow("Z / X / Trackpad Click", "GBC Button A")
                    KeyMappingRow("C / V / Escape / Back", "GBC Button B")
                    KeyMappingRow("Enter / BB Menu", "GBC Start Button")
                    KeyMappingRow("Space Bar / Alt", "GBC Select Button")
                    KeyMappingRow("E Key / Volume Up", "GBC Turbo Speed Toggle")
                    KeyMappingRow("P Key / Volume Down", "Pause Emulator")
                }
            }
        }

        // Section: Chimera OS & Ecosystem Projects Hub
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_chimera_ecosystem"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8BAC0F)) // Lime Green border matching the custom logo
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = Color(0xFF8BAC0F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chimera Ecosystem & Repositories",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Unified open-source operating systems, launchers, and emulator environments:",
                        fontSize = 11.sp,
                        color = Color(0xFF938F99)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Project 1: JavaBoyChimera
                    EcosystemProjectRow(
                        title = "JavaBoyChimera (Current App)",
                        desc = "Retro Game Boy Color emulator custom-themed and configured for full Android & BlackBerry Bold OS 7.1 support.",
                        path = "github.com/agentb113-jpg/JavaBoyChimera"
                    )

                    // Project 2: ChimeraOS
                    EcosystemProjectRow(
                        title = "ChimeraOS (by Droidberg7000)",
                        desc = "The modern couch gaming operating system designed for handhelds, consoles, and custom retro rigs.",
                        path = "github.com/agentb113-jpg/ChimeraOS"
                    )

                    // Project 3: chimera-launcher
                    EcosystemProjectRow(
                        title = "chimera-launcher",
                        desc = "A tailored and responsive launcher interface optimized for retro hardware setups and couch play.",
                        path = "github.com/agentb113-jpg/chimera-launcher"
                    )

                    // Project 4: ChimeraCarPal
                    EcosystemProjectRow(
                        title = "ChimeraCarPal",
                        desc = "Smart embedded car-pal controller interface designed to bridge dashboard hardware parameters seamlessly.",
                        path = "github.com/agentb113-jpg/ChimeraCarPal"
                    )
                }
            }
        }

        // Section 4: BBOS 7.1 Native Installer & Pre-signed Manifest Generator
        item {
            val bbosManifest = remember { viewModel.generateBBOSManifest() }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_bbos_manifest"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BBOS 7.1 Native Package (.ALX / .COD Manifest)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Native RIM BlackBerry Desktop Manager Application Loader (ALX / COD binaries) configuration parameters for BlackBerry Bold 9900/9930:",
                        fontSize = 11.sp,
                        color = Color(0xFF938F99)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFF000000),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bbosManifest,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF8BAC0F),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(bbosManifest))
                            copyNotice = "BBOS 7.1 ALX Manifest copied to clipboard!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_copy_bbos_manifest")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color(0xFF381E72))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Copy BBOS 7.1 ALX Manifest", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                    }

                    if (copyNotice.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = copyNotice, fontSize = 11.sp, color = Color(0xFFD0BCFF))
                    }
                }
            }
        }
    }
}

@Composable
fun KeyMappingRow(keyStr: String, actionStr: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFF2B2930), RoundedCornerShape(6.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = keyStr, fontWeight = FontWeight.Bold, color = Color(0xFFD0BCFF), fontSize = 12.sp)
        Text(text = actionStr, color = Color(0xFFE6E1E5), fontSize = 12.sp)
    }
}

@Composable
fun EcosystemProjectRow(title: String, desc: String, path: String) {
    val clipboardManager = LocalClipboardManager.current
    var copiedLabel by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(Color(0xFF2B2930), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF8BAC0F) // Lime green highlight
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = desc,
            fontSize = 11.sp,
            color = Color(0xFFE6E1E5)
        )
        Spacer(modifier = Modifier.height(6.dp))
        
        Button(
            onClick = {
                clipboardManager.setText(AnnotatedString("https://$path"))
                copiedLabel = "Copied link!"
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1B1F)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = path,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = Color(0xFF8BAC0F)
                )
                Text(
                    text = if (copiedLabel.isNotEmpty()) copiedLabel else "Copy Link",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF)
                )
            }
        }
    }
}
