package org.example.admin.screens

//package org.example.adminapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.example.admin.models.User
import org.example.admin.repository.AuthRepository

@Composable
fun UserDetailScreen(
    user: User,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onBackClick: () -> Unit
) {
    val repository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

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
                text = "사용자 세부 사항(User Details)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 유저 정보
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 프로필 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 프로필 아이콘
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color(0xFF6200EE).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.nickname.firstOrNull()?.toString()?.uppercase() ?: "U",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6200EE)
                        )
                    }

                    Text(
                        text = user.nickname,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )

                    // 역할 뱃지
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (user.role == "TEACHER") Color(0xFF6200EE) else Color(0xFF03A9F4)
                    ) {
                        Text(
                            text = user.role,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 상세 정보 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Account Information",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )

                    Divider(color = Color(0xFFEEEEEE))

                    DetailRow(label = "Email", value = user.email)
                    DetailRow(label = "User ID", value = user.id)
                    DetailRow(label = "Created At", value = user.createdAt)
                    DetailRow(
                        label = "Status",
                        value = if (user.approved) "승인 완료(Approved)" else "승인 중(Pending)",
                        valueColor = if (user.approved) Color(0xFF4CAF50) else Color(0xFFFFA726)
                    )
                }
            }
        }

        // 승인/거절 버튼
        if (!user.approved) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 거절 버튼
                Button(
                    onClick = { showRejectDialog = true },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF5252)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isProcessing
                ) {
                    Text(
                        text = "승인 거절(Reject)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 승인 버튼
                Button(
                    onClick = { showApproveDialog = true },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isProcessing
                ) {
                    Text(
                        text = "승인(Approve)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // 승인 확인 다이얼로그
    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = {
                Text(
                    text = "승인 사용자(Approve User)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("정말로 승인하시겠습니까?(Are you sure you want to approve ${user.nickname}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            val success = repository.approveUser(user.id)
                            isProcessing = false
                            if (success) {
                                showApproveDialog = false
                                onApprove()
                            }
                        }
                    }
                ) {
                    Text("승인(Approve)", color = Color(0xFF4CAF50))
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) {
                    Text("취소(Cancel)", color = Color(0xFF999999))
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    // 거절 확인 다이얼로그
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = {
                Text(
                    text = "Reject User",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to reject ${user.nickname}? This will delete their account.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            val success = repository.rejectUser(user.id)
                            isProcessing = false
                            if (success) {
                                showRejectDialog = false
                                onReject()
                            }
                        }
                    }
                ) {
                    Text("Reject", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Cancel", color = Color(0xFF999999))
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = Color(0xFF333333)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF999999)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = valueColor,
            fontWeight = FontWeight.Medium
        )
    }
}