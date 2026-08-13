package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.sin


enum class SoundEffect {
    MOVE_BEEP, JUMP, LASER, BRICK_HIT, COIN, EXPLOSION, GAME_OVER, PAUSE_TOGGLE, LED_CLICK
}

class SoundSynthManager(private val context: Context) {
    private var isMuted: Boolean = false
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.US)
                    if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                        isTtsReady = true
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SoundSynthManager", "TTS Init error", e)
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun playSound(effect: SoundEffect) {
        if (isMuted) return

        CoroutineScope(Dispatchers.Default).launch {
            try {
                when (effect) {
                    SoundEffect.MOVE_BEEP -> generateTone(600, 30, ToneType.SQUARE)
                    SoundEffect.JUMP -> generateSweepTone(300, 800, 100, ToneType.SQUARE)
                    SoundEffect.LASER -> generateSweepTone(1200, 200, 70, ToneType.SQUARE)
                    SoundEffect.BRICK_HIT -> generateTone(440, 40, ToneType.TRIANGLE)
                    SoundEffect.COIN -> generateCoinSound()
                    SoundEffect.EXPLOSION -> generateNoise(150)
                    SoundEffect.GAME_OVER -> generateGameOverMelody()
                    SoundEffect.PAUSE_TOGGLE -> generateTone(880, 60, ToneType.SQUARE)
                    SoundEffect.LED_CLICK -> generateTone(1000, 15, ToneType.SQUARE)
                }
            } catch (e: Exception) {
                Log.e("SoundSynthManager", "Error playing sound effect", e)
            }
        }
    }

    fun speakVoice(text: String) {
        if (isMuted) return
        Handler(Looper.getMainLooper()).post {
            if (isTtsReady && tts != null) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "GBC_TTS_ID_${System.currentTimeMillis()}")
            }
        }
    }

    private fun generateTone(freqHz: Int, durationMs: Int, type: ToneType) {
        val sampleRate = 22050
        val numSamples = durationMs * sampleRate / 1000
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val raw = when (type) {
                ToneType.SQUARE -> if (sin(2.0 * Math.PI * freqHz * t) >= 0) 0.5 else -0.5
                ToneType.TRIANGLE -> (2.0 * Math.abs(2.0 * (t * freqHz - Math.floor(t * freqHz + 0.5))) - 1.0)
            }
            // Apply volume fade out envelope
            val envelope = 1.0 - (i.toDouble() / numSamples)
            samples[i] = (raw * 16000 * envelope).toInt().toShort()
        }

        playRawAudio(samples, sampleRate)
    }

    private fun generateSweepTone(startFreq: Int, endFreq: Int, durationMs: Int, type: ToneType) {
        val sampleRate = 22050
        val numSamples = durationMs * sampleRate / 1000
        val samples = ShortArray(numSamples)

        var phase = 0.0
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val currentFreq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * Math.PI * currentFreq / sampleRate

            val raw = if (sin(phase) >= 0) 0.5 else -0.5
            val envelope = 1.0 - progress
            samples[i] = (raw * 16000 * envelope).toInt().toShort()
        }

        playRawAudio(samples, sampleRate)
    }

    private fun generateCoinSound() {
        // Two tones fast B5 to E6
        generateTone(987, 60, ToneType.SQUARE) // B5
        generateTone(1318, 120, ToneType.SQUARE) // E6
    }

    private fun generateNoise(durationMs: Int) {
        val sampleRate = 22050
        val numSamples = durationMs * sampleRate / 1000
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val raw = (Math.random() * 2.0 - 1.0)
            val envelope = (1.0 - progress) * (1.0 - progress)
            samples[i] = (raw * 12000 * envelope).toInt().toShort()
        }

        playRawAudio(samples, sampleRate)
    }

    private fun generateGameOverMelody() {
        val notes = intArrayOf(440, 415, 392, 349)
        for (note in notes) {
            generateTone(note, 120, ToneType.SQUARE)
            try { Thread.sleep(30) } catch (_: Exception) {}
        }
    }

    private fun playRawAudio(samples: ShortArray, sampleRate: Int) {
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = Math.max(samples.size * 2, minBufferSize)

        var audioTrack: AudioTrack? = null
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(samples, 0, samples.size)
            audioTrack.play()

            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }, (samples.size * 1000L / sampleRate) + 50)
        } catch (e: Exception) {
            audioTrack?.release()
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }

    private enum class ToneType { SQUARE, TRIANGLE }
}
