package org.example.admin.repository

import io.github.jan.supabase.postgrest.from
import org.example.admin.models.PostEntity
import org.example.admin.supabase.SupabaseClient

class PostRepository {
    private val client = SupabaseClient.client

    // 게시글 작성
    suspend fun createPost(post: PostEntity): PostEntity? {
        return try {
            client.from("posts")
                .insert(post) {
                    select()
                }
                .decodeSingle<PostEntity>()
        } catch (e: Exception) {
            println("Error creating post: ${e.message}")
            null
        }
    }

    // 특정 구의 게시글 조회
    suspend fun getPostsByDistrict(districtId: Int): List<PostEntity> {
        return try {
            client.from("posts")
                .select {
                    filter {
                        eq("district_id", districtId)
                    }
//                    order("created_at", ascending = false)
                }
                .decodeList<PostEntity>()
        } catch (e: Exception) {
            println("Error fetching posts: ${e.message}")
            emptyList()
        }
    }

    // 모든 게시글 조회
    suspend fun getAllPosts(): List<PostEntity> {
        return try {
            client.from("posts")
                .select {
//                    order("created_at", ascending = false)
                }
                .decodeList<PostEntity>()
        } catch (e: Exception) {
            println("Error fetching all posts: ${e.message}")
            emptyList()
        }
    }

    // 특정 유저의 게시글 조회
    suspend fun getPostsByUserId(userId: String): List<PostEntity> {
        return try {
            client.from("posts")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<PostEntity>()
        } catch (e: Exception) {
            println("Error fetching user posts: ${e.message}")
            emptyList()
        }
    }

    // 포스트 ID로 조회
    suspend fun getPostById(postId: Long): PostEntity? {
        return try {
            client.from("posts")
                .select {
                    filter {
                        eq("id", postId)
                    }
                }
                .decodeSingle<PostEntity>()
        } catch (e: Exception) {
            println("Error fetching post by id: ${e.message}")
            null
        }
    }
}