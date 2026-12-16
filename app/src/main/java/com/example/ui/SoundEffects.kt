package com.example.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

object SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var muted: Boolean = false

    fun playStep() {
        if (muted) return
        val freq = 110f + Random.nextFloat() * 25f
        playToneAsync(freq, freq, 40, 0.05f, triangle = true)
    }

    fun playClick() {
        if (muted) return
        playToneAsync(480f, 480f, 45, 0.08f)
    }

    fun playLaser() {
        if (muted) return
        playToneAsync(920f, 240f, 90, 0.12f, sawtooth = true)
    }

    fun playCardGood() {
        if (muted) return
        scope.launch {
            playToneBlocking(740f, 740f, 70, 0.12f)
            delay(20L)
            playToneBlocking(980f, 980f, 110, 0.12f)
        }
    }

    fun playCardBad() {
        if (muted) return
        playToneAsync(190f, 150f, 140, 0.12f, sawtooth = true)
    }

    fun playScan() {
        if (muted) return
        playToneAsync(360f, 540f, 180, 0.08f)
    }

    fun playEject() {
        if (muted) return
        playToneAsync(280f, 110f, 380, 0.11f, triangle = true)
    }

    fun playTaskComplete() {
        if (muted) return
        scope.launch {
            playToneBlocking(523f, 523f, 90, 0.14f)
            delay(10L)
            playToneBlocking(659f, 659f, 110, 0.14f)
            delay(10L)
            playToneBlocking(784f, 784f, 150, 0.14f)
        }
    }

    fun playKill() {
        if (muted) return
        playToneAsync(190f, 60f, 190, 0.22f, sawtooth = true)
    }

    fun playMeeting() {
        if (muted) return
        scope.launch {
            playToneBlocking(440f, 440f, 200, 0.16f)
            delay(30L)
            playToneBlocking(587f, 587f, 260, 0.16f)
        }
    }

    fun playVent() {
        if (muted) return
        playToneAsync(240f, 380f, 140, 0.12f, triangle = true)
    }

    private fun playToneAsync(
        startFreq: Float,
        endFreq: Float,
        durationMs: Int,
        volume: Float,
        triangle: Boolean = false,
        sawtooth: Boolean = false,
    ) {
        scope.launch {
            playToneBlocking(startFreq, endFreq, durationMs, volume, triangle, sawtooth)
        }
    }

    private fun playToneBlocking(
        startFreq: Float,
        endFreq: Float,
        durationMs: Int,
        volume: Float,
        triangle: Boolean = false,
        sawtooth: Boolean = false,
    ) {
        if (muted) return
        val sampleRate = 22050
        val count = max(1, (sampleRate * durationMs) / 1000)
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t) * volume
            val raw = when {
                sawtooth -> (((phase / (2.0 * PI)) % 1.0) * 2.0 - 1.0)
                triangle -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                else -> sin(phase)
            }
            samples[i] = (raw * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufBytes = max(minBuf, samples.size * 2)
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.release()
        } catch (_: Throwable) {
            // Headless JVM / audio unavailable
        }
    }
}
