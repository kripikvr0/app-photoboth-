package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import android.media.ToneGenerator

object SoundManager {
    private var isMuted = false
    private var toneGen: ToneGenerator? = null
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (toneGen == null) {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        }
        prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        isMuted = prefs?.getBoolean("is_muted", false) ?: false
    }

    fun release() {
        toneGen?.release()
        toneGen = null
    }

    fun toggleMute() {
        isMuted = !isMuted
        prefs?.edit()?.putBoolean("is_muted", isMuted)?.apply()
    }

    fun isMuted() = isMuted

    fun playShutter() {
        if (!isMuted) {
            toneGen?.startTone(ToneGenerator.TONE_PROP_PROMPT, 150)
        }
    }

    fun playPageTurn() {
        if (!isMuted) {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 100)
        }
    }
    
    fun playClick() {
        if (!isMuted) {
             toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 50)
        }
    }
}
