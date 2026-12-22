package com.anand.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

data class OnboardSlide(
    val icon: String,
    val title: String,
    val desc: String,
    val glowColor: Color
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val slides = listOf(
        OnboardSlide("🎙️", "SUNTA HOON HAMESHA", "Sirf 'Hey Anand' bolo — bina phone chhue, screen off hone par bhi.", Color(0xFF00F0FF)),
        OnboardSlide("⚡", "SMART COMMANDS", "Open YouTube, call Mannu, set alarm, torch — sab kuch sirf awaaz se.", Color(0xFF9D4EDD)),
        OnboardSlide("👑", "PREMIUM EXPERIENCE", "Royal dark-gold design, neon glow, aur ultra-fast performance.", Color(0xFFD4AF37))
    )
    var page by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF050508), Color(0xFF0F1424))
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Icon Circle
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                slides[page].glowColor.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = slides[page].icon, fontSize = 72.sp)
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = slides[page].title,
                color = slides[page].glowColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = slides[page].desc,
                color = Color(0xFFB8C0D0),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(44.dp))

            // Page indicators
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                slides.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(if (i == page) 14.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == page) slides[page].glowColor else Color(0xFF333A4A)
                            )
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            // Glowing Gradient Button
            Button(
                onClick = { if (page < slides.lastIndex) page++ else onFinish() },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFD4AF37), Color(0xFFF0D68A))
                            ),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 48.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (page == slides.lastIndex) "SHURU KAREIN ➔" else "AAGE BADHEIN ➔",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
