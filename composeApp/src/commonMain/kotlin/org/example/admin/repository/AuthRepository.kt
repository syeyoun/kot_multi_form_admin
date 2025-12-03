package org.example.admin.repository

import io.github.jan.supabase.postgrest.from
import org.example.admin.models.User
import org.example.admin.supabase.SupabaseClient

class AuthRepository {
    private val client = SupabaseClient.client

    // 회원가입
    suspend fun signUp(
        email: String,
        password: String,
        nickname: String,
        role: String  // 추가!
    ): User? {
        return try {
            // 이메일 중복 체크
            val existing = client.from("users")
                .select {
                    filter {
                        eq("email", email)
                    }
                }
                .decodeList<User>()

            if (existing.isNotEmpty()) {
                println("Email already exists")
                return null
            }

            // 유저 생성
            client.from("users")
                .insert(
                    User(
                        email = email,
                        password = password,  // 실제로는 해싱 필요!
                        nickname = nickname,
                        role = role
                    )
                ) {
                    select()
                }
                .decodeSingle<User>()
        } catch (e: Exception) {
            println("Signup error: ${e.message}")
            null
        }
    }

    // 로그인
    suspend fun login(email: String, password: String): User? {
        return try {
            val users = client.from("users")
                .select {
                    filter {
                        eq("email", email)
                        eq("password", password)
                    }
                }
                .decodeList<User>()

            users.firstOrNull()
        } catch (e: Exception) {
            println("Login error: ${e.message}")
            null
        }
    }

    suspend fun getUserById(userId: String): User? {
        return try {
            SupabaseClient.client.from("users")
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<User>()
        } catch (e: Exception) {
            println("Get user error: ${e.message}")
            null
        }
    }

    suspend fun getPendingUsers(role: String? = null): List<User> {
        return try {
            val query = client.from("users").select {
                filter {
                    eq("approved", false)
                    if (role != null) {
                        eq("role", role)
                    }
                }
            }
            query.decodeList<User>()
        } catch (e: Exception) {
            println("Error fetching pending users: ${e.message}")
            emptyList()
        }
    }

    // 유저 승인
    suspend fun approveUser(userId: String): Boolean {
        return try {
            client.from("users")
                .update({
                    set("approved", true)
                }) {
                    filter {
                        eq("id", userId)
                    }
                }
            println("User approved: $userId")
            true
        } catch (e: Exception) {
            println("Error approving user: ${e.message}")
            false
        }
    }

    // 유저 거절 (삭제)
    suspend fun rejectUser(userId: String): Boolean {
        return try {
            client.from("users")
                .delete {
                    filter {
                        eq("id", userId)
                    }
                }
            println("User rejected: $userId")
            true
        } catch (e: Exception) {
            println("Error rejecting user: ${e.message}")
            false
        }
    }
}

