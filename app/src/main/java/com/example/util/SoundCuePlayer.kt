package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

class SoundCuePlayer {
    private var toneGenerator: ToneGenerator? = null

    private fun getGenerator(): ToneGenerator? {
        return try {
            toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 65).also {
                toneGenerator = it
            }
        } catch (_: Exception) {
            null
        }
    }

    fun playTick(muted: Boolean) {
        if (muted) return
        try {
            getGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
        } catch (_: Exception) {
        }
    }

    fun playTimeUp(muted: Boolean) {
        if (muted) return
        try {
            getGenerator()?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
        } catch (_: Exception) {
        }
    }

    fun playSuccess(muted: Boolean) {
        if (muted) return
        try {
            getGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 220)
        } catch (_: Exception) {
        }
    }

    fun playBurn(muted: Boolean) {
        if (muted) return
        try {
            getGenerator()?.startTone(ToneGenerator.TONE_SUP_ERROR, 260)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        } finally {
            toneGenerator = null
        }
    }
}
