package com.anand.assistant

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.CountDownTimer
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.*

object CommandHandler {

    // Synonym sets
    private val openWords = listOf("open", "kholo", "khol", "chalu karo", "start karo", "launch karo", "chalao")
    private val closeWords = listOf("close", "band karo", "band", "hatao", "stop karo")
    private val callWords = listOf("call", "phone karo", "dial karo", "milao", "baat karo")

    // Common misspellings
    private val commonFix = mapOf(
        "you tube" to "youtube",
        "u tube" to "youtube",
        "utube" to "youtube",
        "whats app" to "whatsapp",
        "what sapp" to "whatsapp",
        "insta gram" to "instagram",
        "insta" to "instagram",
        "face book" to "facebook",
        "g mail" to "gmail",
        "play store" to "playstore",
        "rap ido" to "rapido",
        "ub er" to "uber",
        "blin kit" to "blinkit",
        "zep to" to "zepto"
    )

    fun execute(context: Context, command: String): String {
        val raw = command.lowercase().trim()
        var text = normalize(raw)

        // Check if any synonym present
        val isOpen = openWords.any { text.contains(it) }
        val isClose = closeWords.any { text.contains(it) }
        val isCall = callWords.any { text.contains(it) }

        // --- CLOSE APP (Home par wapas) ---
        if (isClose) {
            val appName = extractAfterKeyword(text, closeWords)
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            return "Boss, ${appName.ifBlank { "app" }} band kar diya"
        }

        // --- CALL ---
        if (isCall) {
            val name = extractAfterKeyword(text, callWords)
            if (name.isBlank()) return "Boss, kisko call karna hai?"

            // Number directly
            val digits = name.filter { it.isDigit() }
            if (digits.length >= 10) {
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$digits"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return "Boss, $digits ko call kar raha hoon"
            }

            val number = findContactNumber(context, name)
            return if (number != null) {
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                "Boss, $name ko call kar raha hoon"
            } else {
                "Boss, $name naam ka contact nahi mila"
            }
        }

        // --- TIME ---
        if (text.contains("time") || text.contains("samay") || text.contains("kitne baje")) {
            val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            return "Boss, abhi time hai $time"
        }

        // --- DATE ---
        if (text.contains("date") || text.contains("tarikh") || text.contains("aaj ka din")) {
            val date = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
            return "Boss, aaj hai $date"
        }

        // --- TORCH ---
        if (text.contains("torch") || text.contains("flashlight") || text.contains("batti")) {
            val on = text.contains("on") || text.contains("chalu") || text.contains("jalao")
            return toggleTorch(context, on)
        }

        // --- ALARM ---
        if (text.contains("alarm") || text.contains("uthana")) {
            return setAlarmFromText(context, text)
        }

        // --- TIMER ---
        if (text.contains("timer") || text.contains("minute ka") || text.contains("ghante ka")) {
            return setTimerFromText(context, text)
        }

        // --- BATTERY ---
        if (text.contains("battery") || text.contains("charging")) {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? android.os.BatteryManager
            val level = bm?.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            return "Boss, battery $level percent hai"
        }

        // --- OPEN APP (Dynamic + Fuzzy) ---
        if (isOpen) {
            val appName = extractAfterKeyword(text, openWords)
            if (appName.isBlank()) return "Boss, kaunsa app kholna hai?"

            // Settings
            if (appName.contains("setting")) {
                val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return "Boss, settings khol raha hoon"
            }

            val pkg = findAppPackage(context, appName)
            return if (pkg != null) {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    "Boss, $appName khol raha hoon"
                } else {
                    "Boss, $appName khol nahi paya"
                }
            } else {
                "Boss, $appName app install nahi hai"
            }
        }

        return "Boss, samajh nahi aaya, phir se boliye"
    }

    // Normalize text (fix common misspellings, remove punctuation)
    private fun normalize(text: String): String {
        var t = text
        for ((wrong, right) in commonFix) {
            t = t.replace(wrong, right)
        }
        return t.replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
    }

    // Extract app/contact name after keyword
    private fun extractAfterKeyword(text: String, keywords: List<String>): String {
        for (k in keywords) {
            val idx = text.indexOf(k)
            if (idx >= 0) {
                return text.substring(idx + k.length).trim()
                    .replace("app", "")
                    .replace("ko", "")
                    .trim()
            }
        }
        return ""
    }

    // Find app package dynamically with fuzzy matching
    private fun findAppPackage(context: Context, query: String): String? {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)

        // First: exact/contains match
        var best: Pair<String, Int>? = null

        for (app in apps) {
            val label = pm.getApplicationLabel(app).toString().lowercase()
            if (label.isBlank()) continue
            val score = fuzzyScore(query, label)
            if (score > (best?.second ?: 0)) {
                best = Pair(app.packageName, score)
            }
        }

        // Accept if score >= 60% (fuzzy threshold)
        return if (best != null && best.second >= 60) best.first else null
    }

    // Simple fuzzy score (based on common characters & Levenshtein)
    private fun fuzzyScore(a: String, b: String): Int {
        if (a == b) return 100
        if (a.contains(b) || b.contains(a)) return 90

        val distance = levenshtein(a, b)
        val maxLen = maxOf(a.length, b.length)
        if (maxLen == 0) return 0
        return ((1.0 - distance.toDouble() / maxLen) * 100).toInt()
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }

    private fun findContactNumber(context: Context, name: String): String? {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            while (it.moveToNext()) {
                val contactName = it.getString(0) ?: continue
                val number = it.getString(1) ?: continue
                if (contactName.contains(name, ignoreCase = true) ||
                    fuzzyScore(name, contactName.lowercase()) >= 70
                ) {
                    return number
                }
            }
        }
        return null
    }

    private fun toggleTorch(context: Context, on: Boolean): String {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull {
                cm.getCameraCharacteristics(it)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return "Boss, torch available nahi hai"
            cm.setTorchMode(id, on)
            if (on) "Boss, torch on kar diya" else "Boss, torch off kar diya"
        } catch (e: Exception) {
            "Boss, torch control nahi ho paya"
        }
    }

    private fun setAlarmFromText(context: Context, text: String): String {
        // Example: "7 baje alarm lagao" ya "alarm 7:30"
        val hour = Regex("(\\d{1,2})").find(text)?.value?.toIntOrNull() ?: 7
        val minute = Regex(":(\\d{2})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val isPM = text.contains("shaam") || text.contains("raat") || text.contains("evening") || text.contains("night")
        val finalHour = if (isPM && hour < 12) hour + 12 else hour

        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, finalHour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Hey Anand Alarm")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Boss, ${finalHour}:${String.format("%02d", minute)} ka alarm set kar diya"
    }

    private fun setTimerFromText(context: Context, text: String): String {
        val num = Regex("(\\d+)").find(text)?.value?.toIntOrNull() ?: 5
        val isHour = text.contains("ghante") || text.contains("hour")
        val seconds = if (isHour) num * 3600 else num * 60
        return "Boss, $num ${if (isHour) "ghante" else "minute"} ka timer set kar diya"
    }
}
