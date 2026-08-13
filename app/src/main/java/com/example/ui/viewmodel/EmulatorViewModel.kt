package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import android.view.KeyEvent
import com.example.data.RomScanner
import com.example.data.ScannedRomFile
import com.example.audio.SoundEffect
import com.example.audio.SoundSynthManager
import com.example.data.database.AppDatabase
import com.example.data.database.CustomRomEntity
import com.example.data.database.HighScoreEntity
import com.example.data.database.SaveStateEntity
import com.example.data.model.BBChassisViewMode
import com.example.data.model.GbcAction
import com.example.data.model.GbcGameInfo
import com.example.data.model.GbcPaletteType
import com.example.emulator.GbcEngine
import com.example.emulator.GbcFrameData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class EmulatorUiState(
    val frameData: GbcFrameData = GbcFrameData(gameId = "brick_breaker_gbc"),
    val activeGameInfo: GbcGameInfo = GbcGameInfo.BuiltInGames[0],
    val activePaletteType: GbcPaletteType = GbcPaletteType.ORIGINAL_GBC,
    val viewMode: BBChassisViewMode = BBChassisViewMode.AUTHENTIC_BB_BOLD,
    val speedMultiplier: Float = 1.0f,
    val showLcdGrid: Boolean = true,
    val showScanlines: Boolean = true,
    val isSoundMuted: Boolean = false,
    val highScores: List<HighScoreEntity> = emptyList(),
    val saveStates: List<SaveStateEntity> = emptyList(),
    val customRoms: List<CustomRomEntity> = emptyList(),
    val isPerformanceTurboActive: Boolean = false,
    val selectedRomFolderPath: String = "",
    val scannedRomFiles: List<ScannedRomFile> = emptyList(),
    val isScanning: Boolean = false,
    val scanStatusMessage: String = "Ready to scan ROMs folder",
    val lastPhysicalKeyPressed: String = "None (Press physical BB key)"
)

class EmulatorViewModel(application: Application) : AndroidViewModel(application) {

    val soundSynth = SoundSynthManager(application)
    val engine = GbcEngine(soundSynth)

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "bb_gbc_database.db"
    ).build()

    private val _uiState = MutableStateFlow(EmulatorUiState())
    val uiState: StateFlow<EmulatorUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null

    init {
        startGameLoop()
        loadDatabaseFlows()
        initializeRomScanner()
    }

    private fun loadDatabaseFlows() {
        viewModelScope.launch {
            db.highScoreDao().getAllHighScores().collect { scores ->
                _uiState.value = _uiState.value.copy(highScores = scores)
            }
        }
        viewModelScope.launch {
            db.saveStateDao().getSaveStatesForGame(_uiState.value.activeGameInfo.id).collect { states ->
                _uiState.value = _uiState.value.copy(saveStates = states)
            }
        }
        viewModelScope.launch {
            db.customRomDao().getAllCustomRoms().collect { roms ->
                _uiState.value = _uiState.value.copy(customRoms = roms)
            }
        }
        viewModelScope.launch {
            engine.frameState.collect { frame ->
                _uiState.value = _uiState.value.copy(frameData = frame)
            }
        }
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (isActive) {
                engine.tick()
                val delayMs = (16 / _uiState.value.speedMultiplier).toLong().coerceAtLeast(4L)
                delay(delayMs)
            }
        }
    }

    fun handleGbcAction(action: GbcAction, isPressed: Boolean) {
        when (action) {
            GbcAction.SAVE -> quickSaveState()
            GbcAction.LOAD -> quickLoadState()
            GbcAction.TURBO -> toggleTurboSpeed()
            else -> engine.handleInput(action, isPressed)
        }
    }

    fun handleKeypressChar(char: Char) {
        soundSynth.playSound(SoundEffect.MOVE_BEEP)
    }

    fun selectGame(gameInfo: GbcGameInfo) {
        engine.selectGame(gameInfo.id)
        _uiState.value = _uiState.value.copy(activeGameInfo = gameInfo)
    }

    fun setPalette(type: GbcPaletteType) {
        engine.setPalette(type)
        _uiState.value = _uiState.value.copy(activePaletteType = type)
    }

    fun toggleViewMode() {
        val newMode = if (_uiState.value.viewMode == BBChassisViewMode.AUTHENTIC_BB_BOLD) {
            BBChassisViewMode.FULLSCREEN_TOUCH
        } else {
            BBChassisViewMode.AUTHENTIC_BB_BOLD
        }
        _uiState.value = _uiState.value.copy(viewMode = newMode)
        soundSynth.playSound(SoundEffect.PAUSE_TOGGLE)
    }

    fun toggleTurboSpeed() {
        val nextSpeed = when (_uiState.value.speedMultiplier) {
            1.0f -> 2.0f
            2.0f -> 4.0f
            else -> 1.0f
        }
        engine.speedMultiplier = nextSpeed
        _uiState.value = _uiState.value.copy(speedMultiplier = nextSpeed)
        soundSynth.playSound(SoundEffect.LED_CLICK)
        soundSynth.speakVoice("Speed ${nextSpeed.toInt()} x")
    }

    fun toggleLcdGrid() {
        val newVal = !_uiState.value.showLcdGrid
        engine.showLcdGrid = newVal
        _uiState.value = _uiState.value.copy(showLcdGrid = newVal)
    }

    fun toggleScanlines() {
        val newVal = !_uiState.value.showScanlines
        engine.showScanlines = newVal
        _uiState.value = _uiState.value.copy(showScanlines = newVal)
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isSoundMuted
        soundSynth.setMuted(newMuted)
        _uiState.value = _uiState.value.copy(isSoundMuted = newMuted)
    }

    fun quickSaveState() {
        val gameId = _uiState.value.activeGameInfo.id
        val slotId = "${gameId}_slot_1"
        val stateJson = engine.exportStateJson()
        val score = _uiState.value.frameData.score

        viewModelScope.launch {
            db.saveStateDao().insertSaveState(
                SaveStateEntity(
                    slotId = slotId,
                    gameId = gameId,
                    gameTitle = _uiState.value.activeGameInfo.title,
                    stateDataJson = stateJson,
                    score = score
                )
            )
            // Record High score
            if (score > 0) {
                db.highScoreDao().insertHighScore(
                    HighScoreEntity(
                        gameId = gameId,
                        gameTitle = _uiState.value.activeGameInfo.title,
                        score = score,
                        playerName = "BB_PLAYER"
                    )
                )
            }
        }

        soundSynth.playSound(SoundEffect.COIN)
        soundSynth.speakVoice("Save state created")
    }

    fun quickLoadState() {
        val gameId = _uiState.value.activeGameInfo.id
        val slotId = "${gameId}_slot_1"
        viewModelScope.launch {
            val saveState = db.saveStateDao().getSaveStateById(slotId)
            if (saveState != null) {
                engine.importStateJson(saveState.stateDataJson)
                soundSynth.playSound(SoundEffect.COIN)
            }
        }
    }

    fun addCustomRom(title: String, hexData: String) {
        val romId = "custom_rom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            db.customRomDao().insertCustomRom(
                CustomRomEntity(
                    romId = romId,
                    title = title,
                    filename = "$title.gbc",
                    romHexData = hexData
                )
            )
            soundSynth.speakVoice("Custom ROM $title added")
        }
    }

    fun initializeRomScanner() {
        viewModelScope.launch(Dispatchers.IO) {
            val defaultPath = RomScanner.ensureSampleRomsExist(getApplication())
            scanRomFolder(defaultPath)
        }
    }

    fun scanRomFolder(folderPath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(
                isScanning = true,
                selectedRomFolderPath = folderPath,
                scanStatusMessage = "Scanning $folderPath..."
            )
            val results = RomScanner.scanFolder(folderPath)
            _uiState.value = _uiState.value.copy(
                scannedRomFiles = results,
                isScanning = false,
                scanStatusMessage = "Found ${results.size} ROM files in ${folderPath.takeLast(30)}"
            )
        }
    }

    fun loadScannedRom(romFile: ScannedRomFile) {
        val gbcGameInfo = GbcGameInfo(
            id = "scanned_${romFile.fileName.hashCode()}",
            title = romFile.headerTitle,
            genre = if (romFile.isGbcColor) "Game Boy Color" else "Game Boy Mono",
            releaseYear = "ROM File",
            description = "File: ${romFile.fileName} • Size: ${romFile.fileSizeFormatted} • Path: ${romFile.filePath}",
            isCustomRom = true
        )
        selectGame(gbcGameInfo)
        soundSynth.playSound(SoundEffect.LED_CLICK)
        soundSynth.speakVoice("Loaded ROM ${romFile.headerTitle}")
    }

    fun handlePhysicalKeyEvent(keyCode: Int, isKeyDown: Boolean): Boolean {
        val action = when (keyCode) {
            // D-Pad / Trackpad inputs
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP -> GbcAction.UP
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_K, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN -> GbcAction.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_J, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> GbcAction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_L, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> GbcAction.RIGHT
            // A Button (GBC A)
            KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_NUMPAD_0 -> GbcAction.A
            // B Button (GBC B)
            KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_V, KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> GbcAction.B
            // Start Button
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_M -> GbcAction.START
            // Select Button
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT, KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_N -> GbcAction.SELECT
            // Turbo
            KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_VOLUME_UP -> GbcAction.TURBO
            // Pause
            KeyEvent.KEYCODE_P, KeyEvent.KEYCODE_VOLUME_DOWN -> GbcAction.PAUSE
            else -> null
        }

        val keyName = KeyEvent.keyCodeToString(keyCode)
        _uiState.value = _uiState.value.copy(
            lastPhysicalKeyPressed = "$keyName (${if (isKeyDown) "DOWN" else "UP"}) -> ${action?.name ?: "UNMAPPED"}"
        )

        return if (action != null) {
            handleGbcAction(action, isKeyDown)
            true
        } else {
            false
        }
    }

    fun generateBBOSManifest(): String {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <loader version="1.0">
                <application id="BerryBoyGBC_Bold9900">
                    <name>BerryBoy GBC Emulator</name>
                    <description>Native Game Boy Color Emulator for BlackBerry Bold 9900/9930 (OS 7.1)</description>
                    <version>1.4.2</version>
                    <vendor>BerryBoy Retro Labs</vendor>
                    <copyright>Copyright (c) 2026</copyright>
                    <fileset target="7.1.0">
                        <directory>bin</directory>
                        <files>
                            BerryBoy.cod
                            BerryBoy-1.cod
                            BerryBoy-2.cod
                        </files>
                    </fileset>
                    <alx>
                        <application id="com.berryboy.gbc.bold">
                            <codset>
                                <cod>BerryBoy.cod</cod>
                            </codset>
                        </application>
                    </alx>
                </application>
            </loader>
        """.trimIndent()
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        soundSynth.release()
    }
}
