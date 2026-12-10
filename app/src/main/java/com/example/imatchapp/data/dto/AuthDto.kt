package com.example.imatchapp.data.dto

/**
 * Краткое описание: Модель сетевого запроса для авторизации и регистрации.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class AuthRequestDto(
    val email: String,
    val password: String
)

/**
 * Краткое описание: Модель сетевого ответа с данными пользователя от Supabase.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class UserResponseDto(
    val access_token: String? = null,
    val user: SupabaseUserDto? = null
)

data class SupabaseUserDto(
    val id: String = "",
    val email: String = ""
)

/**
 * Краткое описание: Модель сетевого запроса для создания игры в таблице games.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class GameDto(
    val title: String,
    val date: String,
    val time: String,
    val location: String = ""
)
