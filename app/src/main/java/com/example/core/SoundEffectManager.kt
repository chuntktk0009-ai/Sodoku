package com.example.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle, kid-friendly synthesized musical chimes completely offline
 * without external audio assets or loud harsh tones.
 */
class SoundEffectManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var isEnabled: Boolean = true

    fun playTap() {
        if (!isEnabled) return
        playSequence(listOf(660.0 to 55), volume = 0.14)
    }

    fun playPlace() {
        if (!isEnabled) return
        playSequence(listOf(523.25 to 60, 659.25 to 75), volume = 0.18)
    }

    fun playCorrect() {
        if (!isEnabled) return
        playSequence(listOf(587.33 to 70, 783.99 to 110), volume = 0.20)
    }

    fun playGentleOops() {
        if (!isEnabled) return
        playSequence(listOf(349.23 to 90, 311.13 to 120), volume = 0.14)
    }

    fun playVictory() {
        if (!isEnabled) return
        playSequence(
            listOf(
                523.25 to 95,
                659.25 to 95,
                783.99 to 95,
                1046.50 to 240
            ),
            volume = 0.22
        )
    }

    private fun playSequence(notes: List<Pair<Double, Int>>, volume: Double) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-4.5 * i.toDouble() / count)
                        val sample = sin(2.0 * PI * freq * t) * attack * decay * volume
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }

                val minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong() + 60L
                kotlinx.coroutines.delay(totalMs)
                track.stop()
                track.release()
            }
        }
    }
}
