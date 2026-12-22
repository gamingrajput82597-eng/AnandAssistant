package com.anand.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HistoryItem(val command: String, val time: String)

@Composable
fun HistoryScreen(history: List<HistoryItem> = emptyList()) {
    val sample = if (history.isEmpty()) listOf(
        HistoryItem("open YouTube", "10:30 AM"),
        HistoryItem("call Mannu", "10:25 AM"),
        HistoryItem("time kya hai", "10:20 AM"),
        HistoryItem("torch on", "09:15 PM"),
        HistoryItem("open Instagram", "09:10 PM")
    ) else history

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .padding(16.dp)
    ) {
        Text(
            text = "🕘 HISTORY",
            color = Color(0xFF00F0FF),
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sample) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF101018), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎤", fontSize = 18.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = item.command,
                        color = Color(0xFFF0D68A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.time,
                        color = Color(0xFF7A8296),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
