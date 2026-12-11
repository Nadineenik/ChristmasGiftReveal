package com.nadinee.christmasgiftreveal

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

suspend fun playHolidayChime() = withContext(Dispatchers.IO) {
    try {
        val sampleRate = 22050
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val totalSamples = (sampleRate * 0.9).toInt()
        val pcm = ShortArray(totalSamples)

        notes.forEachIndexed { idx, freq ->
            val start = (idx * 0.08 * sampleRate).toInt()
            for (i in start until totalSamples) {
                val t = (i - start).toDouble() / sampleRate
                val env = (t / 0.015).coerceAtMost(1.0) * exp(-t * 5.0)
                val sample = sin(2.0 * PI * freq * t) * env * 0.22
                val mixed = pcm[i] + (sample * Short.MAX_VALUE).toInt()
                pcm[i] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }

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
            .setBufferSizeInBytes(pcm.size * 2)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        delay(950)
        track.stop()
        track.release()
    } catch (_: Throwable) { }
}
