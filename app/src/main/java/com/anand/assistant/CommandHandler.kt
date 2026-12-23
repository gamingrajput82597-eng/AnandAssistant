package com.anand.assistant

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.*

object CommandHandler {

    private val openWords = listOf("open", "kholo", "khol", "chalu", "start", "launch", "chalao", "खोलो")
    private val closeWords = listOf("close", "band", "hatao", "stop", "बंद")
    private val callWords = listOf("call", "phone", "dial", "milao", "baat", "कॉल")

    fun execute(context: Context, command: String): String {
        val text = normalize(command)

        val isOpen = openWords.any { text.contains(it) }
        val isClose = closeWords.any { text.contains(it) }
        val isCall = callWords.any { text.contains(it) }

        // --- CLOSE APP ---
        if (isClose) {
            val appName = extractAfter(text, closeWords)
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            launchApp(context, intent)
            return "Boss, ${appName.ifBlank { "app" }} band kar diya"
        }

        // --- CALL ---
        if (isCall) {
            val name = extractAfter(text, callWords)
            if (name.isBlank()) return "Boss, kisko call karna hai?"

            val digits = name.filter { it.isDigit() }
            if (digits.length >= 10) {
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$digits"))
                launchApp(context, intent)
                return "Boss, $digits ko call kar raha hoon"
            }

            val number = findContactNumber(context, name)
            return if (number != null) {
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                launchApp(context, intent)
                "Boss, $name ko call kar raha hoon"
            } else {
                "Boss, $name naam ka contact nahi mila"
            }
        }

        // --- TIME ---
        if (text.contains("time") || text.contains("samay") || text.contains("baje")) {
            val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            return "Boss, abhi time hai $time"
        }

        // --- DATE ---
        if (text.contains("date") || text.contains("tarikh")) {
            val date = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
            return "Boss, aaj hai $date"
        }

        // --- TORCH ---
        if (text.contains("torch") || text.contains("flash") || text.contains("batti")) {
            val on = text.contains("on") || text.contains("chalu") || text.contains("jalao")
            return toggleTorch(context, on)
        }

        // --- ALARM ---
        if (text.contains("alarm")) {
            return setAlarmFromText(context, text)
        }

        // --- BATTERY ---
        if (text.contains("battery")) {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? android.os.BatteryManager
            val lvl = bm?.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            return "Boss, battery $lvl percent hai"
        }

        // --- OPEN APP ---
        if (isOpen) {
            val appName = extractAfter(text, openWords)
            if (appName.isBlank()) return "Boss, kaunsa app kholna hai?"

            if (appName.contains("setting")) {
                val intent = Intent(Settings.ACTION_SETTINGS)
                launchApp(context, intent)
                return "Boss, settings khol raha hoon"
            }

            val pkg = findAppPackage(context, appName)
            return if (pkg != null) {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    launchApp(context, intent)
                    "Boss, $appName khol raha hoon"
                } else {
                    "Boss, $appName khol nahi paya"
                }
            } else {
                "Boss, $appName app install nahi hai"
            }
        }

        // Direct app name (bina "open" ke)
        val pkg = findAppPackage(context, text)
        if (pkg != null) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                launchApp(context, intent)
                return "Boss, $text khol raha hoon"
            }
        }

        return "Boss, samajh nahi aaya"
    }

    // Background se app launch karne ka safe tarika
    private fun launchApp(context: Context, intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (Settings.canDrawOverlays(context)) {
                    context.startActivity(intent)
                    true
                } else {
                    // Fallback: home screen par wapas
                    val home = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(home)
                    false
                }
            } else {
                context.startActivity(intent)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun normalize(text: String): String {
        return text.lowercase()
            .replace(Regex("[^a-z0-9\\u0900-\\u097F ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractAfter(text: String, keywords: List<String>): String {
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

    // Fuzzy 30% match wali dynamic app search
    private fun findAppPackage(context: Context, query: String): String? {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
        var bestPkg: String? = null
        var bestScore = 0

        for (app in apps) {
            val label = pm.getApplicationLabel(app).toString().lowercase()
            if (label.isBlank()) continue
            val score = similarity(query, label)
            if (score > bestScore) {
                bestScore = score
                bestPkg = app.packageName
            }
        }
        return if (bestScore >= 30) bestPkg else null
    }

    private fun similarity(a: String, b: String): Int {
        if (a == b) return 100
        if (a.contains(b) || b.contains(a)) return 85
        val common = a.filter { b.contains(it) }.length
        val maxLen = maxOf(a.length, b.length)
        return if (maxLen == 0) 0 else ((common.toDouble() / maxLen) * 100).toInt()
    }

    private fun findContactNumber(context: Context, name: String): String? {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(uri, projection, null, null, null)?.use {
            while (it.moveToNext()) {
                val cName = it.getString(0) ?: continue
                val num = it.getString(1) ?: continue
                if (cName.contains(name, true) || similarity(name, cName.lowercase()) >= 50) {
                    return num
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
        val hour = Regex("(\\d{1,2})").find(text)?.value?.toIntOrNull() ?: 7
        val minute = Regex(":(\\d{2})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val isPM = text.contains("shaam") || text.contains("raat") || text.contains("evening")
        val finalHour = if (isPM && hour < 12) hour + 12 else hour

        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, finalHour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchApp(context, intent)
        return "Boss, ${finalHour}:${String.format("%02d", minute)} ka alarm set kar diya"
    }
}
