package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GBCOliveBackground
import com.example.ui.theme.GBCOliveDark
import com.example.ui.theme.GBCVibrantBlue
import com.example.ui.theme.GBCVibrantGreen
import com.example.ui.theme.GBCVibrantRed
import com.example.ui.theme.GBCVibrantYellow

enum class GbcPaletteType(val displayName: String) {
    ORIGINAL_GBC("Game Boy Color (Vibrant)"),
    CLASSIC_OLIVE("Game Boy Classic (Olive LCD)"),
    POCKET_GREY("Game Boy Pocket (Greyscale)"),
    CYBERPUNK_NEON("Cyberpunk Synthwave"),
    RETRO_AMBER("Arcade Amber CRT")
}

data class GbcPalette(
    val type: GbcPaletteType,
    val bg: Color,
    val light: Color,
    val mid: Color,
    val dark: Color,
    val accent: Color
) {
    companion object {
        val OriginalGbc = GbcPalette(
            type = GbcPaletteType.ORIGINAL_GBC,
            bg = Color(0xFF0F172A),
            light = GBCVibrantYellow,
            mid = GBCVibrantGreen,
            dark = Color(0xFF1E1B4B),
            accent = GBCVibrantRed
        )

        val ClassicOlive = GbcPalette(
            type = GbcPaletteType.CLASSIC_OLIVE,
            bg = GBCOliveBackground,
            light = Color(0xFF9BBC0F),
            mid = Color(0xFF8BAC0F),
            dark = GBCOliveDark,
            accent = Color(0xFF0F380F)
        )

        val PocketGrey = GbcPalette(
            type = GbcPaletteType.POCKET_GREY,
            bg = Color(0xFFE0E0E0),
            light = Color(0xFFA0A0A0),
            mid = Color(0xFF505050),
            dark = Color(0xFF101010),
            accent = Color(0xFF000000)
        )

        val CyberpunkNeon = GbcPalette(
            type = GbcPaletteType.CYBERPUNK_NEON,
            bg = Color(0xFF0D0221),
            light = Color(0xFFFF007F),
            mid = Color(0xFF00F0FF),
            dark = Color(0xFF240046),
            accent = Color(0xFF7B2CBF)
        )

        val RetroAmber = GbcPalette(
            type = GbcPaletteType.RETRO_AMBER,
            bg = Color(0xFF1A0F00),
            light = Color(0xFFFFB703),
            mid = Color(0xFFFB8500),
            dark = Color(0xFF3D1E00),
            accent = Color(0xFFFFF099)
        )

        fun getPalette(type: GbcPaletteType): GbcPalette = when (type) {
            GbcPaletteType.ORIGINAL_GBC -> OriginalGbc
            GbcPaletteType.CLASSIC_OLIVE -> ClassicOlive
            GbcPaletteType.POCKET_GREY -> PocketGrey
            GbcPaletteType.CYBERPUNK_NEON -> CyberpunkNeon
            GbcPaletteType.RETRO_AMBER -> RetroAmber
        }
    }
}

enum class GbcAction {
    UP, DOWN, LEFT, RIGHT, A, B, START, SELECT, TURBO, PAUSE, SAVE, LOAD
}

data class GbcGameInfo(
    val id: String,
    val title: String,
    val genre: String,
    val releaseYear: String,
    val description: String,
    val iconResId: Int? = null,
    val isCustomRom: Boolean = false
) {
    companion object {
        val BuiltInGames = listOf(
            GbcGameInfo(
                id = "brick_breaker_gbc",
                title = "Brick Breaker Bold GBC",
                genre = "Arcade / Physics",
                releaseYear = "1999 GBC / 2011 BB",
                description = "The classic BlackBerry Brick Breaker reimagined in 8-bit GBC color! Multi-colored bricks, laser paddle powerups, and speed scaling."
            ),
            GbcGameInfo(
                id = "pixel_quest",
                title = "Pixel Quest: Color Legend",
                genre = "Action RPG",
                releaseYear = "1998",
                description = "Explore dungeon mazes, fight pixel slimes and skeleton bosses, collect health hearts, and level up your hero."
            ),
            GbcGameInfo(
                id = "space_ace",
                title = "Space Ace 1999",
                genre = "Vertical Shmup",
                releaseYear = "1999",
                description = "Piloting starship Interceptor 7. Shoot through alien armadas, dodge plasma blasts, and destroy colossal motherships."
            ),
            GbcGameInfo(
                id = "cyber_snake",
                title = "Retro Cyber Snake GBC",
                genre = "Classic Arcade",
                releaseYear = "2000",
                description = "Guiding the neon viper to collect GBC power-pellets. Dodge walls and self-collision at hyper speed."
            ),
            GbcGameInfo(
                id = "tetri_blocks",
                title = "Tetri-Blocks 8-Bit",
                genre = "Puzzle", releaseYear = "1998",
                description = "Drop, rotate, and clear lines in this iconic 8-bit GBC block builder with classic chiptune soundtrack."
            )
        )
    }
}

enum class BBChassisViewMode {
    AUTHENTIC_BB_BOLD, // Shows realistic BlackBerry Bold 9900/9930 physical chassis, keyboard & trackpad
    FULLSCREEN_TOUCH    // Focuses on GBC screen with translucent tactile touch overlay
}

data class BBKeyMapping(
    val keyChar: String,
    val action: GbcAction,
    val label: String
)
