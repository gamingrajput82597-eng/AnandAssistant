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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HistoryItem(val command: String, val response: String, val time: String)

@Composable
fun HistoryScreen(history: List<HistoryItem> = emptyList()) {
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

        if (history.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🎙️", fontSize = 56.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "ABHI TAK KOI COMMAND NAHI",
                        color = Color(0xFFD4AF37),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Mic dabao aur bolo\n\"Open YouTube\"",
                        color = Color(0xFF7A8296),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF101018), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎤", fontSize = 16.sp)
                            Spacer(Modifier.width(10.dp))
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
                        if (item.response.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "↳ ${item.response}",
                                color = Color(0xFF00F0FF),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
