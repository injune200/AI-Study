package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.* // 모든 기본 아이콘 사용
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun MainSubjectScreen(
    onSettingsClick: () -> Unit,
    onScoreCardClick: () -> Unit,
    onChatClick: (String, Color, ImageVector) -> Unit
) {
    val headerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF009688), Color(0xFF00BCD4))
    )
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp).background(headerGradient).padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("수능 AI 공부방", color = Color.White, fontSize = 18.sp)
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, "Settings", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
                Text("✨ 오늘도 화이팅!", color = Color.White, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("어떤 과목 공부할까요?", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF9C27B0)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clickable { onScoreCardClick() }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("모의고사 성적", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("3월, 6월, 9월 성적 관리", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ArrowForward, "", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // [수정] 아이콘을 기본 아이콘(Email, Add, Star 등)으로 변경하여 오류 방지
            SubjectCard("국어", "문학·문법·독서", Icons.Filled.Email, Color(0xFFE91E63), onChatClick)
            SubjectCard("수학", "미적분·확통·기하", Icons.Filled.Add, Color(0xFF3F51B5), onChatClick)
            SubjectCard("영어", "독해·문법·어휘", Icons.Filled.Star, Color(0xFF009688), onChatClick)
            SubjectCard("생명과학", "세포·유전·생태", Icons.Filled.Favorite, Color(0xFF4CAF50), onChatClick)
            SubjectCard("지구과학", "지질·대기·우주", Icons.Filled.Home, Color(0xFFFF9800), onChatClick)

            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

@Composable
fun SubjectCard(
    title: String,
    desc: String,
    icon: ImageVector,
    iconColor: Color,
    onChatClick: (String, Color, ImageVector) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onChatClick(title, iconColor, icon) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(desc, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text("AI 선생님 >", fontSize = 12.sp, color = Color(0xFF009688), fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(iconColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, "", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun SettingsDialog(onDismiss: () -> Unit, isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("설정", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray) }
                }
                Text("앱 설정을 변경할 수 있습니다", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("다크모드", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text("어두운 테마 사용", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onThemeChange,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF009688))
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}