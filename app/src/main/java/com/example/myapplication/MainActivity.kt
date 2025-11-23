package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// [수정] 화면 상태에 CHAT_DETAIL 추가
enum class ScreenState {
    SPLASH, INTRO, LOGIN_FORM, MAIN_HOME, SCORE_DETAIL, CHAT_DETAIL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }
            var showSettingsDialog by remember { mutableStateOf(false) }

            // [추가] 현재 선택된 과목 정보를 저장할 변수들
            var selectedSubjectName by remember { mutableStateOf("") }
            var selectedSubjectColor by remember { mutableStateOf(Color.Gray) }
            var selectedSubjectIcon by remember { mutableStateOf(Icons.Filled.Home) }

            MaterialTheme(
                colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf(ScreenState.SPLASH) }

                    when (currentScreen) {
                        ScreenState.SPLASH -> {
                            SplashScreen(onTimeout = { currentScreen = ScreenState.INTRO })
                        }
                        ScreenState.INTRO -> {
                            IntroScreen(onStartClick = { currentScreen = ScreenState.LOGIN_FORM })
                        }
                        ScreenState.LOGIN_FORM -> {
                            LoginFormScreen(
                                onBackClick = { currentScreen = ScreenState.INTRO },
                                onLoginSuccess = { currentScreen = ScreenState.MAIN_HOME }
                            )
                        }
                        ScreenState.MAIN_HOME -> {
                            MainSubjectScreen(
                                onSettingsClick = { showSettingsDialog = true },
                                onScoreCardClick = { currentScreen = ScreenState.SCORE_DETAIL },
                                // [수정] 과목 카드 클릭 시 정보 저장 후 채팅 화면으로 이동
                                onChatClick = { name, color, icon ->
                                    selectedSubjectName = name
                                    selectedSubjectColor = color
                                    selectedSubjectIcon = icon
                                    currentScreen = ScreenState.CHAT_DETAIL
                                }
                            )
                        }
                        ScreenState.SCORE_DETAIL -> {
                            ScoreScreen(
                                onBackClick = { currentScreen = ScreenState.MAIN_HOME }
                            )
                        }
                        // [추가] 채팅 화면 연결
                        ScreenState.CHAT_DETAIL -> {
                            ChatScreen(
                                subjectName = selectedSubjectName,
                                themeColor = selectedSubjectColor,
                                icon = selectedSubjectIcon,
                                onBackClick = { currentScreen = ScreenState.MAIN_HOME }
                            )
                        }
                    }

                    if (showSettingsDialog) {
                        SettingsDialog(
                            onDismiss = { showSettingsDialog = false },
                            isDarkTheme = isDarkTheme,
                            onThemeChange = { isDarkTheme = it }
                        )
                    }
                }
            }
        }
    }
}