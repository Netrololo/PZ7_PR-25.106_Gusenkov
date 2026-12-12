package com.example.imatchapp.data.datasource

import com.example.imatchapp.data.dto.*
import retrofit2.http.*

/**
 * Краткое описание: Интерфейс Retrofit для взаимодействия с REST API Supabase (Спринт-3 и Спринт-4).
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
interface ApiService {
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(@Body body: AuthRequestDto): UserResponseDto

    @POST("auth/v1/signup")
    suspend fun register(@Body body: AuthRequestDto): UserResponseDto

    @POST("rest/v1/games")
    suspend fun scheduleGame(@Body body: GameDto)

    @GET("rest/v1/games?select=*&order=id.desc")
    suspend fun getCombats(): List<CombatResponseDto>

    @PATCH("rest/v1/games")
    suspend fun updateCombat(
        @Query("id") idFilter: String,
        @Body body: UpdateCombatDto
    )
}
