package com.example.imatchapp.data.dto

/**
 * Краткое описание: Модель сетевого запроса для авторизации и регистрации.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class AuthRequestDto(
    val email: String,
    val password: String
)

/**
 * Краткое описание: Модель сетевого ответа с данными пользователя от Supabase.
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
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class GameDto(
    val title: String,
    val date: String,
    val time: String,
    val location: String = "",
    val category: String = "Image",
    val creator_email: String = "",
    val status: String = "upcoming",
    val image_seed: Int = 1
)

/**
 * Краткое описание: Модель ответа списка игр из таблицы games в Supabase.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
data class CombatResponseDto(
    val id: Long = 0,
    val title: String = "",
    val category: String? = "Image",
    val date: String = "",
    val time: String = "",
    val creator_email: String? = "",
    val opponent_email: String? = null,
    val status: String? = "upcoming",
    val winner_email: String? = null,
    val image_seed: Int? = 1
)

/**
 * Краткое описание: Модель частичного обновления игры (вход соперника или завершение матча).
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
data class UpdateCombatDto(
    val opponent_email: String? = null,
    val status: String? = null,
    val winner_email: String? = null
)
