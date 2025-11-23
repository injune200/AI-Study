package com.example.myapplication

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

// 색상 정의
private val GreenColor = Color(0xFF00C897)
private val PurpleColor = Color(0xFF8E24AA)

// 성적 데이터 모델
data class ScoreRecord(
    val id: Long = System.currentTimeMillis(),
    val examName: String,
    val year: String,
    val korean: String,
    val math: String,
    val english: String,
    val science1: String,
    val science2: String
) {
    val month: Int
        get() = examName.filter { it.isDigit() }.toIntOrNull() ?: 0

    val averageGrade: Double
        get() {
            val list = listOfNotNull(
                korean.toDoubleOrNull(), math.toDoubleOrNull(), english.toDoubleOrNull(),
                science1.toDoubleOrNull(), science2.toDoubleOrNull()
            )
            return if (list.isNotEmpty()) list.average() else 0.0
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    // 성적 리스트 상태
    val scoreList = remember { mutableStateListOf<ScoreRecord>() }
    var showDialog by remember { mutableStateOf(false) }

    // [핵심] 화면이 처음 켜질 때 저장된 데이터 불러오기
    LaunchedEffect(Unit) {
        scoreList.clear()
        scoreList.addAll(ScoreRepository.load(context))
    }

    val totalCount = scoreList.size
    val totalAverage = if (scoreList.isNotEmpty()) {
        scoreList.map { it.averageGrade }.average()
    } else { 0.0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("모의고사 성적", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(paddingValues)) {

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // 1. 상단 요약 카드
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "전체 기록",
                        value = "$totalCount",
                        unit = "회",
                        icon = Icons.Filled.Check,
                        color = GreenColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "평균 등급",
                        value = String.format("%.1f", totalAverage),
                        unit = "등급",
                        icon = Icons.Filled.Star,
                        color = PurpleColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. 추가 버튼
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("성적 추가하기", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. 리스트 영역
                if (scoreList.isEmpty()) {
                    EmptyStateCard()
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(scoreList, key = { it.id }) { score ->
                            ScoreItemCard(
                                score = score,
                                onDeleteClick = {
                                    // [삭제 시 저장]
                                    scoreList.remove(score)
                                    ScoreRepository.save(context, scoreList)
                                }
                            )
                        }
                    }
                }
            }

            if (showDialog) {
                AddScoreDialog(
                    currentList = scoreList,
                    onDismiss = { showDialog = false },
                    onAdd = { newScore ->
                        scoreList.add(newScore)
                        // 정렬 후 저장
                        scoreList.sortWith(
                            compareByDescending<ScoreRecord> { it.year.toIntOrNull() ?: 0 }
                                .thenByDescending { it.month }
                        )
                        // [추가 시 저장]
                        ScoreRepository.save(context, scoreList)
                        showDialog = false
                    }
                )
            }
        }
    }
}

// ================= 데이터 저장소 (영구 저장 로직) =================
object ScoreRepository {
    private const val PREF_NAME = "StudyAppPrefs"
    private const val KEY_SCORES = "scores_admin" // 'admin' 계정용 키

    // 리스트를 JSON 문자열로 변환해서 저장
    fun save(context: Context, list: List<ScoreRecord>) {
        val jsonArray = JSONArray()
        list.forEach { record ->
            val obj = JSONObject().apply {
                put("id", record.id)
                put("examName", record.examName)
                put("year", record.year)
                put("korean", record.korean)
                put("math", record.math)
                put("english", record.english)
                put("science1", record.science1)
                put("science2", record.science2)
            }
            jsonArray.put(obj)
        }

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SCORES, jsonArray.toString()).apply()
    }

    // 저장된 JSON을 다시 리스트로 불러오기
    fun load(context: Context): List<ScoreRecord> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_SCORES, null) ?: return emptyList()

        val list = mutableListOf<ScoreRecord>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(ScoreRecord(
                    id = obj.optLong("id"),
                    examName = obj.getString("examName"),
                    year = obj.getString("year"),
                    korean = obj.getString("korean"),
                    math = obj.getString("math"),
                    english = obj.getString("english"),
                    science1 = obj.getString("science1"),
                    science2 = obj.getString("science2")
                ))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // 불러온 후 자동 정렬
        return list.sortedWith(
            compareByDescending<ScoreRecord> { it.year.toIntOrNull() ?: 0 }
                .thenByDescending { it.month }
        )
    }
}

// ================= UI 컴포넌트 =================

@Composable
fun ScoreItemCard(score: ScoreRecord, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(score.examName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("${score.year}년", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = PurpleColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "평균 ${String.format("%.1f", score.averageGrade)}",
                            color = PurpleColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "삭제", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GradeInfo("국어", score.korean)
                GradeInfo("수학", score.math)
                GradeInfo("영어", score.english)
                GradeInfo("생명", score.science1)
                GradeInfo("지구", score.science2)
            }
        }
    }
}

@Composable
fun GradeInfo(subject: String, grade: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(subject, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            if (grade.isEmpty()) "-" else grade,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AddScoreDialog(currentList: List<ScoreRecord>, onDismiss: () -> Unit, onAdd: (ScoreRecord) -> Unit) {
    val context = LocalContext.current
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val yearOptions = (currentYear downTo 1900).map { it.toString() }

    var examName by remember { mutableStateOf("3월 모의고사") }
    var year by remember { mutableStateOf(currentYear.toString()) }
    var kor by remember { mutableStateOf("") }
    var math by remember { mutableStateOf("") }
    var eng by remember { mutableStateOf("") }
    var sci1 by remember { mutableStateOf("") }
    var sci2 by remember { mutableStateOf("") }
    var expandedExam by remember { mutableStateOf(false) }
    var expandedYear by remember { mutableStateOf(false) }
    val examOptions = listOf("3월 모의고사", "6월 모의고사", "9월 모의고사", "11월 수능")

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("모의고사 성적 추가", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) { Icon(Icons.Filled.Close, "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Text("모의고사 성적을 등급으로 선택하세요", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1.5f)) {
                        OutlinedTextField(
                            value = examName, onValueChange = {}, readOnly = true, label = { Text("시험") },
                            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
                            modifier = Modifier.fillMaxWidth().clickable { expandedExam = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            )
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expandedExam = true })
                        DropdownMenu(expanded = expandedExam, onDismissRequest = { expandedExam = false }) {
                            examOptions.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { examName = option; expandedExam = false }) }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = year, onValueChange = {}, readOnly = true, label = { Text("연도") },
                            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
                            modifier = Modifier.fillMaxWidth().clickable { expandedYear = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            )
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expandedYear = true })
                        DropdownMenu(expanded = expandedYear, onDismissRequest = { expandedYear = false }, modifier = Modifier.heightIn(max = 200.dp)) {
                            yearOptions.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { year = option; expandedYear = false }) }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                GradeInput("국어 등급", kor) { kor = it }
                Spacer(modifier = Modifier.height(12.dp))
                GradeInput("수학 등급", math) { math = it }
                Spacer(modifier = Modifier.height(12.dp))
                GradeInput("영어 등급", eng) { eng = it }
                Spacer(modifier = Modifier.height(12.dp))
                GradeInput("생명과학", sci1) { sci1 = it }
                Spacer(modifier = Modifier.height(12.dp))
                GradeInput("지구과학", sci2) { sci2 = it }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (kor.isBlank() || math.isBlank() || eng.isBlank() || sci1.isBlank() || sci2.isBlank()) {
                            Toast.makeText(context, "모든 과목의 성적을 입력해주세요.", Toast.LENGTH_SHORT).show()
                        } else {
                            val isDuplicate = currentList.any { it.year == year && it.examName == examName }
                            if (isDuplicate) {
                                Toast.makeText(context, "${year}년 ${examName}는 이미 등록된 성적입니다.", Toast.LENGTH_SHORT).show()
                            } else {
                                onAdd(ScoreRecord(examName = examName, year = year, korean = kor, math = math, english = eng, science1 = sci1, science2 = sci2))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = GreenColor), shape = RoundedCornerShape(8.dp)
                ) { Text("추가", color = Color.White, fontWeight = FontWeight.Bold) }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text("취소", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun GradeInput(label: String, value: String, onValueChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val gradeOptions = (1..9).map { it.toString() }

    Column {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (value.isEmpty()) "" else "${value}등급",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("선택하세요") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    focusedBorderColor = GreenColor,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                )
            )

            Box(modifier = Modifier.matchParentSize().clickable { expanded = true })

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 250.dp)
            ) {
                gradeOptions.forEach { grade ->
                    DropdownMenuItem(
                        text = { Text("${grade}등급") },
                        onClick = {
                            onValueChange(grade)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("아직 기록된 성적이 없습니다", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Text("성적을 추가하여 학습 성과를 관리해보세요", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, unit: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier.height(110.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, color = Color.White, fontSize = 14.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Start) {
                Text(value, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(unit, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}