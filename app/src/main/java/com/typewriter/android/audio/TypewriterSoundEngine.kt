package com.typewriter.android.audio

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
import kotlin.random.Random

class TypewriterSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44100

    private val keyClickSamples: ShortArray by lazy { generateKeyClick(baseFreq = 1850.0, durationMs = 24) }
    private val spaceClickSamples: ShortArray by lazy { generateKeyClick(baseFreq = 620.0, durationMs = 34) }
    private val backspaceSamples: ShortArray by lazy { generateKeyClick(baseFreq = 1100.0, durationMs = 20) }
    private val carriageReturnSamples: ShortArray by lazy { generateCarriageDing(durationMs = 260) }

    fun playKey(volume: Float = 0.35f) = playAsync(keyClickSamples, volume)
    fun playSpace(volume: Float = 0.35f) = playAsync(spaceClickSamples, volume)
    fun playBackspace(volume: Float = 0.35f) = playAsync(backspaceSamples, volume)
    fun playCarriageReturn(volume: Float = 0.35f) = playAsync(carriageReturnSamples, volume)

    private fun playAsync(samples: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()

                track.setVolume(volume.coerceIn(0f, 1f))
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((samples.size * 1000L / sampleRate) + 30L)
                track.release()
            }
        }
    }

    private fun generateKeyClick(baseFreq: Double, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 180.0)
            val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.45
            val tone = sin(2.0 * PI * baseFreq * t) * 0.55
            val sample = ((noise + tone) * env * Short.MAX_VALUE * 0.65).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateCarriageDing(durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val bellFreq = 2640.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 14.0)
            val bell = (sin(2.0 * PI * bellFreq * t) * 0.6 +
                sin(2.0 * PI * bellFreq * 2.01 * t) * 0.25) * env
            val sample = (bell * Short.MAX_VALUE * 0.55).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }
}
