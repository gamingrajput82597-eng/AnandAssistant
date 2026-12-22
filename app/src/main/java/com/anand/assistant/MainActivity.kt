package com.anand.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var screen by remember { mutableStateOf("splash") }
            var isOnline by remember { mutableStateOf(false) }
            var userName by remember { mutableStateOf("Boss") }

            when (screen) {
                "splash" -> SplashScreen(onTimeout = { screen = "onboarding" })
                "onboarding" -> OnboardingScreen(onFinish = { screen = "permission" })
                "permission" -> PermissionScreen(onAllGranted = { screen = "home" })
                "home" -> MainScreen(
                    isOnline = isOnline,
                    onToggleOnline = { isOnline = it },
                    userName = userName
                )
            }
        }
    }
}
