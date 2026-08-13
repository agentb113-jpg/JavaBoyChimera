package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GbcAction

@Composable
fun OnScreenGbcControls(
    onAction: (GbcAction, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        color = Color(0xD012161E),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Row: Start / Select / Turbo / Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GbcPillButton(
                    label = "SELECT",
                    onClick = { onAction(GbcAction.SELECT, true) },
                    modifier = Modifier.testTag("btn_select")
                )

                GbcPillButton(
                    label = "START",
                    onClick = { onAction(GbcAction.START, true) },
                    modifier = Modifier.testTag("btn_start")
                )

                GbcPillButton(
                    label = "TURBO",
                    onClick = { onAction(GbcAction.TURBO, true) },
                    color = Color(0xFFFFB703),
                    modifier = Modifier.testTag("btn_turbo")
                )

                GbcPillButton(
                    label = "SAVE",
                    onClick = { onAction(GbcAction.SAVE, true) },
                    color = Color(0xFF00E676),
                    modifier = Modifier.testTag("btn_quick_save")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Controls: D-Pad Left, Action Buttons Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Retro D-Pad
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .background(Color(0xFF1E293B), CircleShape)
                        .padding(4.dp)
                        .testTag("dpad_container")
                ) {
                    // DPad UP
                    IconButton(
                        onClick = { onAction(GbcAction.UP, true) },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(42.dp)
                            .testTag("dpad_up")
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "D-Pad Up", tint = Color.White)
                    }

                    // DPad DOWN
                    IconButton(
                        onClick = { onAction(GbcAction.DOWN, true) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(42.dp)
                            .testTag("dpad_down")
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "D-Pad Down", tint = Color.White)
                    }

                    // DPad LEFT
                    IconButton(
                        onClick = { onAction(GbcAction.LEFT, true) },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(42.dp)
                            .testTag("dpad_left")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "D-Pad Left", tint = Color.White)
                    }

                    // DPad RIGHT
                    IconButton(
                        onClick = { onAction(GbcAction.RIGHT, true) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(42.dp)
                            .testTag("dpad_right")
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "D-Pad Right", tint = Color.White)
                    }

                    // DPad Center Pivot
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.Center)
                            .background(Color(0xFF0F172A), CircleShape)
                    )
                }

                // GBC A & B Buttons (Angled)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // B Button
                    GbcRoundButton(
                        label = "B",
                        color = Color(0xFFFF1744),
                        onClick = { onAction(GbcAction.B, true) },
                        modifier = Modifier.testTag("btn_b")
                    )

                    // A Button
                    GbcRoundButton(
                        label = "A",
                        color = Color(0xFF00E5FF),
                        onClick = { onAction(GbcAction.A, true) },
                        modifier = Modifier.testTag("btn_a")
                    )
                }
            }
        }
    }
}

@Composable
fun GbcPillButton(
    label: String,
    onClick: () -> Unit,
    color: Color = Color(0xFF334155),
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun GbcRoundButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(color)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
    }
}
