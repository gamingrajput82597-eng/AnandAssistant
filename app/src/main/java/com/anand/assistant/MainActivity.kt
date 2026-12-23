package com.anand.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Voice engine initialize karo
        VoiceManager.init(this)
        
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

    override fun onDestroy() {
        super.onDestroy()
        VoiceManager.shutdown()
    }
}
