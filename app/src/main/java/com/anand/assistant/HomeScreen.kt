package com.anand.assistant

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen(
    isOnline: Boolean,
    onToggleOnline: (Boolean) -> Unit,
    userName: String = "Boss"
) {
    var tab by remember { mutableIntStateOf(0) }
    var showTrial by remember { mutableStateOf(false) }

    if (showTrial) {
        TrialScreen(
            onBack = { showTrial = false },
            onSelectPlan = { showTrial = false }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF050508), Color(0xFF0F1424)))
            )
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
                        .clickable { onToggleOnline(!isOnline) }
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
                    0 -> HomeTab(isOnline)
                    1 -> HistoryScreen()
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

        // Glowing Mic Button
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isOnline) Color(0xFF00F0FF).copy(alpha = 0.35f) else Color(0xFF9D4EDD).copy(alpha = 0.25f),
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

        Spacer(Modifier.height(8.dp))

        Text(
            text = if (isOnline) "SUN RAHA HOON..." else "OFFLINE HAI",
            color = if (isOnline) Color(0xFF00F0FF) else Color(0xFF7A8296),
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(18.dp))

        // --- Reference Cards: HOW IT WORKS ---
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
                StepCard("2️⃣", "HEY ANAND", "Awaaz se bolo", Modifier.weight(1f))
                StepCard("3️⃣", "KAAM KARO", "App/Call kholo", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- Example Commands Chips ---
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
            "Open WhatsApp" to "💬"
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
