package com.anand.assistant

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

                // Online/Offline Toggle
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

            // Body (Tabs)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> HomeTab(isOnline)
                    1 -> HistoryScreen()
                    2 -> ProfileScreen(userName)
                }
            }

            // Bottom Navigation (3 Tabs)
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
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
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
                    .size((120 * pulse).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF101018)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎤", fontSize = 48.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = if (isOnline) "SUN RAHA HOON..." else "OFFLINE HAI",
            color = if (isOnline) Color(0xFF00F0FF) else Color(0xFF7A8296),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (isOnline) "\"Hey Anand, open YouTube\"" else "Online karo aur bolo",
            color = Color(0xFFB8C0D0),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
