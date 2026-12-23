package com.anand.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startForegroundService

@Composable
fun MainScreen(
    isOnline: Boolean,
    onToggleOnline: (Boolean) -> Unit,
    userName: String = "Boss"
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showTrial by remember { mutableStateOf(false) }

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
                    fontWeight = FontWeight.ExtraBold
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isOnline) Color(0xFF00C26E) else Color(0xFF3A3F4A))
                        .clickable {
                            val newState = !isOnline
                            onToggleOnline(newState)

                            if (newState) {
                                // Online hote hi background listening start
                                val intent = Intent(context, VoiceService::class.java)
                                ContextCompat.startForegroundService(context, intent)
                            } else {
                                context.stopService(Intent(context, VoiceService::class.java))
                            }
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
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> HomeTab(isOnline)
                    1 -> HistoryScreen()
                    2 -> ProfileScreen(userName = userName, onOpenPlans = { showTrial = true })
                }
            }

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
fun HomeTab(isOnline: Boolean) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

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
                    .background(Color(0xFF101018)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎤", fontSize = 42.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Neeche status text hata diya (sirf Online/Offline dikhega)
        Text(
            text = if (isOnline) "ONLINE — SUN RAHA HOON" else "OFFLINE",
            color = if (isOnline) Color(0xFF00F0FF) else Color(0xFF7A8296),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(20.dp))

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
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepCard("1️⃣", "ONLINE KARO", "Permission do", Modifier.weight(1f))
                StepCard("2️⃣", "BOLO", "Open YouTube", Modifier.weight(1f))
                StepCard("3️⃣", "KAAM", "App/Call", Modifier.weight(1f))
            }
        }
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
            fontWeight = FontWeight.Bold
        )
        Text(
            text = desc,
            color = Color(0xFF7A8296),
            fontSize = 9.sp
        )
    }
}
