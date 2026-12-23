package com.anand.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(
    isOnline: Boolean,
    onToggleOnline: (Boolean) -> Unit,
    userName: String = "Boss"
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showTrial by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<HistoryItem>()) }
    var statusText by remember { mutableStateOf(if (isOnline) "SUN RAHA HOON..." else "OFFLINE HAI") }

    if (showTrial) {
        TrialScreen(onBack = { showTrial = false })
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF050508), Color(0xFF0F1424))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Hey Anand",
                    color = Color(0xFFD4AF37),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isOnline) Color(0xFF00C26E) else Color(0xFF3A3F4A))
                        .clickable {
                            val newState = !isOnline
                            onToggleOnline(newState)
                            VoiceManager.speak(if (newState) "Boss, online ho gaya" else "Boss, offline ho gaya")
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) Color.White else Color(0xFFB8C0D0))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOnline) "ONLINE" else "OFFLINE",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> HomeTab(
                        context = context,
                        isOnline = isOnline,
                        statusText = statusText,
                        onStatusChange = { statusText = it },
                        onCommand = { cmd, response ->
                            val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                            history = listOf(HistoryItem(cmd, response, time)) + history
                        }
                    )
                    1 -> HistoryScreen(history = history)
                    2 -> ProfileScreen(userName = userName, onOpenPlans = { showTrial = true })
                }
            }

            // Bottom Nav
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101018))
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomTab("🏠", "Home", tab == 0) { tab = 0 }
                BottomTab("🕘", "History", tab == 1) { tab = 1 }
                BottomTab("👤", "Profile", tab == 2) { tab = 2 }
            }
        }
    }
}

@Composable
fun BottomTab(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(horizontal = 18.dp, vertical = 4.dp)
    ) {
        Text(text = icon, fontSize = 22.sp)
        Text(
            text = label,
            color = if (selected) Color(0xFFD4AF37) else Color(0xFF7A8296),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun HomeTab(
    context: android.content.Context,
    isOnline: Boolean,
    statusText: String,
    onStatusChange: (String) -> Unit,
    onCommand: (String, String) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    var listening by remember { mutableStateOf(false) }
    val recognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    val recognizerIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            listening = true
            onStatusChange("SUN RAHA HOON...")
            recognizer.startListening(recognizerIntent)
        } else {
            onStatusChange("MIC PERMISSION CHAHIYE")
        }
    }

    DisposableEffect(Unit) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) { onStatusChange("SUN RAHA HOON...") }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rms: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }

            override fun onError(error: Int) {
                listening = false
                onStatusChange("PHIR SE BOLIYE")
            }

            override fun onResults(results: Bundle?) {
                val texts = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
                if (texts.isNotEmpty()) {
                    val bestText = texts.first()
                    val response = CommandHandler.execute(context, bestText)
                    onStatusChange(response)
                    onCommand(bestText, response)
                    VoiceManager.speak(response)
                }
                listening = false
            }

            override fun onPartialResults(p: Bundle?) {}
            override fun onEvent(e: Int, p: Bundle?) {}
        }
        recognizer.setRecognitionListener(listener)
        onDispose { recognizer.destroy() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        // Glowing Mic Button
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isOnline) Color(0xFF00F0FF).copy(alpha = 0.35f)
                            else Color(0xFF9D4EDD).copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size((105 * pulse).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF101018))
                    .clickable {
                        if (!isOnline) {
                            onStatusChange("PEHLE ONLINE KARO")
                            VoiceManager.speak("Boss, pehle online karo")
                            return@clickable
                        }
                        if (!listening) {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (!granted) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                listening = true
                                onStatusChange("SUN RAHA HOON...")
                                recognizer.startListening(recognizerIntent)
                            }
                        } else {
                            listening = false
                            recognizer.stopListening()
                            onStatusChange("RUK GAYA")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (listening) "⏹" else "🎤", fontSize = 42.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = statusText,
            color = if (isOnline) Color(0xFF00F0FF) else Color(0xFF7A8296),
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))

        // Reference Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101018), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "✨ KAISE KAAM KARE",
                color = Color(0xFFD4AF37),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepCard("1️⃣", "ONLINE KARO", "Permission do", Modifier.weight(1f))
                StepCard("2️⃣", "MIC DABAO", "Awaaz se bolo", Modifier.weight(1f))
                StepCard("3️⃣", "KAAM KARO", "App/Call kholo", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "💡 TRY THESE COMMANDS",
            color = Color(0xFF00F0FF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        val commands = listOf(
            "Open YouTube" to "▶️",
            "Call Mannu" to "📞",
            "Torch On" to "🔦",
            "Time Kya Hai" to "⏰",
            "Set Alarm" to "⏱️",
            "Open Blinkit" to "🛒",
            "Close YouTube" to "❌"
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(commands) { (cmd, emoji) ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1A1F2E))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = emoji, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(text = cmd, color = Color(0xFFF0D68A), fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun StepCard(number: String, title: String, desc: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF0B0F1A), RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = number, fontSize = 20.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            color = Color(0xFFD4AF37),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = desc,
            color = Color(0xFF7A8296),
            fontSize = 9.sp,
            textAlign = TextAlign.Center
        )
    }
}
