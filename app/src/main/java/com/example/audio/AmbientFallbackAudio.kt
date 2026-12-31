package com.example.audio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates a gentle, seamless stereo WAV sanctuary worship drone + soft dawn bell
 * inside the app's private storage so morning alarms ALWAYS have serene sound even
 * offline before the user picks a personal MP3 track.
 */
object AmbientFallbackAudio {

    private const val FILE_NAME = "morning_sanctuary_pad.wav"
    private const val SAMPLE_RATE = 22050
    private const val DURATION_SECONDS = 8
    private const val CHANNELS = 2

    fun getOrCreateSync(context: Context): File {
        val file = File(context.filesDir, FILE_NAME)
        if (file.exists() && file.length() > 10_000L) return file
        generateWav(file)
        return file
    }

    suspend fun getOrCreate(context: Context): File = withContext(Dispatchers.IO) {
        getOrCreateSync(context)
    }

    private fun generateWav(target: File) {
        val totalSamples = SAMPLE_RATE * DURATION_SECONDS
        val pcmBytes = ByteArray(totalSamples * CHANNELS * 2)
        val buffer = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN)

        // Warm open-fifth cathedral pad chord (D major / suspended morning warmth)
        // Frequencies chosen to loop seamlessly over exactly 8 seconds (integer cycles!)
        val chordFreqs = doubleArrayOf(
            146.875, // D3 (1175 cycles / 8s)
            220.000, // A3 (1760 cycles / 8s)
            293.750, // D4 (2350 cycles / 8s)
            369.875, // F#4
            440.000  // A4
        )
        val weights = doubleArrayOf(0.30, 0.24, 0.20, 0.11, 0.08)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val phaseLoop = 2.0 * PI * (i.toDouble() / totalSamples.toDouble())

            // Gentle breathing pad modulation (1 cycle per 8s)
            val breath = 0.78 + 0.22 * sin(phaseLoop - PI / 2.0)

            var left = 0.0
            var right = 0.0

            for (c in chordFreqs.indices) {
                val freq = chordFreqs[c]
                val w = weights[c]
                val sL = sin(2.0 * PI * freq * t)
                val sR = sin(2.0 * PI * (freq * 1.0006) * t + 0.4 * c)
                left += sL * w
                right += sR * w
            }

            // Soft shimmering morning bell chime at t = 0.4s and t = 4.4s
            val bellEnv1 = if (t >= 0.4) exp(-(t - 0.4) * 1.35) * ((t - 0.4).coerceAtMost(0.05) / 0.05) else 0.0
            val bellEnv2 = if (t >= 4.4) exp(-(t - 4.4) * 1.5) * ((t - 4.4).coerceAtMost(0.05) / 0.05) else 0.0
            val bell1 = (sin(2.0 * PI * 587.33 * t) + 0.35 * sin(2.0 * PI * 1174.66 * t)) * bellEnv1 * 0.14
            val bell2 = (sin(2.0 * PI * 440.0 * t) + 0.3 * sin(2.0 * PI * 880.0 * t)) * bellEnv2 * 0.10

            // Smooth cross-envelope at boundaries to eliminate any click on loop
            val edgeFade = when {
                i < 1200 -> i / 1200.0
                i > totalSamples - 1200 -> (totalSamples - i) / 1200.0
                else -> 1.0
            }

            val sampleL = ((left * breath * 0.55 + bell1 + bell2) * edgeFade).coerceIn(-0.95, 0.95)
            val sampleR = ((right * breath * 0.55 + bell1 * 0.9 + bell2 * 1.1) * edgeFade).coerceIn(-0.95, 0.95)

            buffer.putShort((sampleL * 32767.0).toInt().toShort())
            buffer.putShort((sampleR * 32767.0).toInt().toShort())
        }

        FileOutputStream(target).use { out ->
            val dataSize = pcmBytes.size
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray())
                putInt(36 + dataSize)
                put("WAVE".toByteArray())
                put("fmt ".toByteArray())
                putInt(16) // PCM chunk size
                putShort(1) // PCM format
                putShort(CHANNELS.toShort())
                putInt(SAMPLE_RATE)
                putInt(SAMPLE_RATE * CHANNELS * 2)
                putShort((CHANNELS * 2).toShort())
                putShort(16) // bits per sample
                put("data".toByteArray())
                putInt(dataSize)
            }
            out.write(header.array())
            out.write(pcmBytes)
        }
    }
}
