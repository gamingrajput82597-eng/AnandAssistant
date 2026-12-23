package com.anand.assistant

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast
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
            val targetDir = File(filesDir, "vosk-model-small-en-us-0.15")

            if (!File(targetDir, "am/final.mdl").exists()) {
                val downloadDir = File("/sdcard/Download")
                var found: File? = null

                downloadDir.listFiles()?.forEach { f ->
                    if (f.isDirectory && f.name.contains("vosk-model", true)) {
                        if (File(f, "am/final.mdl").exists()) found = f
                        else {
                            f.listFiles()?.forEach { inner ->
                                if (inner.isDirectory && File(inner, "am/final.mdl").exists()) found = inner
                            }
                        }
                    }
                }

                val source = found
                if (source == null) {
                    Toast.makeText(this, "Download mein model nahi mila", Toast.LENGTH_LONG).show()
                    return
                }

                Toast.makeText(this, "Model copy ho raha hai...", Toast.LENGTH_LONG).show()
                copyDir(source, targetDir)
            }

            if (!File(targetDir, "am/final.mdl").exists()) {
                Toast.makeText(this, "Copy fail: final.mdl nahi mila", Toast.LENGTH_LONG).show()
                return
            }

            Toast.makeText(this, "Loading Vosk...", Toast.LENGTH_LONG).show()
            model = Model(targetDir.absolutePath)
            val recognizer = Recognizer(model, 16000f)
            speechService = SpeechService(recognizer, 16000f)
            speechService?.startListening(this)
            Toast.makeText(this, "Vosk Loaded OK!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Vosk error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun copyDir(source: File, target: File) {
        if (!target.exists()) target.mkdirs()
        source.listFiles()?.forEach { file ->
            val dest = File(target, file.name)
            if (file.isDirectory) copyDir(file, dest) else file.copyTo(dest, overwrite = true)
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

                handler.postDelayed({
                    if (isRunning) {
                        try { speechService?.startListening(this) } catch (_: Exception) {}
                    }
                }, 2500)
            }
        }
    }

    override fun onFinalResult(hypothesis: String?) { onResult(hypothesis) }
    override fun onPartialResult(hypothesis: String?) {}
    override fun onError(exception: Exception?) {}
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
