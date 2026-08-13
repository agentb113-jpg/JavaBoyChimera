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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RomScanner
import com.example.data.model.GbcGameInfo
import com.example.ui.theme.DarkBackground
import com.example.ui.viewmodel.EmulatorUiState
import com.example.ui.viewmodel.EmulatorViewModel

@Composable
fun GameLibraryScreen(
    viewModel: EmulatorViewModel,
    uiState: EmulatorUiState,
    onGameSelectedAndPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var folderPathInput by remember(uiState.selectedRomFolderPath) { mutableStateOf(uiState.selectedRomFolderPath) }
    var romTitleInput by remember { mutableStateOf("") }
    var romHexInput by remember { mutableStateOf("") }

    val presetFolders = remember(context) { RomScanner.getDesignatedFolders(context) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        item {
            Column {
                Text(
                    text = "GBC ROM & Cartridge Manager",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF)
                )
                Text(
                    text = "Designated Folder Scanner & BBOS 7.1 ROM Storage Manager",
                    fontSize = 12.sp,
                    color = Color(0xFF938F99)
                )
            }
        }

        // ==================== DESIGNATED FOLDER SCANNER ====================
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_folder_scanner"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Designated ROM Folder Scanner",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = folderPathInput,
                        onValueChange = { folderPathInput = it },
                        label = { Text("Designated Folder Path") },
                        placeholder = { Text("/sdcard/GBC_ROMs or App ROM Folder") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_folder_path"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF49454F),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Quick Designated Folders:", fontSize = 11.sp, color = Color(0xFF938F99))
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetFolders.forEach { (label, path) ->
                            AssistChip(
                                onClick = {
                                    folderPathInput = path
                                    viewModel.scanRomFolder(path)
                                },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (folderPathInput == path) Color(0xFF381E72) else Color(0xFF313033),
                                    labelColor = Color(0xFFE6E1E5)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (folderPathInput.isNotBlank()) {
                                    viewModel.scanRomFolder(folderPathInput)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_scan_folder")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF381E72))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Scan Folder", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val defaultPath = RomScanner.ensureSampleRomsExist(context)
                                folderPathInput = defaultPath
                                viewModel.scanRomFolder(defaultPath)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF49454F)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_reset_sample_roms")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFE6E1E5))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Populate Samples", color = Color(0xFFE6E1E5), fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFF2B2930),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFD0BCFF), modifier = Modifier.padding(end = 6.dp))
                            Text(
                                text = uiState.scanStatusMessage,
                                fontSize = 12.sp,
                                color = Color(0xFFE6E1E5),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // ==================== SCANNED FOLDER ROM FILES LIST ====================
        if (uiState.scannedRomFiles.isNotEmpty()) {
            item {
                Text(
                    text = "Scanned ROM Files (${uiState.scannedRomFiles.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE6E1E5)
                )
            }

            items(uiState.scannedRomFiles) { romFile ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scanned_rom_card_${romFile.fileName}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.InsertDriveFile,
                                contentDescription = null,
                                tint = Color(0xFFD0BCFF),
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = romFile.headerTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFE6E1E5)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = if (romFile.isGbcColor) Color(0xFF381E72) else Color(0xFF49454F),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = romFile.extension,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE6E1E5),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${romFile.fileName} • ${romFile.fileSizeFormatted}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF938F99)
                                )
                                Text(
                                    text = "Path: ${romFile.filePath}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF938F99)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.loadScannedRom(romFile)
                                onGameSelectedAndPlay()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_load_scanned_${romFile.fileName}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Load", tint = Color(0xFF381E72))
                            Text(text = "LOAD", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ==================== BUILT-IN HOMEBREW GAMES ====================
        item {
            Text(text = "Built-in GBC Homebrew Classics", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
        }

        items(GbcGameInfo.BuiltInGames) { game ->
            val isSelected = uiState.activeGameInfo.id == game.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_card_${game.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1C1B1F)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) Color(0xFFD0BCFF) else Color(0xFF313033)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SportsEsports, contentDescription = null, tint = Color(0xFFD0BCFF), modifier = Modifier.padding(end = 6.dp))
                            Text(
                                text = game.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${game.genre} • ${game.releaseYear}",
                            fontSize = 11.sp,
                            color = Color(0xFFD0BCFF),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = game.description,
                            fontSize = 12.sp,
                            color = Color(0xFF938F99)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            viewModel.selectGame(game)
                            onGameSelectedAndPlay()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Color(0xFFD0BCFF) else Color(0xFF49454F)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_play_${game.id}")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = if (isSelected) Color(0xFF381E72) else Color(0xFFE6E1E5))
                        Text(text = if (isSelected) "RESUME" else "PLAY", color = if (isSelected) Color(0xFF381E72) else Color(0xFFE6E1E5), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Custom Custom ROM Loader Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_rom_loader_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFFD0BCFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Add Custom GBC ROM / Demo Hex Data", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = romTitleInput,
                        onValueChange = { romTitleInput = it },
                        label = { Text("ROM Title (e.g. Pokemon Color Fan Cut)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_rom_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF49454F),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = romHexInput,
                        onValueChange = { romHexInput = it },
                        label = { Text("ROM Hex Bytes / Instructions") },
                        placeholder = { Text("0x00 0xC3 0x50 0x01 ...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_rom_hex"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF49454F),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (romTitleInput.isNotBlank()) {
                                viewModel.addCustomRom(romTitleInput, romHexInput.ifBlank { "0x0000" })
                                romTitleInput = ""
                                romHexInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_import_rom")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF381E72))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Import Custom ROM", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Custom Loaded ROMs List
        if (uiState.customRoms.isNotEmpty()) {
            item {
                Text(text = "User Custom ROMs", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
            }

            items(uiState.customRoms) { rom ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = rom.title, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                            Text(text = rom.filename, fontSize = 11.sp, color = Color(0xFF938F99))
                        }

                        Button(
                            onClick = {
                                viewModel.selectGame(
                                    GbcGameInfo(
                                        id = rom.romId,
                                        title = rom.title,
                                        genre = "Custom ROM",
                                        releaseYear = "2026",
                                        description = "User loaded custom retro cartridge",
                                        isCustomRom = true
                                    )
                                )
                                onGameSelectedAndPlay()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF))
                        ) {
                            Text(text = "LOAD ROM", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
