package com.example.ui.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundManager {
    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * Synthesizes and plays a clean sine-wave sweep.
     */
    fun playLaserSound() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 120
                val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    // Frequency frequency sweeps from 900Hz to 300Hz
                    val freq = 900f - (i.toFloat() / numSamples) * 600f
                    buffer[i] = (sin(2.0 * Math.PI * freq * t) * Short.MAX_VALUE * 0.25f).toInt().toShort()
                }

                playPcm(buffer, sampleRate)
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }

    /**
     * Synthesizes two crisp, clear ascending high notes.
     */
    fun playCoinSound() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 150
                val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)

                val transitionPt = numSamples / 2

                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    val freq = if (i < transitionPt) 880f else 1320f // A5 then E6 notes
                    // Apply a gentle volume decay
                    val decay = 1.0f - (i.toFloat() / numSamples)
                    buffer[i] = (sin(2.0 * Math.PI * freq * t) * Short.MAX_VALUE * 0.25f * decay).toInt().toShort()
                }

                playPcm(buffer, sampleRate)
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }

    /**
     * Synthesizes white noise with a rapid low frequency sweep for a heavy explosion.
     */
    fun playExplosionSound() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 300
                val numSamples = (sampleRate * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val progress = i.toFloat() / numSamples
                    val decay = 1.0f - progress
                    // Mix white-noise with standard low frequency rumble
                    val r = (Math.random() * 2.0 - 1.0).toFloat()
                    val t = i.toFloat() / sampleRate
                    val rumble = sin(2.0 * Math.PI * (100f * decay) * t).toFloat()
                    val combined = (r * 0.4f + rumble * 0.6f) * decay * 0.35f
                    buffer[i] = (combined * Short.MAX_VALUE).toInt().toShort()
                }

                playPcm(buffer, sampleRate)
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }

    /**
     * Utility method to write the audio buffer into an AudioTrack instance and play it.
     */
    private fun playPcm(pcmData: ShortArray, sampleRate: Int) {
        val bufferSize = pcmData.size * 2
        val audioTrack = AudioTrack.Builder()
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

        audioTrack.write(pcmData, 0, pcmData.size)
        audioTrack.play()
        
        // Auto-release when finished
        scope.launch {
            try {
                kotlinx.coroutines.delay(500)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }
}
