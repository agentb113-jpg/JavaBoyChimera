package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBackground
import com.example.ui.viewmodel.EmulatorUiState
import com.example.ui.viewmodel.EmulatorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HighScoresAndSavesScreen(
    viewModel: EmulatorViewModel,
    uiState: EmulatorUiState,
    onRestoreSaveAndPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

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
                    text = "High Scores & Saved Cartridge States",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF)
                )
                Text(
                    text = "Local Room Database Memory • Infinite Save State Slots",
                    fontSize = 12.sp,
                    color = Color(0xFF938F99)
                )
            }
        }

        // Section 1: Save States
        item {
            Text(text = "Saved Cartridge Memory", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
        }

        if (uiState.saveStates.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
                ) {
                    Text(
                        text = "No saved states found. Press 'SAVE' or 'SYM' on your BlackBerry Bold during gameplay to record progress!",
                        modifier = Modifier.padding(16.dp),
                        color = Color(0xFF938F99),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(uiState.saveStates) { save ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_state_card_${save.slotId}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color(0xFFD0BCFF))
                                Text(
                                    text = save.gameTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE6E1E5),
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Score: ${save.score} • ${dateFormat.format(Date(save.timestamp))}",
                                fontSize = 12.sp,
                                color = Color(0xFF938F99)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.engine.importStateJson(save.stateDataJson)
                                onRestoreSaveAndPlay()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                            modifier = Modifier.testTag("btn_restore_save_${save.slotId}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Restore", tint = Color(0xFF381E72))
                            Text(text = "RESTORE", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section 2: High Scores Leaderboard
        item {
            Text(text = "High Score Leaderboard", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
        }

        if (uiState.highScores.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033))
                ) {
                    Text(
                        text = "No high scores recorded yet. Play games to set new GBC record scores!",
                        modifier = Modifier.padding(16.dp),
                        color = Color(0xFF938F99),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(uiState.highScores) { hs ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF313033)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD0BCFF))
                            Column(modifier = Modifier.padding(start = 10.dp)) {
                                Text(text = hs.gameTitle, fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                                Text(text = "Player: ${hs.playerName}", fontSize = 11.sp, color = Color(0xFF938F99))
                            }
                        }

                        Text(
                            text = "${hs.score} PTS",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD0BCFF)
                        )
                    }
                }
            }
        }
    }
}
