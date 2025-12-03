package org.example.admin.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class District(
    val id: Int,
    val name: String
)

data class Subject(
    val id: Int,
    val name: String
)

val seoulDistricts = listOf(
    District(1, "Gangnam-gu"),
    District(2, "Gangdong-gu"),
    District(3, "Gangbuk-gu"),
    District(4, "Gangseo-gu"),
    District(5, "Gwanak-gu"),
    District(6, "Gwangjin-gu"),
    District(7, "Guro-gu"),
    District(8, "Geumcheon-gu"),
    District(9, "Nowon-gu"),
    District(10, "Dobong-gu"),
    District(11, "Dongdaemun-gu"),
    District(12, "Dongjak-gu"),
    District(13, "Mapo-gu"),
    District(14, "Seodaemun-gu"),
    District(15, "Seocho-gu"),
    District(16, "Seongdong-gu"),
    District(17, "Seongbuk-gu"),
    District(18, "Songpa-gu"),
    District(19, "Yangcheon-gu"),
    District(20, "Yeongdeungpo-gu"),
    District(21, "Yongsan-gu"),
    District(22, "Eunpyeong-gu"),
    District(23, "Jongno-gu"),
    District(24, "Jung-gu"),
    District(25, "Jungnang-gu")
)

val subjects = listOf(
    Subject(1, "Korean"),
    Subject(2, "English"),
    Subject(3, "Mathematics"),
    Subject(4, "Social Studies"),
    Subject(5, "Science")
)

data class Post(
    val id: Int,
    val district: District,
    val subject: Subject,
    val startDate: String,
    val endDate: String,
    val title: String,
    val content: String
)

data class ChatRoom(
    val id: Int,
    val post: Post,
    val lastMessage: String = "",
    val timestamp: String = ""
)

data class ChatMessage(
    val id: Int,
    val message: String,
    val isMine: Boolean,
    val timestamp: String
)

@Serializable
data class User(
    val id: String = "",
    val email: String,
    val password: String = "",
    val nickname: String,
    val role: String = "STUDENT",
    val approved: Boolean = false,  // 추가!
    @SerialName("is_admin")
    val isAdmin: Boolean = false,   // 추가!
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class PostEntity(
    val id: Long = 0,
    @SerialName("user_id")
    val userId: String,
    @SerialName("district_id")
    val districtId: Int,
    @SerialName("subject_id")
    val subjectId: Int,
    val title: String,
    val content: String,
    @SerialName("start_date")
    val startDate: String,
    @SerialName("end_date")
    val endDate: String,
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class ChatRoomEntity(
    val id: Long = 0,
    @SerialName("post_id")
    val postId: Long,
    @SerialName("creator_id")
    val creatorId: String,
    @SerialName("applicant_id")
    val applicantId: String,
    @SerialName("creator_custom_name")
    val creatorCustomName: String? = null,  // Creator용
    @SerialName("applicant_custom_name")
    val applicantCustomName: String? = null,  // Applicant용
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class MessageEntity(
    val id: Long = 0,
    @SerialName("chat_room_id")
    val chatRoomId: Long,
    @SerialName("sender_id")
    val senderId: String,
    val message: String,
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class ApplicationEntity(
    val id: Long = 0,
    @SerialName("post_id")
    val postId: Long,
    @SerialName("user_id")
    val userId: String,
    val status: String = "WAITING",  // CHATTING, WAITING, COMPLETED
    @SerialName("queue_position")
    val queuePosition: Int,
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class Admin(
    val id: String = "",
    val email: String,
    val password: String = "",
    val nickname: String,
    @SerialName("created_at")
    val createdAt: String = ""
)

enum class AdminScreen {
    CATEGORY_SELECT,
    USER_LIST,
    USER_DETAIL
}