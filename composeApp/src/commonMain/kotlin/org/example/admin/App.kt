package org.example.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.admin.models.*
import org.example.admin.repository.PostRepository
import org.example.admin.screens.*
import androidx.compose.runtime.rememberCoroutineScope
//import org.example.admin.repository.ChatRepository
import org.example.admin.models.PostEntity
import org.example.admin.models.ChatRoomEntity
import org.example.admin.repository.ApplicationRepository
import org.example.admin.repository.AuthRepository
import kotlinx.coroutines.launch
//import org.example.admin.repository.ApplicationRepository
import org.example.admin.models.User
import org.example.admin.screens.AdminProfileScreen
import org.example.admin.screens.UserApprovalListScreen
import org.example.admin.screens.UserDetailScreen
import org.example.admin.screens.UserApprovalCategory
import org.example.admin.screens.PostListScreen
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.CompositionLocalProvider
//import androidx.compose.ui.text.LocalTextStyle
//import org.example.admin.getPlatformFontFamily


enum class MainTab {
    HOME,
    CHAT,
    PROFILE
}

enum class HomeScreen {
    DISTRICT_SELECT,
    SELECT_ACTION,
    CREATE_POST,
    VIEW_POSTS
}

enum class ChatScreen {
    CHAT_LIST,
    CHAT_ROOM
}

enum class AuthScreen {
    LOADING,
    AUTH_SELECT,
    LOGIN,
    SIGNUP
}

@Composable
fun App() {

//    val koreanFont = getKoreanFontFamily()
//    val platformFont = getPlatformFontFamily()
    CompositionLocalProvider(
//        LocalTextStyle provides TextStyle(fontFamily = platformFont)
//        LocalTextStyle provides TextStyle(fontFamily = koreanFont)
    ) {

        var authScreen by remember { mutableStateOf(AuthScreen.LOADING) }
        var isAuthenticated by remember { mutableStateOf(false) }

        var currentTab by remember { mutableStateOf(MainTab.HOME) }
        var currentHomeScreen by remember { mutableStateOf(HomeScreen.DISTRICT_SELECT) }
        var currentChatScreen by remember { mutableStateOf(ChatScreen.CHAT_LIST) }

        var selectedDistrict by remember { mutableStateOf<District?>(null) }
        var selectedChatRoom by remember { mutableStateOf<ChatRoomEntity?>(null) }
        var selectedPost by remember { mutableStateOf<PostEntity?>(null) }

//    val currentUserId = "9d9e8d97-03be-43ab-a404-d4ee4859bfae"  // 임시 유저 ID
        var currentUserId by remember { mutableStateOf("") }
        var userRole by remember { mutableStateOf("STUDENT") }  // 추가!
        val scope = rememberCoroutineScope()
        var currentAdminScreen by remember { mutableStateOf(AdminScreen.CATEGORY_SELECT) }
        var selectedCategory by remember { mutableStateOf<UserApprovalCategory?>(null) }  // 추가!
        var selectedUser by remember { mutableStateOf<User?>(null) }  // 추가!

        if (!isAuthenticated) {
            // 인증 화면
            when (authScreen) {
                AuthScreen.LOADING -> {
                    LoadingScreen(
                        onLoadingComplete = {
                            authScreen = AuthScreen.AUTH_SELECT
                        }
                    )
                }

                AuthScreen.AUTH_SELECT -> {
                    AuthSelectScreen(
                        onLoginClick = {
                            authScreen = AuthScreen.LOGIN
                        },
                        onSignupClick = {
                            authScreen = AuthScreen.SIGNUP
                        }
                    )
                }

                AuthScreen.LOGIN -> {
                    LoginScreen(
//                    onLoginSuccess = { userId ->
////                        currentUserId = userId
////                        isAuthenticated = true
//                        scope.launch {
//                            val authRepo = AuthRepository()
//                            val user = authRepo.getUserById(userId)
//                            if (user != null) {
//                                currentUserId = userId
//                                userRole = user.role
//                                isAuthenticated = true
//                            }
//                        }
//                    },
                        onLoginSuccess = { adminId ->
                            currentUserId = adminId  // 간단하게!
                            isAuthenticated = true
                        },
                        onSignupClick = {
                            authScreen = AuthScreen.SIGNUP
                        },
                        onBackClick = {
                            authScreen = AuthScreen.AUTH_SELECT
                        }
                    )
                }

                AuthScreen.SIGNUP -> {
                    // 빈 화면 또는 "Not available" 표시
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
//                        Text("Signup not available in Admin app")
//                        Text("Test 테스트", fontFamily = FontFamily.Monospace)
                        Text("Test 테스트", fontFamily = FontFamily.Cursive)
                    }
                }
            }
        } else {

            Scaffold(
                bottomBar = {
                    BottomNavigationBar(
                        currentTab = currentTab,
                        onTabSelected = {
                            currentTab = it
                            if (it == MainTab.HOME) {
                                currentHomeScreen = HomeScreen.DISTRICT_SELECT
                            }
                            if (it == MainTab.CHAT) {
                                currentChatScreen = ChatScreen.CHAT_LIST
                            }
                            if (it == MainTab.PROFILE) {
                                currentAdminScreen = AdminScreen.CATEGORY_SELECT
                            }
                        }
                    )
                }
            ) { paddingValues ->
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    when (currentTab) {
                        MainTab.HOME -> {
                            HomeContent(
                                currentScreen = currentHomeScreen,
                                onScreenChange = { currentHomeScreen = it },
                                selectedDistrict = selectedDistrict,
                                onDistrictSelect = { selectedDistrict = it },
                                currentUserId = currentUserId,
                                userRole = userRole,  // 전달!
                            )
                        }

                        MainTab.CHAT -> {
                            // 빈 화면 또는 "Not available" 표시
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("관리자 계정에서는 채팅 기능을 사용할 수 없습니다.(Chat not available in Admin app)")
                            }
                        }

                        MainTab.PROFILE -> {
                            when (currentAdminScreen) {
                                AdminScreen.CATEGORY_SELECT -> {
                                    AdminProfileScreen(
                                        onCategorySelect = { category ->
                                            selectedCategory = category
                                            currentAdminScreen = AdminScreen.USER_LIST
                                        }
                                    )
                                }

                                AdminScreen.USER_LIST -> {
                                    selectedCategory?.let { category ->
                                        UserApprovalListScreen(
                                            category = category,
                                            onUserClick = { user ->
                                                selectedUser = user
                                                currentAdminScreen = AdminScreen.USER_DETAIL
                                            },
                                            onBackClick = {
                                                currentAdminScreen = AdminScreen.CATEGORY_SELECT
                                            }
                                        )
                                    } ?: run {
                                        // null일 때 처리
                                        Box(modifier = Modifier.fillMaxSize())
                                    }
                                }

                                AdminScreen.USER_DETAIL -> {
                                    selectedUser?.let { user ->
                                        UserDetailScreen(
                                            user = user,
                                            onApprove = {
                                                currentAdminScreen = AdminScreen.USER_LIST
                                            },
                                            onReject = {
                                                currentAdminScreen = AdminScreen.USER_LIST
                                            },
                                            onBackClick = {
                                                currentAdminScreen = AdminScreen.USER_LIST
                                            }
                                        )
                                    } ?: run {
                                        // null일 때 처리
                                        Box(modifier = Modifier.fillMaxSize())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun HomeContent(
    currentScreen: HomeScreen,
    onScreenChange: (HomeScreen) -> Unit,
    selectedDistrict: District?,
    onDistrictSelect: (District) -> Unit,
//    onApplyToPost: (PostEntity) -> Unit,
    userRole: String,  // 추가!
    currentUserId: String
) {
    val scope = rememberCoroutineScope()
    when (currentScreen) {
        HomeScreen.DISTRICT_SELECT -> {
            MainScreen(
                onDistrictClick = { district ->
                    onDistrictSelect(district)
                    onScreenChange(HomeScreen.SELECT_ACTION)
                }
            )
        }

        HomeScreen.SELECT_ACTION -> {
            selectedDistrict?.let { district ->
                SelectActionScreen(
                    selectedDistrict = district,
                    userRole = userRole,  // 전달!
                    onCreatePostClick = {
                        onScreenChange(HomeScreen.CREATE_POST)
                    },
                    onViewPostsClick = {
                        onScreenChange(HomeScreen.VIEW_POSTS)
                    },
                    onBackClick = {
                        onScreenChange(HomeScreen.DISTRICT_SELECT)
                    }
                )
            } ?: Box(modifier = Modifier.fillMaxSize())  // 추가!
        }

        HomeScreen.CREATE_POST -> {
            selectedDistrict?.let { district ->
                CreatePostScreen(
                    selectedDistrict = district,
                    currentUserId = currentUserId,  // 전달!
                    onPostCreate = { post ->
                        // suspend 함수라서 여기서 처리!
                        val repo = PostRepository()
                        val result = repo.createPost(post)
                        result != null  // Boolean 반환
                    },
                    onBackClick = {
                        onScreenChange(HomeScreen.SELECT_ACTION)
                    }
                )
            } ?: Box(modifier = Modifier.fillMaxSize())  // 추가!
        }

        HomeScreen.VIEW_POSTS -> {
            selectedDistrict?.let { district ->
                PostListScreen(
                    selectedDistrict = district,
                    currentUserId = currentUserId,
                    onApplyClick = { post ->
                        scope.launch {
                            val appRepo = ApplicationRepository()
                            val application = appRepo.applyToPost(
                                postId = post.id,
                                userId = currentUserId
                            )

                            if (application != null) {
                                if (application.status == "CHATTING") {
                                    // 즉시 채팅 시작 → Chat 탭으로
                                    println("Application successful! Status: CHATTING")
                                    // TODO: Chat 탭 이동 (나중에)
                                } else {
                                    // 대기열 추가됨
                                    println("Added to queue. Position: ${application.queuePosition}")
                                    // TODO: 대기열 안내 메시지
                                }
                            } else {
                                println("Application failed (already applied or queue full)")
                                // TODO: 오류 메시지
                            }
                        }
                    },
                    onBackClick = {
                        onScreenChange(HomeScreen.SELECT_ACTION)
                    }
                )
            } ?: Box(modifier = Modifier.fillMaxSize())  // 추가!
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("홈(Home)") },
            selected = currentTab == MainTab.HOME,
            onClick = { onTabSelected(MainTab.HOME) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6200EE),
                selectedTextColor = Color(0xFF6200EE),
                indicatorColor = Color(0xFF6200EE).copy(alpha = 0.1f)
            )
        )

//        NavigationBarItem(
//            icon = { Icon(Icons.Default.Chat, contentDescription = "채팅(Chat)") },
//            label = { Text("Chat") },
//            selected = currentTab == MainTab.CHAT,
//            onClick = { onTabSelected(MainTab.CHAT) },
//            colors = NavigationBarItemDefaults.colors(
//                selectedIconColor = Color(0xFF6200EE),
//                selectedTextColor = Color(0xFF6200EE),
//                indicatorColor = Color(0xFF6200EE).copy(alpha = 0.1f)
//            )
//        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("유저 승인(Profile)") },
            selected = currentTab == MainTab.PROFILE,
            onClick = { onTabSelected(MainTab.PROFILE) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6200EE),
                selectedTextColor = Color(0xFF6200EE),
                indicatorColor = Color(0xFF6200EE).copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
fun ProfileScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Coming soon...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

fun getCurrentTime(): String {
    return "12:00"  // 임시로 고정값
}

