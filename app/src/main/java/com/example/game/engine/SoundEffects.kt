package com.example.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundEffects {
  var isSoundEnabled: Boolean = true
  var isHapticEnabled: Boolean = true

  private val scope = CoroutineScope(Dispatchers.Default)

  enum class SoundType {
    CARD_PLAY,
    CARD_DRAW,
    PHANTOM_SWITCH,
    WHISTLE,
    LAST_TICKET,
    VICTORY,
    HAZARD
  }

  fun play(type: SoundType) {
    if (!isSoundEnabled) return
    scope.launch {
      try {
        when (type) {
          SoundType.CARD_PLAY -> playChirp(600f, 900f, 0.08f)
          SoundType.CARD_DRAW -> playTone(440f, 0.07f)
          SoundType.PHANTOM_SWITCH -> playDualTone(350f, 523.25f, 0.22f)
          SoundType.WHISTLE -> playWhistle()
          SoundType.LAST_TICKET -> playFanfare(listOf(523.25f, 659.25f, 783.99f))
          SoundType.VICTORY -> playFanfare(listOf(440f, 554.37f, 659.25f, 880f))
          SoundType.HAZARD -> playChirp(300f, 150f, 0.25f)
        }
      } catch (_: Exception) {
        // Fallback gracefully if audio output is unavailable
      }
    }
  }

  private fun playTone(freq: Float, durationSec: Float) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationSec).toInt()
    val samples = ShortArray(numSamples)

    for (i in 0 until numSamples) {
      val time = i.toDouble() / sampleRate
      val angle = 2.0 * Math.PI * freq * time
      // Envelope decay
      val env = 1.0 - (i.toDouble() / numSamples)
      samples[i] = (sin(angle) * Short.MAX_VALUE * 0.4 * env).toInt().toShort()
    }
    writeToAudioTrack(samples, sampleRate)
  }

  private fun playChirp(startFreq: Float, endFreq: Float, durationSec: Float) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationSec).toInt()
    val samples = ShortArray(numSamples)

    for (i in 0 until numSamples) {
      val progress = i.toDouble() / numSamples
      val currentFreq = startFreq + (endFreq - startFreq) * progress
      val time = i.toDouble() / sampleRate
      val angle = 2.0 * Math.PI * currentFreq * time
      val env = 1.0 - progress
      samples[i] = (sin(angle) * Short.MAX_VALUE * 0.35 * env).toInt().toShort()
    }
    writeToAudioTrack(samples, sampleRate)
  }

  private fun playDualTone(freq1: Float, freq2: Float, durationSec: Float) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationSec).toInt()
    val samples = ShortArray(numSamples)

    for (i in 0 until numSamples) {
      val time = i.toDouble() / sampleRate
      val a1 = sin(2.0 * Math.PI * freq1 * time)
      val a2 = sin(2.0 * Math.PI * freq2 * time)
      val env = 1.0 - (i.toDouble() / numSamples)
      samples[i] = ((a1 + a2) * 0.5 * Short.MAX_VALUE * 0.35 * env).toInt().toShort()
    }
    writeToAudioTrack(samples, sampleRate)
  }

  private fun playWhistle() {
    val sampleRate = 22050
    val durationSec = 0.35f
    val numSamples = (sampleRate * durationSec).toInt()
    val samples = ShortArray(numSamples)

    val f1 = 780f
    val f2 = 820f
    for (i in 0 until numSamples) {
      val time = i.toDouble() / sampleRate
      val a1 = sin(2.0 * Math.PI * f1 * time)
      val a2 = sin(2.0 * Math.PI * f2 * time)
      val env = if (i < numSamples * 0.2) {
        i.toDouble() / (numSamples * 0.2)
      } else {
        1.0 - ((i - numSamples * 0.2) / (numSamples * 0.8))
      }
      samples[i] = ((a1 + a2) * 0.5 * Short.MAX_VALUE * 0.3 * env).toInt().toShort()
    }
    writeToAudioTrack(samples, sampleRate)
  }

  private fun playFanfare(freqs: List<Float>) {
    for (f in freqs) {
      playTone(f, 0.12f)
      Thread.sleep(100)
    }
  }

  private fun writeToAudioTrack(samples: ShortArray, sampleRate: Int) {
    try {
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
        .setBufferSizeInBytes(samples.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(samples, 0, samples.size)
      track.play()
      // Release track after it finishes
      scope.launch {
        kotlinx.coroutines.delay((samples.size.toLong() * 1000L / sampleRate) + 50L)
        try {
          track.stop()
          track.release()
        } catch (_: Exception) {}
      }
    } catch (_: Exception) {}
  }
}
