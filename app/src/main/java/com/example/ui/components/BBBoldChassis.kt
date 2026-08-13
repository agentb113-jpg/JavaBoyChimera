package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GbcAction
import com.example.emulator.GbcFrameData
import com.example.ui.theme.BBBoldBezelSilver
import com.example.ui.theme.BBBoldKeyDark
import com.example.ui.theme.BBBoldKeyText
import com.example.ui.theme.BBBoldObsidian
import com.example.ui.theme.BBBoldTrackpadRim

@Composable
fun BBBoldChassis(
    frameData: GbcFrameData,
    showLcdGrid: Boolean,
    showScanlines: Boolean,
    onAction: (GbcAction, Boolean) -> Unit,
    onKeypressChar: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    // LED Flashing Animation
    val infiniteTransition = rememberInfiniteTransition(label = "LED")
    val ledAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "LedAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .border(3.dp, BBBoldBezelSilver, RoundedCornerShape(24.dp))
            .testTag("bb_bold_chassis"),
        color = BBBoldObsidian,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- TOP EARPIECE & LED INDICATOR BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speaker Grill
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF262C36))
                        .border(1.dp, BBBoldBezelSilver, RoundedCornerShape(4.dp))
                )

                // Signature "BlackBerry" text
                Text(
                    text = "BlackBerry",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BBBoldBezelSilver,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 2.sp
                )

                // Active Status LED Light
                val ledColorInt = frameData.ledColor
                val ledColor = if (ledColorInt != 0) Color(ledColorInt).copy(alpha = ledAlpha) else Color(0xFF00E676).copy(alpha = ledAlpha)

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ledColor)
                        .border(1.dp, Color.White, CircleShape)
                        .testTag("status_led_light")
                )
            }

            // --- BLACKBERRY OS STATUS BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E242E), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SignalCellular4Bar, contentDescription = "3G", tint = Color.LightGray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "3G BES", fontSize = 10.sp, color = Color.LightGray, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = if (frameData.statusText.isNotEmpty()) frameData.statusText else "GBC 12:30",
                    fontSize = 10.sp,
                    color = Color(0xFFFFB703),
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Wifi, contentDescription = "WiFi", tint = Color.LightGray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.BatteryFull, contentDescription = "Battery", tint = Color.Green, modifier = Modifier.size(12.dp))
                }
            }

            // --- GBC SCREEN VIEWPORT ---
            GbcScreenCanvas(
                frameData = frameData,
                showLcdGrid = showLcdGrid,
                showScanlines = showScanlines,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // --- MIDDLE MENU BUTTONS & OPTICAL TRACKPAD BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF232934), Color(0xFF12161E))), RoundedCornerShape(8.dp))
                    .border(1.dp, BBBoldTrackpadRim, RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Call Send Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onAction(GbcAction.A, true) }
                        .testTag("btn_bb_call"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call Send A", tint = Color(0xFF00E676), modifier = Modifier.size(18.dp))
                }

                // BB Menu Key
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onAction(GbcAction.START, true) }
                        .testTag("btn_bb_menu"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "BB Menu Start", tint = BBBoldBezelSilver, modifier = Modifier.size(18.dp))
                }

                // Central Optical Trackpad with Touch Gestures
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF0F172A))))
                        .border(2.dp, Color(0xFFFFB703), CircleShape)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                if (Math.abs(dragAmount.x) > Math.abs(dragAmount.y)) {
                                    if (dragAmount.x > 5f) onAction(GbcAction.RIGHT, true)
                                    else if (dragAmount.x < -5f) onAction(GbcAction.LEFT, true)
                                } else {
                                    if (dragAmount.y > 5f) onAction(GbcAction.DOWN, true)
                                    else if (dragAmount.y < -5f) onAction(GbcAction.UP, true)
                                }
                            }
                        }
                        .clickable { onAction(GbcAction.A, true) }
                        .testTag("bb_trackpad"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color(0xFF64748B), CircleShape)
                    )
                }

                // Back / Esc Key
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onAction(GbcAction.B, true) }
                        .testTag("btn_bb_back"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "ESC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BBBoldBezelSilver)
                }

                // End Call Key
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onAction(GbcAction.PAUSE, true) }
                        .testTag("btn_bb_end"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End Call Pause", tint = Color(0xFFFF1744), modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // --- FULL QWERTY KEYBOARD LAYOUT (35 KEYS) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0D1016), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF1E2634), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Fret 1 & Row 1
                FretLine()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BBKey("1 Q", 'Q') { onKeypressChar('Q'); onAction(GbcAction.UP, true) }
                    BBKey("2 W", 'W') { onKeypressChar('W'); onAction(GbcAction.UP, true) }
                    BBKey("3 E", 'E') { onKeypressChar('E'); onAction(GbcAction.TURBO, true) }
                    BBKey("4 R", 'R') { onKeypressChar('R') }
                    BBKey("5 T", 'T') { onKeypressChar('T') }
                    BBKey("6 Y", 'Y') { onKeypressChar('Y') }
                    BBKey("7 U", 'U') { onKeypressChar('U') }
                    BBKey("8 I", 'I') { onKeypressChar('I') }
                    BBKey("9 O", 'O') { onKeypressChar('O') }
                    BBKey("0 P", 'P') { onKeypressChar('P'); onAction(GbcAction.PAUSE, true) }
                }

                // Fret 2 & Row 2
                FretLine()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BBKey("! A", 'A') { onKeypressChar('A'); onAction(GbcAction.LEFT, true) }
                    BBKey("@ S", 'S') { onKeypressChar('S'); onAction(GbcAction.DOWN, true) }
                    BBKey("# D", 'D') { onKeypressChar('D'); onAction(GbcAction.RIGHT, true) }
                    BBKey("$ F", 'F') { onKeypressChar('F') }
                    BBKey("% G", 'G') { onKeypressChar('G') }
                    BBKey("^ H", 'H') { onKeypressChar('H') }
                    BBKey("& J", 'J') { onKeypressChar('J') }
                    BBKey("* K", 'K') { onKeypressChar('K') }
                    BBKey("( L", 'L') { onKeypressChar('L') }
                    BBKey("DEL", ' ') { onKeypressChar(' ') }
                }

                // Fret 3 & Row 3
                FretLine()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BBKey("ALT", ' ') { onAction(GbcAction.SELECT, true) }
                    BBKey("Z", 'Z') { onKeypressChar('Z'); onAction(GbcAction.B, true) }
                    BBKey("X", 'X') { onKeypressChar('X'); onAction(GbcAction.A, true) }
                    BBKey("C", 'C') { onKeypressChar('C') }
                    BBKey("V", 'V') { onKeypressChar('V') }
                    BBKey("B", 'B') { onKeypressChar('B') }
                    BBKey("N", 'N') { onKeypressChar('N') }
                    BBKey("M", 'M') { onKeypressChar('M') }
                    BBKey("$", ' ') { onAction(GbcAction.TURBO, true) }
                    BBKey("ENTER", '\n') { onKeypressChar('\n'); onAction(GbcAction.START, true) }
                }

                // Bottom Space Bar & Modifiers
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    BBKey("aA", ' ') {}
                    BBKey("0 0", ' ') {}
                    // Space Bar
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF2A3240), Color(0xFF161B24))))
                            .border(1.dp, Color(0xFF3B475A), RoundedCornerShape(4.dp))
                            .clickable { onAction(GbcAction.SELECT, true) }
                            .testTag("bb_spacebar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "SPACE (SELECT)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BBBoldKeyText)
                    }
                    BBKey("SYM", ' ') { onAction(GbcAction.SAVE, true) }
                    BBKey("aA", ' ') {}
                }
            }
        }
    }
}

@Composable
fun FretLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, BBBoldBezelSilver, Color.Transparent)))
    )
}

@Composable
fun BBKey(
    text: String,
    char: Char,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(28.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF28303C), Color(0xFF141820))))
            .border(1.dp, Color(0xFF333D4C), RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .testTag("key_$char"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = BBBoldKeyText,
            textAlign = TextAlign.Center
        )
    }
}
