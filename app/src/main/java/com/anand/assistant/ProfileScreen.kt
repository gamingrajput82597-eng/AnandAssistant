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
fun ProfileScreen(
    userName: String = "Boss",
    onOpenPlans: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))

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

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101018), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(text = "📅 TRIAL STATUS", color = Color(0xFF9D4EDD), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(text = "2 Din Free Trial Baaki", color = Color(0xFFF0D68A), fontSize = 16.sp)

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onOpenPlans,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                shape = RoundedCornerShape(50)
            ) {
                Text(text = "PLANS DEKHO ➔", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
