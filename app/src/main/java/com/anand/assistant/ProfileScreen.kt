package com.anand.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(userName: String = "Boss") {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))

        // Avatar with neon ring
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF9D4EDD).copy(alpha = 0.5f), Color(0xFF101018))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "👑", fontSize = 48.sp)
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = userName.uppercase(),
            color = Color(0xFFD4AF37),
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Text(
            text = "Premium Member",
            color = Color(0xFF00F0FF),
            fontSize = 13.sp
        )

        Spacer(Modifier.height(26.dp))

        // Plan Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101018), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "📅 TRIAL STATUS",
                color = Color(0xFF9D4EDD),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "2 Din Free Trial Chal Raha Hai",
                color = Color(0xFFF0D68A),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { /* TODO: TrialScreen open */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFD4AF37), Color(0xFFF0D68A))),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "PLANS DEKHO ➔",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Settings list (static for now)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101018), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "⚙️ SETTINGS", color = Color(0xFF00F0FF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(text = "Wake Word: \"Hey Anand\"", color = Color(0xFFB8C0D0), fontSize = 14.sp)
            Text(text = "Language: Hindi / English", color = Color(0xFFB8C0D0), fontSize = 14.sp)
            Text(text = "Voice Feedback: On", color = Color(0xFFB8C0D0), fontSize = 14.sp)
            Text(text = "About App", color = Color(0xFFB8C0D0), fontSize = 14.sp)
        }
    }
}
