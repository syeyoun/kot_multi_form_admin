package org.example.admin.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.admin.models.District
import org.example.admin.models.Post
import org.example.admin.models.Subject
import org.example.admin.models.subjects
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import org.example.admin.models.PostEntity
import org.example.admin.repository.PostRepository
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import kotlinx.datetime.toLocalDateTime
import org.example.admin.models.ApplicationEntity
import org.example.admin.repository.ApplicationRepository
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListScreen(
    selectedDistrict: District,
//    post = post,
    currentUserId: String,
    onApplyClick: (PostEntity) -> Unit,  // Post → PostEntity
//    onApplyClick = { onApplyClick(post) },
    onBackClick: () -> Unit
) {
    val repository = remember { PostRepository() }
    val scope = rememberCoroutineScope()

    var postList by remember { mutableStateOf<List<PostEntity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var searchDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }  // 추가!

    // 화면 진입시 게시글 로드
    LaunchedEffect(selectedDistrict.id) {
        isLoading = true
        postList = repository.getPostsByDistrict(selectedDistrict.id)
        isLoading = false
    }

    // 필터링된 게시글
    val filteredPosts = postList.filter { post ->
        (selectedSubject == null || post.subjectId == selectedSubject?.id) &&
                (searchDate.isEmpty() || post.startDate.contains(searchDate) || post.endDate.contains(searchDate))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // 헤더
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF6200EE))
                .padding(vertical = 16.dp, horizontal = 16.dp)
        ) {
            Text(
                text = "← 뒤로(Back)",
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier
                    .clickable { onBackClick() }
                    .align(Alignment.CenterStart)
            )
            Text(
                text = "${selectedDistrict.name} Posts",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 필터 영역
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Subject Filter",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF666666)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    subject = null,
                    label = "All",
                    isSelected = selectedSubject == null,
                    onClick = { selectedSubject = null }
                )

                subjects.forEach { subject ->
                    FilterChip(
                        subject = subject,
                        label = subject.name,
                        isSelected = selectedSubject?.id == subject.id,
                        onClick = { selectedSubject = subject }
                    )
                }
            }

            // 날짜 필터 (DatePicker로 변경!)
            Text(
                text = "Date Filter",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF666666)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // DatePicker 버튼
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📅",
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = searchDate.ifEmpty { "Select date" },
                            fontSize = 14.sp,
                            color = if (searchDate.isEmpty()) Color(0xFF999999) else Color(0xFF333333),
                            fontWeight = if (searchDate.isEmpty()) FontWeight.Normal else FontWeight.Medium
                        )
                    }
                }

                // 초기화 버튼
                if (searchDate.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { searchDate = "" },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFF5252)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✕",
                                fontSize = 24.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Total ${filteredPosts.size} posts",
            fontSize = 14.sp,
            color = Color(0xFF666666),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (filteredPosts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No posts available",
                    fontSize = 16.sp,
                    color = Color(0xFF999999)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPosts) { post ->
                    PostEntityCard(
                        post = post,
                        currentUserId = currentUserId,  // 추가!
                        onApplyClick = { onApplyClick(post) }
                    )
                }
            }
        }
    }
    // DatePicker Dialog
    if (showDatePicker) {
        CustomDatePickerDialog(
            onDateSelected = { date ->
                searchDate = date
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun FilterChip(
    subject: Subject?,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF6200EE) else Color(0xFFF0F0F0)
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = if (isSelected) Color.White else Color(0xFF666666),
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun PostCard(
    post: Post,
    onApplyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 제목
            Text(
                text = post.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )

            // 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(label = post.subject.name, color = Color(0xFF6200EE))
                InfoChip(label = "${post.startDate} ~ ${post.endDate}", color = Color(0xFF03A9F4))
            }

            // 내용 미리보기
            if (post.content.isNotEmpty()) {
                Text(
                    text = post.content,
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    maxLines = 2
                )
            }

            // 신청 버튼
            Button(
                onClick = onApplyClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6200EE)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "apply",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InfoChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PostEntityCard(
    post: PostEntity,
    onApplyClick: () -> Unit,
    currentUserId: String  // 추가!
) {
    val appRepo = remember { ApplicationRepository() }
    val scope = rememberCoroutineScope()

    var applications by remember { mutableStateOf<List<ApplicationEntity>>(emptyList()) }

    // 신청자 수 조회
    LaunchedEffect(post.id) {
        applications = appRepo.getApplicationsByPost(post.id)
    }

    val myApplication = applications.find { it.userId == currentUserId }
    val queueSize = applications.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = post.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Queue: $queueSize/3",
                    fontSize = 13.sp,
                    color = if (queueSize >= 3) Color(0xFFFF5252) else Color(0xFF999999)
                )

                // 내 상태 표시
                if (myApplication != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (myApplication.status) {
                            "CHATTING" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                            "WAITING" -> Color(0xFFFFA726).copy(alpha = 0.1f)
                            else -> Color(0xFF999999).copy(alpha = 0.1f)
                        }
                    ) {
                        Text(
                            text = when (myApplication.status) {
                                "CHATTING" -> "💬 Chatting"
                                "WAITING" -> "⏳ Waiting #${myApplication.queuePosition}"
                                else -> "✓ Completed"
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = when (myApplication.status) {
                                "CHATTING" -> Color(0xFF4CAF50)
                                "WAITING" -> Color(0xFFFFA726)
                                else -> Color(0xFF999999)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Apply 버튼
            Button(
                onClick = onApplyClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6200EE)
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = myApplication == null && queueSize < 3  // 조건!
            ) {
                Text(
                    text = when {
                        myApplication != null -> "Already Applied"
                        queueSize >= 3 -> "Queue Full"
                        else -> "Apply"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun CustomDatePickerDialog(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = kotlinx.datetime.Instant
                            .fromEpochMilliseconds(millis)
                            .toLocalDateTime(kotlinx.datetime.TimeZone.UTC)
                        val formatted = "${date.year}-${date.monthNumber.toString().padStart(2, '0')}-${date.dayOfMonth.toString().padStart(2, '0')}"
                        onDateSelected(formatted)
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        androidx.compose.material3.DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                selectedDayContainerColor = Color(0xFF6200EE)
            )
        )
    }
}