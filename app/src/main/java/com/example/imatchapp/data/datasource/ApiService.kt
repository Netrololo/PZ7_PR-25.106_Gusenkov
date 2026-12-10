package com.example.imatchapp.data.datasource

import com.example.imatchapp.data.dto.AuthRequestDto
import com.example.imatchapp.data.dto.GameDto
import com.example.imatchapp.data.dto.UserResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Краткое описание: Интерфейс Retrofit для взаимодействия с REST API Supabase.
 *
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
}
