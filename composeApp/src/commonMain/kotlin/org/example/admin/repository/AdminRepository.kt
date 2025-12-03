package org.example.admin.repository

import io.github.jan.supabase.postgrest.from
import org.example.admin.models.Admin
import org.example.admin.supabase.SupabaseClient

class AdminRepository {
    private val client = SupabaseClient.client

    // Admin 로그인
    suspend fun login(email: String, password: String): Admin? {
        return try {
            val result = client.from("admins")
                .select {
                    filter {
                        eq("email", email)
                        eq("password", password)
                    }
                }
                .decodeList<Admin>()

            result.firstOrNull()
        } catch (e: Exception) {
            println("Admin login error: ${e.message}")
            null
        }
    }

    // Admin 정보 조회
    suspend fun getAdminById(adminId: String): Admin? {
        return try {
            client.from("admins")
                .select {
                    filter {
                        eq("id", adminId)
                    }
                }
                .decodeSingle<Admin>()
        } catch (e: Exception) {
            println("Get admin error: ${e.message}")
            null
        }
    }
}