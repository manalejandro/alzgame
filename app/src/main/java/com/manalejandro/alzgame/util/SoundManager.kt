package com.manalejandro.alzgame.util

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SoundManager {

    private val toneGenerator: ToneGenerator = ToneGenerator(
        AudioManager.STREAM_ALARM,
        MAX_VOLUME
    )

    private val scope = CoroutineScope(Dispatchers.IO)

    fun playStimulusShown() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 300)
    }

    fun playCountdownWarning() {
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_PRESSHOLDKEY_LITE, 200)
    }

    fun playRecallAttention() {
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
    }

    fun playCorrect() {
        scope.launch {
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_AUTOREDIAL_LITE, 250)
            delay(300)
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_AUTOREDIAL_LITE, 250)
        }
    }

    fun playIncorrect() {
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 400)
    }

    fun playGameStart() {
        scope.launch {
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
            delay(250)
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
        }
    }

    fun playIdleAlert() {
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_AUTOREDIAL_LITE, 100)
    }

    fun release() {
        toneGenerator.release()
    }

    companion object {
        private const val MAX_VOLUME = 100
    }
}
