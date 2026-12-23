package com.anand.assistant

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File

class VoiceService : Service(), RecognitionListener {

    private var model: Model? = null
    private var speechService: SpeechService? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        VoiceManager.init(this)
        startForeground(1, createNotification())
        isRunning = true
        initVosk()
    }

    private fun createNotification(): Notification {
        val channelId = "anand_voice_channel"
        val channel = NotificationChannel(
            channelId, "Anand Voice Assistant",
            NotificationManager.IMPORTANCE_LOW
        )
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Hey Anand Active")
            .setContentText("Sun raha hoon...")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun initVosk() {
        try {
            // Sahi path: /sdcard/Download/vosk-model-small-en-us-0.15
            val modelDir = File("/sdcard/Download/vosk-model-small-en-us-0.15")
            if (!modelDir.exists()) {
                VoiceManager.speak("Boss, Vosk model Download folder mein nahi mila")
                return
            }
            if (!modelDir.isDirectory) {
                VoiceManager.speak("Boss, model path directory nahi hai")
                return
            }
            model = Model(modelDir.absolutePath)
            val recognizer = Recognizer(model, 16000f)
            speechService = SpeechService(recognizer, 16000f)
            speechService?.startListening(this)
        } catch (e: Exception) {
            VoiceManager.speak("Boss, Vosk error: ${e.message}")
        }
    }

    override fun onResult(hypothesis: String?) {
        if (!isRunning) return
        hypothesis?.let {
            val json = JSONObject(it)
            val text = json.optString("text", "").trim()
            if (text.isNotEmpty()) {
                val response = CommandHandler.execute(this, text)
                VoiceManager.speak(response)

                // TTS khatam hone ke baad Vosk wapas chalu
                handler.postDelayed({
                    if (isRunning) {
                        try { speechService?.startListening(this) } catch (_: Exception) {}
                    }
                }, 2500)
            }
        }
    }

    override fun onFinalResult(hypothesis: String?) {
        onResult(hypothesis)
    }

    override fun onPartialResult(hypothesis: String?) {}
    override fun onError(exception: Exception?) {
        VoiceManager.speak("Boss, error: ${exception?.message}")
    }
    override fun onTimeout() {
        if (isRunning) {
            try { speechService?.startListening(this) } catch (_: Exception) {}
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        speechService?.stop()
        speechService?.shutdown()
        model?.close()
        VoiceManager.shutdown()
    }
}
