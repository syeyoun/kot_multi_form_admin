package org.example.admin.screens

//package org.example.adminapp.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class UserApprovalCategory {
    TEACHER,
    FORMER_TEACHER
}

@Composable
fun AdminProfileScreen(
    onCategorySelect: (UserApprovalCategory) -> Unit
) {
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
                .padding(vertical = 24.dp, horizontal = 16.dp)
        ) {
            Text(
                text = "사용자 승인(User Approval)",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 선택 카드들
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Teacher 카드
            CategoryCard(
                title = "현직 교사(Teacher)",
                emoji = "👨‍🏫",
                description = "현직 교사 신청 승인(Approve new teacher applications)",
                onClick = { onCategorySelect(UserApprovalCategory.TEACHER) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Former Teacher 카드
            CategoryCard(
                title = "전직 교사(Former Teacher)",
                emoji = "👴",
                description = "전직 교사 신청 승인(Review former teacher records)",
                onClick = { onCategorySelect(UserApprovalCategory.FORMER_TEACHER) }
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    emoji: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = emoji,
                    fontSize = 56.sp
                )
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            }
        }
    }
}