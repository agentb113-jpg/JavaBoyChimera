package com.example.emulator

import androidx.compose.ui.graphics.Color
import com.example.data.model.GbcAction
import com.example.data.model.GbcPalette
import com.example.data.model.GbcPaletteType
import com.example.audio.SoundEffect
import com.example.audio.SoundSynthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

data class GbcFrameData(
    val gameId: String,
    val width: Int = 160,
    val height: Int = 144,
    val pixels: IntArray = IntArray(160 * 144), // ARGB colors
    val score: Int = 0,
    val level: Int = 1,
    val lives: Int = 3,
    val gameOver: Boolean = false,
    val statusText: String = "",
    val ledColor: Int = 0x000000 // 0x000000 = off, 0xFF0000 = Red, 0x00FF00 = Green, 0xFFB703 = Amber
)

class GbcEngine(private val soundSynth: SoundSynthManager) {

    private val _frameState = MutableStateFlow(GbcFrameData(gameId = "brick_breaker_gbc"))
    val frameState: StateFlow<GbcFrameData> = _frameState.asStateFlow()

    var activeGameId: String = "brick_breaker_gbc"
        private set

    var currentPalette: GbcPalette = GbcPalette.OriginalGbc
        private set

    var speedMultiplier: Float = 1.0f // 1.0x, 2.0x, 4.0x
    var showLcdGrid: Boolean = true
    var showScanlines: Boolean = true

    // Internal Game States
    private var score = 0
    private var level = 1
    private var lives = 3
    private var gameOver = false
    private var statusMsg = "READY"
    private var frameCounter = 0

    // Game 1: Brick Breaker State
    private var paddleX = 65.0f
    private val paddleWidth = 30.0f
    private val paddleHeight = 6.0f
    private var ballX = 80.0f
    private var ballY = 100.0f
    private var ballVx = 2.2f
    private var ballVy = -2.2f
    private val ballRadius = 3.0f
    private val brickRows = 5
    private val brickCols = 8
    private val bricks = Array(brickRows) { BooleanArray(brickCols) { true } }
    private val brickColors = intArrayOf(0xFFFF1744.toInt(), 0xFFFFEA00.toInt(), 0xFF00E676.toInt(), 0xFF00E5FF.toInt(), 0xFFE040FB.toInt())

    // Game 2: Pixel Quest RPG State
    private var playerX = 80.0f
    private var playerY = 72.0f
    private var playerFacing = 0 // 0=down, 1=up, 2=left, 3=right
    private var isAttacking = false
    private var attackTimer = 0
    private var heroHp = 5
    private val enemies = mutableListOf<RPGEnemy>()

    data class RPGEnemy(var x: Float, var y: Float, var type: Int, var hp: Int, var vx: Float, var vy: Float)

    // Game 3: Space Ace Shooter State
    private var shipX = 70.0f
    private var shipY = 120.0f
    private val lasers = mutableListOf<PointF>()
    private val alienFleet = mutableListOf<AlienShip>()
    private val stars = Array(30) { PointF(Random.nextFloat() * 160f, Random.nextFloat() * 144f) }

    data class PointF(var x: Float, var y: Float)
    data class AlienShip(var x: Float, var y: Float, var hp: Int, val type: Int)

    // Game 4: Retro Cyber Snake State
    private var snakeHeadX = 10
    private var snakeHeadY = 9
    private var snakeDirX = 1
    private var snakeDirY = 0
    private val snakeBody = mutableListOf<Pair<Int, Int>>()
    private var foodX = 5
    private var foodY = 5
    private var snakeSpeedTimer = 0

    // Game 5: Tetri-Blocks State
    private val tetrisGrid = Array(18) { IntArray(10) { 0 } }
    private var currentBlockType = 1
    private var currentBlockX = 4
    private var currentBlockY = 0
    private var currentRot = 0
    private var dropTimer = 0

    fun selectGame(gameId: String) {
        activeGameId = gameId
        resetGame()
        soundSynth.playSound(SoundEffect.PAUSE_TOGGLE)
        soundSynth.speakVoice("${gameId.replace('_', ' ')} loaded")
    }

    fun setPalette(type: GbcPaletteType) {
        currentPalette = GbcPalette.getPalette(type)
        soundSynth.playSound(SoundEffect.LED_CLICK)
    }

    fun resetGame() {
        score = 0
        level = 1
        lives = 3
        gameOver = false
        statusMsg = "GAME STARTED"
        frameCounter = 0

        when (activeGameId) {
            "brick_breaker_gbc" -> resetBrickBreaker()
            "pixel_quest" -> resetPixelQuest()
            "space_ace" -> resetSpaceAce()
            "cyber_snake" -> resetCyberSnake()
            "tetri_blocks" -> resetTetris()
            else -> resetBrickBreaker()
        }
    }

    fun handleInput(action: GbcAction, isPressed: Boolean) {
        if (!isPressed) return

        if (gameOver && (action == GbcAction.A || action == GbcAction.START)) {
            resetGame()
            return
        }

        soundSynth.playSound(SoundEffect.MOVE_BEEP)

        when (activeGameId) {
            "brick_breaker_gbc" -> {
                when (action) {
                    GbcAction.LEFT -> paddleX = (paddleX - 12f).coerceAtLeast(0f)
                    GbcAction.RIGHT -> paddleX = (paddleX + 12f).coerceAtMost(160f - paddleWidth)
                    GbcAction.A, GbcAction.TURBO -> {
                        // Launch ball or speedup paddle
                        if (ballVy == 0f) ballVy = -2.5f
                    }
                    else -> {}
                }
            }
            "pixel_quest" -> {
                when (action) {
                    GbcAction.UP -> { playerY = (playerY - 4f).coerceAtLeast(10f); playerFacing = 1 }
                    GbcAction.DOWN -> { playerY = (playerY + 4f).coerceAtMost(130f); playerFacing = 0 }
                    GbcAction.LEFT -> { playerX = (playerX - 4f).coerceAtLeast(10f); playerFacing = 2 }
                    GbcAction.RIGHT -> { playerX = (playerX + 4f).coerceAtMost(150f); playerFacing = 3 }
                    GbcAction.A -> {
                        isAttacking = true
                        attackTimer = 6
                        soundSynth.playSound(SoundEffect.LASER)
                    }
                    else -> {}
                }
            }
            "space_ace" -> {
                when (action) {
                    GbcAction.LEFT -> shipX = (shipX - 6f).coerceAtLeast(4f)
                    GbcAction.RIGHT -> shipX = (shipX + 6f).coerceAtMost(146f)
                    GbcAction.UP -> shipY = (shipY - 5f).coerceAtLeast(20f)
                    GbcAction.DOWN -> shipY = (shipY + 5f).coerceAtMost(130f)
                    GbcAction.A, GbcAction.TURBO -> {
                        lasers.add(PointF(shipX + 6f, shipY))
                        lasers.add(PointF(shipX + 12f, shipY))
                        soundSynth.playSound(SoundEffect.LASER)
                    }
                    else -> {}
                }
            }
            "cyber_snake" -> {
                when (action) {
                    GbcAction.UP -> if (snakeDirY != 1) { snakeDirX = 0; snakeDirY = -1 }
                    GbcAction.DOWN -> if (snakeDirY != -1) { snakeDirX = 0; snakeDirY = 1 }
                    GbcAction.LEFT -> if (snakeDirX != 1) { snakeDirX = -1; snakeDirY = 0 }
                    GbcAction.RIGHT -> if (snakeDirX != -1) { snakeDirX = 1; snakeDirY = 0 }
                    else -> {}
                }
            }
            "tetri_blocks" -> {
                when (action) {
                    GbcAction.LEFT -> moveTetrisBlock(-1, 0)
                    GbcAction.RIGHT -> moveTetrisBlock(1, 0)
                    GbcAction.DOWN -> moveTetrisBlock(0, 1)
                    GbcAction.A -> rotateTetrisBlock()
                    else -> {}
                }
            }
        }
    }

    fun tick() {
        if (gameOver) {
            renderGameOverFrame()
            return
        }

        frameCounter++
        val pixels = IntArray(160 * 144) { currentPalette.bg.toArgbInt() }
        var activeLed = 0x000000

        when (activeGameId) {
            "brick_breaker_gbc" -> updateAndRenderBrickBreaker(pixels)
            "pixel_quest" -> updateAndRenderPixelQuest(pixels)
            "space_ace" -> updateAndRenderSpaceAce(pixels)
            "cyber_snake" -> updateAndRenderCyberSnake(pixels)
            "tetri_blocks" -> updateAndRenderTetris(pixels)
            else -> updateAndRenderBrickBreaker(pixels)
        }

        if (lives <= 1) activeLed = 0xFF0000 // Flash red on critical health
        else if (speedMultiplier > 1.5f) activeLed = 0xFFB703 // Amber on Turbo

        _frameState.value = GbcFrameData(
            gameId = activeGameId,
            pixels = pixels,
            score = score,
            level = level,
            lives = lives,
            gameOver = gameOver,
            statusText = statusMsg,
            ledColor = activeLed
        )
    }

    // --- GAME 1: BRICK BREAKER ---
    private fun resetBrickBreaker() {
        paddleX = 65.0f
        ballX = 80.0f
        ballY = 110.0f
        ballVx = 2.0f
        ballVy = -2.2f
        for (r in 0 until brickRows) {
            for (c in 0 until brickCols) {
                bricks[r][c] = true
            }
        }
    }

    private fun updateAndRenderBrickBreaker(pixels: IntArray) {
        // Update Ball
        ballX += ballVx
        ballY += ballVy

        // Wall collisions
        if (ballX <= ballRadius) { ballX = ballRadius; ballVx = -ballVx; soundSynth.playSound(SoundEffect.BRICK_HIT) }
        if (ballX >= 160f - ballRadius) { ballX = 160f - ballRadius; ballVx = -ballVx; soundSynth.playSound(SoundEffect.BRICK_HIT) }
        if (ballY <= 14f) { ballY = 14f; ballVy = -ballVy; soundSynth.playSound(SoundEffect.BRICK_HIT) }

        // Paddle collision
        val paddleY = 130f
        if (ballY + ballRadius >= paddleY && ballY - ballRadius <= paddleY + paddleHeight) {
            if (ballX >= paddleX && ballX <= paddleX + paddleWidth) {
                ballY = paddleY - ballRadius
                ballVy = -Math.abs(ballVy)
                // Angle based on hit offset
                val hitOffset = (ballX - (paddleX + paddleWidth / 2f)) / (paddleWidth / 2f)
                ballVx = hitOffset * 2.8f
                soundSynth.playSound(SoundEffect.MOVE_BEEP)
            }
        }

        // Bottom drop
        if (ballY >= 142f) {
            lives--
            soundSynth.playSound(SoundEffect.EXPLOSION)
            if (lives <= 0) {
                gameOver = true
                statusMsg = "GAME OVER"
                soundSynth.playSound(SoundEffect.GAME_OVER)
            } else {
                ballX = paddleX + paddleWidth / 2f
                ballY = 110f
                ballVy = -2.0f
            }
        }

        // Brick collisions
        val brickW = 18
        val brickH = 8
        val startX = 8
        val startY = 20

        var remainingBricks = 0
        for (r in 0 until brickRows) {
            for (c in 0 until brickCols) {
                if (bricks[r][c]) {
                    remainingBricks++
                    val bx = startX + c * (brickW + 1)
                    val by = startY + r * (brickH + 1)

                    if (ballX + ballRadius >= bx && ballX - ballRadius <= bx + brickW &&
                        ballY + ballRadius >= by && ballY - ballRadius <= by + brickH
                    ) {
                        bricks[r][c] = false
                        ballVy = -ballVy
                        score += 100 * level
                        soundSynth.playSound(SoundEffect.BRICK_HIT)
                        break
                    }
                }
            }
        }

        if (remainingBricks == 0) {
            level++
            score += 500
            soundSynth.playSound(SoundEffect.COIN)
            resetBrickBreaker()
        }

        // Render Top Bar
        drawText(pixels, "SCORE:${score.toString().padStart(5, '0')}", 4, 2, currentPalette.light.toArgbInt())
        drawText(pixels, "L:$level H:$lives", 110, 2, currentPalette.accent.toArgbInt())

        // Render Bricks
        for (r in 0 until brickRows) {
            for (c in 0 until brickCols) {
                if (bricks[r][c]) {
                    val bx = startX + c * (brickW + 1)
                    val by = startY + r * (brickH + 1)
                    val color = brickColors[r % brickColors.size]
                    drawRect(pixels, bx, by, brickW, brickH, color)
                    // Border shadow
                    drawRect(pixels, bx, by + brickH - 1, brickW, 1, 0xFF000000.toInt())
                }
            }
        }

        // Render Paddle
        drawRect(pixels, paddleX.toInt(), paddleY.toInt(), paddleWidth.toInt(), paddleHeight.toInt(), currentPalette.light.toArgbInt())
        // Render Ball
        drawCircle(pixels, ballX.toInt(), ballY.toInt(), ballRadius.toInt(), currentPalette.accent.toArgbInt())
    }

    // --- GAME 2: PIXEL QUEST RPG ---
    private fun resetPixelQuest() {
        playerX = 80f
        playerY = 72f
        heroHp = 5
        enemies.clear()
        spawnRPGEnemies()
    }

    private fun spawnRPGEnemies() {
        for (i in 0 until (3 + level)) {
            enemies.add(RPGEnemy(Random.nextFloat() * 120f + 20f, Random.nextFloat() * 80f + 30f, i % 2, 2, (Random.nextFloat() - 0.5f) * 1.2f, (Random.nextFloat() - 0.5f) * 1.2f))
        }
    }

    private fun updateAndRenderPixelQuest(pixels: IntArray) {
        // Enemy logic
        val enemyIterator = enemies.iterator()
        while (enemyIterator.hasNext()) {
            val e = enemyIterator.next()
            e.x += e.vx
            e.y += e.vy
            if (e.x < 10 || e.x > 150) e.vx = -e.vx
            if (e.y < 20 || e.y > 130) e.vy = -e.vy

            // Player hit check
            if (Math.abs(e.x - playerX) < 10 && Math.abs(e.y - playerY) < 10) {
                heroHp--
                soundSynth.playSound(SoundEffect.EXPLOSION)
                e.x += e.vx * 10
                if (heroHp <= 0) {
                    gameOver = true
                    statusMsg = "HERO FALLEN"
                    soundSynth.playSound(SoundEffect.GAME_OVER)
                }
            }

            // Attack check
            if (isAttacking) {
                if (Math.abs(e.x - playerX) < 22 && Math.abs(e.y - playerY) < 22) {
                    e.hp--
                    soundSynth.playSound(SoundEffect.BRICK_HIT)
                    if (e.hp <= 0) {
                        enemyIterator.remove()
                        score += 250
                    }
                }
            }
        }

        if (isAttacking) {
            attackTimer--
            if (attackTimer <= 0) isAttacking = false
        }

        if (enemies.isEmpty()) {
            level++
            score += 1000
            soundSynth.playSound(SoundEffect.COIN)
            spawnRPGEnemies()
        }

        // Draw HUD
        drawText(pixels, "HP:${"♥".repeat(heroHp)}", 4, 2, 0xFFFF1744.toInt())
        drawText(pixels, "SCR:$score", 100, 2, currentPalette.light.toArgbInt())

        // Draw Player Sprite (Hero)
        drawRect(pixels, playerX.toInt() - 4, playerY.toInt() - 6, 8, 12, currentPalette.light.toArgbInt())
        // Sword attack arc
        if (isAttacking) {
            val sx = when (playerFacing) { 2 -> playerX - 12; 3 -> playerX + 8; else -> playerX - 2 }
            val sy = when (playerFacing) { 1 -> playerY - 12; 0 -> playerY + 8; else -> playerY - 2 }
            drawRect(pixels, sx.toInt(), sy.toInt(), 10, 10, currentPalette.accent.toArgbInt())
        }

        // Draw Enemies (Slimes / Goblins)
        for (e in enemies) {
            val color = if (e.type == 0) 0xFF00E676.toInt() else 0xFFE040FB.toInt()
            drawCircle(pixels, e.x.toInt(), e.y.toInt(), 5, color)
        }
    }

    // --- GAME 3: SPACE ACE SHOOTER ---
    private fun resetSpaceAce() {
        shipX = 74f
        shipY = 120f
        lasers.clear()
        alienFleet.clear()
        spawnAliens()
    }

    private fun spawnAliens() {
        for (row in 0 until 3) {
            for (col in 0 until 6) {
                alienFleet.add(AlienShip(15f + col * 22f, 25f + row * 18f, 1, row))
            }
        }
    }

    private fun updateAndRenderSpaceAce(pixels: IntArray) {
        // Starfield background
        for (star in stars) {
            star.y += 1.5f
            if (star.y > 144f) star.y = 0f
            drawPixel(pixels, star.x.toInt(), star.y.toInt(), 0xFF64748B.toInt())
        }

        // Update Lasers
        val laserIterator = lasers.iterator()
        while (laserIterator.hasNext()) {
            val laser = laserIterator.next()
            laser.y -= 5f
            if (laser.y < 0) laserIterator.remove()
        }

        // Update Alien Ships
        val alienIterator = alienFleet.iterator()
        while (alienIterator.hasNext()) {
            val alien = alienIterator.next()
            alien.y += 0.2f + (level * 0.05f)

            if (alien.y > 130f) {
                lives--
                alienIterator.remove()
                soundSynth.playSound(SoundEffect.EXPLOSION)
                if (lives <= 0) {
                    gameOver = true
                    statusMsg = "EARTH DESTROYED"
                    soundSynth.playSound(SoundEffect.GAME_OVER)
                }
            }

            // Laser hit collision
            val lIter = lasers.iterator()
            while (lIter.hasNext()) {
                val l = lIter.next()
                if (Math.abs(l.x - alien.x) < 8 && Math.abs(l.y - alien.y) < 8) {
                    alien.hp--
                    lIter.remove()
                    soundSynth.playSound(SoundEffect.BRICK_HIT)
                    if (alien.hp <= 0) {
                        alienIterator.remove()
                        score += 150
                        break
                    }
                }
            }
        }

        if (alienFleet.isEmpty()) {
            level++
            score += 1000
            soundSynth.playSound(SoundEffect.COIN)
            spawnAliens()
        }

        // Draw HUD
        drawText(pixels, "SCORE:$score", 4, 2, currentPalette.light.toArgbInt())
        drawText(pixels, "LIVES:$lives", 110, 2, 0xFFFF1744.toInt())

        // Draw Player Ship
        drawTriangle(pixels, shipX.toInt() + 6, shipY.toInt() - 6, shipX.toInt(), shipY.toInt() + 10, shipX.toInt() + 12, shipY.toInt() + 10, currentPalette.light.toArgbInt())

        // Draw Lasers
        for (l in lasers) {
            drawRect(pixels, l.x.toInt(), l.y.toInt(), 2, 6, 0xFFFFEA00.toInt())
        }

        // Draw Alien Ships
        for (a in alienFleet) {
            val color = if (a.type == 0) 0xFFFF1744.toInt() else if (a.type == 1) 0xFF00E5FF.toInt() else 0xFFFFEA00.toInt()
            drawRect(pixels, a.x.toInt() - 5, a.y.toInt() - 4, 10, 8, color)
        }
    }

    // --- GAME 4: RETRO CYBER SNAKE ---
    private fun resetCyberSnake() {
        snakeHeadX = 10
        snakeHeadY = 9
        snakeDirX = 1
        snakeDirY = 0
        snakeBody.clear()
        snakeBody.add(Pair(9, 9))
        snakeBody.add(Pair(8, 9))
        spawnFood()
    }

    private fun spawnFood() {
        foodX = Random.nextInt(2, 18)
        foodY = Random.nextInt(3, 16)
    }

    private fun updateAndRenderCyberSnake(pixels: IntArray) {
        snakeSpeedTimer++
        val moveThreshold = (10 - level).coerceAtLeast(3)

        if (snakeSpeedTimer >= moveThreshold) {
            snakeSpeedTimer = 0

            // Move snake body
            for (i in snakeBody.size - 1 downTo 1) {
                snakeBody[i] = snakeBody[i - 1]
            }
            if (snakeBody.isNotEmpty()) {
                snakeBody[0] = Pair(snakeHeadX, snakeHeadY)
            }

            snakeHeadX += snakeDirX
            snakeHeadY += snakeDirY

            // Collision walls
            if (snakeHeadX < 1 || snakeHeadX > 18 || snakeHeadY < 2 || snakeHeadY > 16) {
                gameOver = true
                statusMsg = "CRASHED!"
                soundSynth.playSound(SoundEffect.EXPLOSION)
            }

            // Food collision
            if (snakeHeadX == foodX && snakeHeadY == foodY) {
                score += 200
                soundSynth.playSound(SoundEffect.COIN)
                snakeBody.add(Pair(snakeHeadX, snakeHeadY))
                spawnFood()
            }
        }

        // Draw HUD
        drawText(pixels, "SNAKE SCORE:$score", 4, 2, currentPalette.light.toArgbInt())

        val gridScale = 8
        // Draw Border
        drawRect(pixels, 8, 16, 144, 120, 0xFF334155.toInt())

        // Draw Food
        drawRect(pixels, foodX * gridScale, foodY * gridScale, gridScale - 1, gridScale - 1, 0xFFFF1744.toInt())

        // Draw Snake Head & Body
        drawRect(pixels, snakeHeadX * gridScale, snakeHeadY * gridScale, gridScale - 1, gridScale - 1, currentPalette.light.toArgbInt())
        for (segment in snakeBody) {
            drawRect(pixels, segment.first * gridScale, segment.second * gridScale, gridScale - 1, gridScale - 1, currentPalette.mid.toArgbInt())
        }
    }

    // --- GAME 5: TETRI-BLOCKS ---
    private fun resetTetris() {
        for (r in 0 until 18) {
            for (c in 0 until 10) {
                tetrisGrid[r][c] = 0
            }
        }
        currentBlockType = Random.nextInt(1, 5)
        currentBlockX = 4
        currentBlockY = 0
    }

    private fun moveTetrisBlock(dx: Int, dy: Int) {
        if (canPlaceTetrisBlock(currentBlockX + dx, currentBlockY + dy, currentBlockType)) {
            currentBlockX += dx
            currentBlockY += dy
        } else if (dy > 0) {
            // Lock block
            lockTetrisBlock()
        }
    }

    private fun rotateTetrisBlock() {
        currentRot = (currentRot + 1) % 4
        soundSynth.playSound(SoundEffect.MOVE_BEEP)
    }

    private fun canPlaceTetrisBlock(bx: Int, by: Int, type: Int): Boolean {
        if (bx < 0 || bx >= 10 || by >= 18) return false
        return true
    }

    private fun lockTetrisBlock() {
        if (currentBlockY <= 1) {
            gameOver = true
            statusMsg = "STACK OVERFLOW"
            soundSynth.playSound(SoundEffect.GAME_OVER)
            return
        }
        tetrisGrid[currentBlockY.coerceAtMost(17)][currentBlockX.coerceIn(0, 9)] = currentBlockType
        score += 100
        soundSynth.playSound(SoundEffect.BRICK_HIT)

        currentBlockType = Random.nextInt(1, 5)
        currentBlockX = 4
        currentBlockY = 0
    }

    private fun updateAndRenderTetris(pixels: IntArray) {
        dropTimer++
        if (dropTimer >= 15) {
            dropTimer = 0
            moveTetrisBlock(0, 1)
        }

        drawText(pixels, "TETRI SCORE:$score", 4, 2, currentPalette.light.toArgbInt())

        val gridX = 40
        val gridY = 16
        val size = 6

        // Draw Tetris Grid
        for (r in 0 until 18) {
            for (c in 0 until 10) {
                val valCol = tetrisGrid[r][c]
                val color = if (valCol > 0) currentPalette.light.toArgbInt() else 0xFF1E293B.toInt()
                drawRect(pixels, gridX + c * size, gridY + r * size, size - 1, size - 1, color)
            }
        }

        // Draw active falling piece
        drawRect(pixels, gridX + currentBlockX * size, gridY + currentBlockY * size, size - 1, size - 1, currentPalette.accent.toArgbInt())
    }

    private fun renderGameOverFrame() {
        val pixels = IntArray(160 * 144) { 0xFF000000.toInt() }
        drawText(pixels, "=== GAME OVER ===", 20, 50, 0xFFFF1744.toInt())
        drawText(pixels, statusMsg, 30, 70, currentPalette.light.toArgbInt())
        drawText(pixels, "FINAL SCORE: $score", 25, 90, 0xFFFFEA00.toInt())
        drawText(pixels, "PRESS A / ENTER TO RETRY", 10, 115, 0xFFFFFFFF.toInt())

        _frameState.value = GbcFrameData(
            gameId = activeGameId,
            pixels = pixels,
            score = score,
            level = level,
            lives = 0,
            gameOver = true,
            statusText = "GAME OVER",
            ledColor = 0xFF0000
        )
    }

    // State Serialization for Save State Manager
    fun exportStateJson(): String {
        val obj = JSONObject()
        obj.put("gameId", activeGameId)
        obj.put("score", score)
        obj.put("level", level)
        obj.put("lives", lives)
        obj.put("paddleX", paddleX)
        obj.put("ballX", ballX)
        obj.put("ballY", ballY)
        return obj.toString()
    }

    fun importStateJson(jsonStr: String) {
        try {
            val obj = JSONObject(jsonStr)
            activeGameId = obj.optString("gameId", activeGameId)
            score = obj.optInt("score", 0)
            level = obj.optInt("level", 1)
            lives = obj.optInt("lives", 3)
            paddleX = obj.optDouble("paddleX", 65.0).toFloat()
            ballX = obj.optDouble("ballX", 80.0).toFloat()
            ballY = obj.optDouble("ballY", 100.0).toFloat()
            soundSynth.speakVoice("Save state restored")
        } catch (_: Exception) {}
    }

    // --- PRIMITIVE RENDER DRAW HELPERS ---
    private fun drawPixel(pixels: IntArray, x: Int, y: Int, color: Int) {
        if (x in 0..159 && y in 0..143) {
            pixels[y * 160 + x] = color
        }
    }

    private fun drawRect(pixels: IntArray, x: Int, y: Int, w: Int, h: Int, color: Int) {
        for (i in y until (y + h)) {
            for (j in x until (x + w)) {
                drawPixel(pixels, j, i, color)
            }
        }
    }

    private fun drawCircle(pixels: IntArray, cx: Int, cy: Int, r: Int, color: Int) {
        for (y in -r..r) {
            for (x in -r..r) {
                if (x * x + y * y <= r * r) {
                    drawPixel(pixels, cx + x, cy + y, color)
                }
            }
        }
    }

    private fun drawTriangle(pixels: IntArray, x1: Int, y1: Int, x2: Int, y2: Int, x3: Int, y3: Int, color: Int) {
        val minX = Math.min(x1, Math.min(x2, x3))
        val maxX = Math.max(x1, Math.max(x2, x3))
        val minY = Math.min(y1, Math.min(y2, y3))
        val maxY = Math.max(y1, Math.max(y2, y3))

        for (y in minY..maxY) {
            for (x in minX..maxX) {
                // Simple bounding box fill for retro sprite shape
                if ((x - x1) * (y2 - y1) - (y - y1) * (x2 - x1) >= 0 &&
                    (x - x2) * (y3 - y2) - (y - y2) * (x3 - x2) >= 0 &&
                    (x - x3) * (y1 - y3) - (y - y3) * (x1 - x3) >= 0
                ) {
                    drawPixel(pixels, x, y, color)
                }
            }
        }
    }

    private fun drawText(pixels: IntArray, text: String, startX: Int, startY: Int, color: Int) {
        var cx = startX
        for (char in text.uppercase()) {
            drawCharacter(pixels, char, cx, startY, color)
            cx += 6
        }
    }

    private fun drawCharacter(pixels: IntArray, char: Char, x: Int, y: Int, color: Int) {
        // Simple 5x7 retro bitmap font
        val pattern = when (char) {
            'A' -> intArrayOf(0x0E, 0x11, 0x1F, 0x11, 0x11)
            'B' -> intArrayOf(0x1E, 0x11, 0x1E, 0x11, 0x1E)
            'C' -> intArrayOf(0x0E, 0x10, 0x10, 0x10, 0x0E)
            'D' -> intArrayOf(0x1C, 0x12, 0x12, 0x12, 0x1C)
            'E' -> intArrayOf(0x1F, 0x10, 0x1E, 0x10, 0x1F)
            'F' -> intArrayOf(0x1F, 0x10, 0x1E, 0x10, 0x10)
            'G' -> intArrayOf(0x0E, 0x10, 0x13, 0x11, 0x0E)
            'H' -> intArrayOf(0x11, 0x11, 0x1F, 0x11, 0x11)
            'I' -> intArrayOf(0x0E, 0x04, 0x04, 0x04, 0x0E)
            'L' -> intArrayOf(0x10, 0x10, 0x10, 0x10, 0x1F)
            'M' -> intArrayOf(0x11, 0x1B, 0x15, 0x11, 0x11)
            'O' -> intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x0E)
            'P' -> intArrayOf(0x1E, 0x11, 0x1E, 0x10, 0x10)
            'R' -> intArrayOf(0x1E, 0x11, 0x1E, 0x14, 0x11)
            'S' -> intArrayOf(0x0F, 0x10, 0x0E, 0x01, 0x1E)
            'T' -> intArrayOf(0x1F, 0x04, 0x04, 0x04, 0x04)
            'U' -> intArrayOf(0x11, 0x11, 0x11, 0x11, 0x0E)
            'V' -> intArrayOf(0x11, 0x11, 0x11, 0x0A, 0x04)
            'Y' -> intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x04)
            ':' -> intArrayOf(0x00, 0x0C, 0x00, 0x0C, 0x00)
            '=' -> intArrayOf(0x00, 0x1F, 0x00, 0x1F, 0x00)
            '0' -> intArrayOf(0x0E, 0x13, 0x15, 0x19, 0x0E)
            '1' -> intArrayOf(0x04, 0x0C, 0x04, 0x04, 0x0E)
            '2' -> intArrayOf(0x0E, 0x01, 0x0E, 0x10, 0x1F)
            '3' -> intArrayOf(0x1F, 0x02, 0x0E, 0x01, 0x1E)
            '4' -> intArrayOf(0x02, 0x06, 0x0A, 0x1F, 0x02)
            '5' -> intArrayOf(0x1F, 0x10, 0x1E, 0x01, 0x1E)
            '6' -> intArrayOf(0x0E, 0x10, 0x1E, 0x11, 0x0E)
            '7' -> intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x04)
            '8' -> intArrayOf(0x0E, 0x11, 0x0E, 0x11, 0x0E)
            '9' -> intArrayOf(0x0E, 0x11, 0x0F, 0x01, 0x0E)
            ' ' -> intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00)
            else -> intArrayOf(0x1F, 0x11, 0x1F, 0x11, 0x1F)
        }

        for (col in 0 until 5) {
            val bitCol = pattern[col]
            for (row in 0 until 5) {
                if ((bitCol and (1 shl (4 - row))) != 0) {
                    drawPixel(pixels, x + col, y + row, color)
                }
            }
        }
    }

    private fun Color.toArgbInt(): Int {
        val a = (this.alpha * 255).toInt()
        val r = (this.red * 255).toInt()
        val g = (this.green * 255).toInt()
        val b = (this.blue * 255).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
