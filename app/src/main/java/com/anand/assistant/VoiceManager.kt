package com.anand.assistant

import android.content.Context
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import java.util.Locale

object VoiceManager {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var voiceType = "male"
    private var appContext: Context? = null

    fun init(context: Context) {
        if (tts != null) return
        appContext = context.applicationContext

        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                applyVoice()
            }
        }
    }

    fun setVoiceType(type: String) {
        voiceType = type
        applyVoice()
    }

    fun getVoiceType(): String = voiceType

    private fun applyVoice() {
        val engine = tts ?: return
        if (!isReady) return

        // Indian English locale (assistant tone ke liye best)
        val locale = Locale("en", "IN")
        engine.language = locale

        // Best voice choose karo (male/female)
        val voices = engine.voices
        if (voices != null) {
            val target = voices.firstOrNull { v ->
                val name = v.name.lowercase()
                (voiceType == "female" && (name.contains("female") || name.contains("f1") || name.contains("f2"))) ||
                (voiceType == "male" && (name.contains("male") || name.contains("m1") || name.contains("m2")))
            }
            if (target != null) {
                engine.voice = target
            }
        }

        // Natural assistant pitch/speed
        engine.setPitch(if (voiceType == "female") 1.15f else 0.92f)
        engine.setSpeechRate(0.95f)
    }

    fun speak(text: String) {
        if (!isReady) return
        val engine = tts ?: return

        // Volume max karo (STREAM_MUSIC)
        try {
            val audioManager = appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 0
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
        } catch (_: Exception) { }

        // TTS ke liye bhi clear volume param
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "anand_tts")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
