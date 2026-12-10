package com.example.imatchapp.domain.entities

/**
 * Краткое описание: Чистая бизнес-модель пользователя системы.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class UserEntity(
    val id: String,
    val email: String,
    val token: String? = null
)

/**
 * Краткое описание: Чистая бизнес-модель запланированной игры.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class GameEntity(
    val id: String = "",
    val title: String,
    val date: String,
    val time: String,
    val location: String
)
