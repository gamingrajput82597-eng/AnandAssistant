package com.anand.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrialScreen(onBack: () -> Unit, onSelectPlan: (String) -> Unit) {
    val plans = listOf(
        Triple("FREE TRIAL", "₹0", "2 Din"),
        Triple("STARTER", "₹50", "10 Din"),
        Triple("POPULAR", "₹79", "20 Din"),
        Triple("BEST VALUE", "₹99", "30 Din")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .padding(20.dp)
    ) {
        Text(
            text = "← BACK",
            color = Color(0xFF00F0FF),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "💎 PREMIUM PLANS",
            color = Color(0xFFD4AF37),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(20.dp))

        plans.forEach { (title, price, duration) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .background(Color(0xFF101018), RoundedCornerShape(12.dp))
                    .clickable { onSelectPlan(title) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, color = Color(0xFF9D4EDD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = duration, color = Color(0xFFF0D68A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(text = price, color = Color(0xFF00F0FF), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
