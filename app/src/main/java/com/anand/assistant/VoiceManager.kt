package com.anand.assistant

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

object VoiceManager {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var voiceType = "male" // "male" ya "female"

    fun init(context: Context) {
        if (tts != null) return
        tts = TextToSpeech(context) { status ->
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

        val locale = Locale("en", "IN")
        engine.language = locale

        // Available voices mein se male/female dhoondo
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

        // Pitch adjustment (male = deep, female = soft)
        engine.setPitch(if (voiceType == "female") 1.25f else 0.85f)
        engine.setSpeechRate(1.0f)
    }

    fun speak(text: String) {
        if (!isReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "anand_tts")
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
