package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.emulator.GbcFrameData
import kotlin.math.roundToInt

@Composable
fun GbcScreenCanvas(
    frameData: GbcFrameData,
    showLcdGrid: Boolean,
    showScanlines: Boolean,
    modifier: Modifier = Modifier
) {
    val bitmap = remember {
        Bitmap.createBitmap(160, 144, Bitmap.Config.ARGB_8888)
    }
    val imageBitmap = remember(bitmap) {
        bitmap.asImageBitmap()
    }

    bitmap.setPixels(frameData.pixels, 0, 160, 0, 0, 160, 144)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(160f / 144f)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F172A))
            .border(2.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
            .testTag("gbc_screen_canvas")
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            drawImage(
                image = imageBitmap,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.None
            )

            // CRT Scanline Shader Overlay
            if (showScanlines) {
                val scanlineColor = Color(0x33000000)
                val lineGap = 3.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = scanlineColor,
                        start = androidx.compose.ui.geometry.Offset(0f, y),
                        end = androidx.compose.ui.geometry.Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += lineGap
                }
            }

            // LCD Pixel Matrix Grid Overlay
            if (showLcdGrid) {
                val gridColor = Color(0x1A000000)
                val pixelW = size.width / 160f
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = gridColor,
                        start = androidx.compose.ui.geometry.Offset(x, 0f),
                        end = androidx.compose.ui.geometry.Offset(x, size.height),
                        strokeWidth = 0.5.dp.toPx()
                    )
                    x += pixelW
                }
            }
        }
    }
}

