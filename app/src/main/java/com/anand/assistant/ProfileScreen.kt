package com.anand.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(
    userName: String = "Boss",
    onOpenPlans: () -> Unit = {}
) {
    var voiceType by remember { mutableStateOf(VoiceManager.getVoiceType()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))

        // Avatar
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF101018)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "👑", fontSize = 44.sp)
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = userName.uppercase(),
            color = Color(0xFFD4AF37),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Premium Member",
            color = Color(0xFF00F0FF),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))

        // Trial Status Card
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
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "2 Din Free Trial Baaki",
                color = Color(0xFFF0D68A),
                fontSize = 16.sp
            )
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onOpenPlans,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "PLANS DEKHO ➔",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Settings Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101018), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "⚙️ SETTINGS",
                color = Color(0xFF00F0FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            // Voice Type Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔊", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Assistant Voice",
                    color = Color(0xFFB8C0D0),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1A1F2E))
                        .clickable {
                            val newType = if (voiceType == "male") "female" else "male"
                            voiceType = newType
                            VoiceManager.setVoiceType(newType)
                            VoiceManager.speak(
                                if (newType == "male") "Boss, male voice ready"
                                else "Boss, female voice ready"
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (voiceType == "male") "👨 MALE" else "👩 FEMALE",
                        color = Color(0xFFD4AF37),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Test voice button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        VoiceManager.speak("Boss, main aapka Anand assistant hoon. Batao kya karna hai")
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔈", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Voice Test Suno",
                    color = Color(0xFFB8C0D0),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "PLAY ➔",
                    color = Color(0xFF00F0FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            SettingRow("🎤", "Wake Word", "\"Hey Anand\"")
            SettingRow("🌐", "Language", "Hindi / English")
            SettingRow("ℹ️", "About App", "v1.0.0")
        }
    }
}

@Composable
fun SettingRow(icon: String, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            color = Color(0xFFB8C0D0),
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = Color(0xFFD4AF37),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
