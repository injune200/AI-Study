package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// 메시지 데이터 모델
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String = SimpleDateFormat("a hh:mm", Locale.KOREA).format(Date())
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    subjectName: String,
    themeColor: Color,
    icon: ImageVector,
    onBackClick: () -> Unit
) {
    // ================= API 설정 영역 =================
    // ★★★ 기존에 잘 작동하던 API 키를 여기에 그대로 두세요 ★★★
    val apiKey = BuildConfig.GEMINI_API_KEY

    val generativeModel = remember {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = apiKey
        )
    }

    val chat = remember {
        generativeModel.startChat(
            history = listOf(
                content(role = "user") { text("당신은 지금부터 고등학생을 가르치는 친절하고 전문적인 '$subjectName' 선생님입니다. 학생의 질문에 이해하기 쉽게 설명해주세요. 존댓말을 사용하세요.") },
                content(role = "model") { text("네, 알겠습니다! 저는 $subjectName 선생님입니다. 무엇이든 물어보세요.") }
            )
        )
    }
    // ================================================

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (messages.isEmpty()) {
            messages.add(ChatMessage("안녕하세요! $subjectName 선생님입니다. \n궁금한 내용을 질문해주세요 \uD83D\uDE0A", false))
        }
    }

    fun sendMessage() {
        if (inputText.isBlank() || isLoading) return

        val userMsg = inputText
        inputText = ""

        messages.add(ChatMessage(userMsg, true))
        isLoading = true
        coroutineScope.launch {
            listState.animateScrollToItem(messages.size - 1)
            try {
                val response = chat.sendMessage(userMsg)
                val aiReply = response.text ?: "죄송해요, 답변을 생성하지 못했어요."
                messages.add(ChatMessage(aiReply, false))
            } catch (e: Exception) {
                messages.add(ChatMessage("오류가 발생했습니다: ${e.localizedMessage}", false))
            } finally {
                isLoading = false
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(subjectName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = themeColor)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                // [수정] 배경색을 테마 Background로 변경
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(message, themeColor, icon)
                }

                if (isLoading) {
                    item {
                        Text(
                            text = "AI 선생님이 답변을 작성 중입니다...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, // [수정]
                            modifier = Modifier.padding(start = 50.dp)
                        )
                    }
                }
            }

            // 하단 입력창 영역
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // [수정] 입력창 배경색을 테마 Surface로 변경
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "$subjectName\uC5D0 대해 질문해보세요...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, // [수정]
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        // [수정] 입력 필드 색상을 테마에 맞게 변경
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { sendMessage() },
                    enabled = !isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .background(if (isLoading) Color.Gray else themeColor, CircleShape)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

// 말풍선 컴포넌트
@Composable
fun ChatBubble(message: ChatMessage, themeColor: Color, icon: ImageVector) {
    val isUser = message.isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    // [수정] 프로필 배경색 테마 적용
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = themeColor)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(horizontalAlignment = if (isUser) Alignment.End else Alignment.Start) {
            Surface(
                // [수정] AI 말풍선은 Surface 색상, 유저는 테마 색상
                color = if (isUser) themeColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = if (isUser) RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
                else RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(12.dp),
                    // [수정] 글자색 자동 반전
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message.timestamp,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant, // [수정]
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}