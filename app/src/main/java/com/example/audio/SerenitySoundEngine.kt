package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundscapeTrack(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val baseFreqHz: Double
) {
    NIGHT_CALM("night", "نوای شبانه", "طنین آرام ۴۳۲ هرتز و نجوای شب", 216.0),
    DAWN_BREEZE("dawn", "نسیم سحرگاهی", "هارمونی ملایم برای نیایش صبح", 256.0),
    DEEP_PEACE("peace", "سکوت عمیق", "موج سینوسی لطیف برای مدیتیشن", 174.0)
}

/**
 * Pure Kotlin soothing ambient sound, Adhan maqam chime, and reminder chime synthesizer.
 * Zero external assets or network permissions required.
 */
class SerenitySoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null
    private var chimeJob: Job? = null
    private var adhanJob: Job? = null

    fun playAmbient(track: SoundscapeTrack) {
        stopAmbient()
        ambientJob = scope.launch {
            val sampleRate = 22050
            val bufferSamples = sampleRate / 4
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSamples * 2)

            val audioTrack = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                audioTrack.play()
                val buffer = ShortArray(bufferSamples)
                var sampleIndex = 0L
                val f1 = track.baseFreqHz
                val f2 = f1 * 1.5
                val f3 = f1 * 2.0
                while (isActive) {
                    for (i in buffer.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        val breath = 0.55 + 0.45 * sin(2.0 * PI * 0.12 * t)
                        val fadeIn = (t / 1.5).coerceIn(0.0, 1.0)
                        val wave = (
                            0.55 * sin(2.0 * PI * f1 * t) +
                            0.28 * sin(2.0 * PI * f2 * t) +
                            0.12 * sin(2.0 * PI * f3 * t)
                        ) * breath * fadeIn * 0.16
                        buffer[i] = (wave * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        sampleIndex++
                    }
                    audioTrack.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
    }

    /**
     * Plays a serene melodic Hijaz-maqam Adhan chime sequence ("Allahu Akbar" cadence).
     */
    fun playAdhanMelody(onCompleted: () -> Unit = {}) {
        stopAdhan()
        adhanJob = scope.launch {
            // Hijaz scale frequencies (D4, Eb4, F#4, G4, A4, Bb4, C5, D5)
            val phrases = listOf(
                293.66 to 0.70, // D4  Al-
                311.13 to 0.55, // Eb4 la-
                369.99 to 0.90, // F#4 hu
                392.00 to 0.65, // G4  Ak-
                369.99 to 1.25, // F#4 bar
                0.0 to 0.40,    // pause
                392.00 to 0.65, // G4  Al-
                440.00 to 0.70, // A4  la-
                466.16 to 0.95, // Bb4 hu
                440.00 to 0.65, // A4  Ak-
                392.00 to 0.60, // G4  bar
                369.99 to 1.30, // F#4 ...
                0.0 to 0.35,
                311.13 to 0.65, // Eb4 Ash-hadu
                369.99 to 0.75, // F#4 al-la
                392.00 to 0.85, // G4  ilaha
                369.99 to 0.70, // F#4 illal-
                293.66 to 1.50  // D4  lah
            )

            val sampleRate = 22050
            val totalSec = phrases.sumOf { it.second }
            val totalSamples = (sampleRate * totalSec).toInt()
            val samples = ShortArray(totalSamples)

            var cursor = 0
            for ((freq, durSec) in phrases) {
                val count = (sampleRate * durSec).toInt()
                for (i in 0 until count) {
                    if (cursor >= totalSamples) break
                    if (freq <= 0.0) {
                        samples[cursor++] = 0
                    } else {
                        val t = i.toDouble() / sampleRate
                        val attack = (t / 0.08).coerceIn(0.0, 1.0)
                        val release = ((durSec - t) / 0.14).coerceIn(0.0, 1.0)
                        val vibrato = 1.0 + 0.004 * sin(2.0 * PI * 4.8 * t)
                        val f = freq * vibrato
                        val tone = (
                            0.62 * sin(2.0 * PI * f * t) +
                            0.24 * sin(2.0 * PI * f * 2.0 * t) +
                            0.10 * sin(2.0 * PI * f * 3.0 * t)
                        ) * attack * release * 0.26
                        samples[cursor++] = (tone * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                }
            }

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(totalSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Throwable) {
                onCompleted()
                return@launch
            }

            try {
                track.write(samples, 0, samples.size)
                track.play()
                delay((totalSec * 1000).toLong() + 150)
            } catch (_: Throwable) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
                onCompleted()
            }
        }
    }

    fun stopAdhan() {
        adhanJob?.cancel()
        adhanJob = null
    }

    fun playPeacefulChime() {
        chimeJob?.cancel()
        chimeJob = scope.launch {
            val sampleRate = 22050
            val durationSec = 1.1
            val totalSamples = (sampleRate * durationSec).toInt()
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 3.8)
                val tone = (sin(2.0 * PI * 528.0 * t) * 0.6 + sin(2.0 * PI * 792.0 * t) * 0.3) * env * 0.28
                samples[i] = (tone * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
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
                    .setBufferSizeInBytes(totalSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }
            try {
                track.write(samples, 0, samples.size)
                track.play()
                delay(1200)
            } catch (_: Throwable) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun release() {
        stopAmbient()
        stopAdhan()
        chimeJob?.cancel()
    }
}
