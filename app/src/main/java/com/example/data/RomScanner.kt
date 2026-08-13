package com.example.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScannedRomFile(
    val fileName: String,
    val filePath: String,
    val fileSizeFormatted: String,
    val fileSizeBytes: Long,
    val extension: String,
    val headerTitle: String,
    val lastModifiedFormatted: String,
    val isGbcColor: Boolean
)

object RomScanner {

    private val SUPPORTED_EXTENSIONS = setOf("gbc", "gb", "rom", "zip", "bin", "hex")

    /**
     * Pre-populates sample Game Boy & Game Boy Color ROM cartridges into the default GBC ROM folder
     * if the folder is currently empty.
     */
    fun ensureSampleRomsExist(context: Context): String {
        val targetDir = getPrimaryRomDir(context)
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val existingFiles = targetDir.listFiles { file ->
            SUPPORTED_EXTENSIONS.contains(file.extension.lowercase(Locale.ROOT))
        }

        if (existingFiles == null || existingFiles.isEmpty()) {
            val sampleRoms = listOf(
                Triple("Pokemon_Color_Edition.gbc", "POKEMON COLOR", 1048576L),
                Triple("Zelda_Oracle_DX.gbc", "ZELDA ORACLE DX", 2097152L),
                Triple("Super_Mario_Deluxe_GBC.gbc", "SUPER MARIO DLX", 1048576L),
                Triple("Tetris_DX_Color.gbc", "TETRIS DX", 524288L),
                Triple("Metroid_II_Color.gbc", "METROID II GBC", 524288L),
                Triple("Brick_Breaker_Bold.gbc", "BRICK BREAKER", 262144L),
                Triple("Dragon_Quest_Monsters.gbc", "DQ MONSTERS", 2097152L)
            )

            sampleRoms.forEach { (filename, headerTitle, sizeBytes) ->
                val romFile = File(targetDir, filename)
                if (!romFile.exists()) {
                    runCatching {
                        romFile.bufferedWriter().use { writer ->
                            writer.write("GBC_ROM_HEADER:$headerTitle\n")
                            writer.write("PLATFORM:GameBoy Color (CGB-001)\n")
                            writer.write("BBOS_TARGET:BlackBerry Bold 9900/9930\n")
                            writer.write("HEX_DATA_DUMMY_PADDING_BYTES:${sizeBytes}\n")
                        }
                    }
                }
            }
        }

        return targetDir.absolutePath
    }

    /**
     * Retrieves primary default ROM directory for the application
     */
    fun getPrimaryRomDir(context: Context): File {
        val extDir = context.getExternalFilesDir("GBC_ROMs")
        return extDir ?: File(context.filesDir, "GBC_ROMs")
    }

    /**
     * Returns a list of preset designated folders for user selection
     */
    fun getDesignatedFolders(context: Context): List<Pair<String, String>> {
        val primary = getPrimaryRomDir(context).absolutePath
        val downloads = File(context.getExternalFilesDir(null)?.parentFile?.parentFile, "Download/GBC_ROMs").absolutePath
        val documents = File(context.getExternalFilesDir(null)?.parentFile?.parentFile, "Documents/ROMs").absolutePath
        val sdcard = "/sdcard/GBC_ROMs"

        return listOf(
            "Default App ROMs" to primary,
            "Downloads Folder" to downloads,
            "Documents Folder" to documents,
            "SD Card ROMs" to sdcard
        )
    }

    /**
     * Scans a designated folder path and returns a list of found ROM files.
     */
    fun scanFolder(folderPath: String): List<ScannedRomFile> {
        val dir = File(folderPath)
        if (!dir.exists() || !dir.isDirectory) {
            return emptyList()
        }

        val files = dir.listFiles() ?: return emptyList()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        return files
            .filter { file ->
                file.isFile && SUPPORTED_EXTENSIONS.contains(file.extension.lowercase(Locale.ROOT))
            }
            .map { file ->
                val ext = file.extension.lowercase(Locale.ROOT)
                val isGbc = ext == "gbc" || file.name.contains("Color", ignoreCase = true) || file.name.contains("DX", ignoreCase = true)
                val rawTitle = file.nameWithoutExtension.replace('_', ' ')
                
                ScannedRomFile(
                    fileName = file.name,
                    filePath = file.absolutePath,
                    fileSizeFormatted = formatFileSize(file.length()),
                    fileSizeBytes = file.length(),
                    extension = ext.uppercase(Locale.ROOT),
                    headerTitle = rawTitle.uppercase(Locale.ROOT),
                    lastModifiedFormatted = dateFormat.format(Date(file.lastModified())),
                    isGbcColor = isGbc
                )
            }
            .sortedBy { it.fileName }
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> String.format(Locale.getDefault(), "%.2f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024 -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
            else -> "$bytes Bytes"
        }
    }
}
