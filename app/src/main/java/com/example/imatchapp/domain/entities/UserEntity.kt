package com.example.imatchapp.domain.entities

/**
 * Краткое описание: Чистая бизнес-модель пользователя системы.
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
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class GameEntity(
    val id: String = "",
    val title: String,
    val date: String,
    val time: String,
    val location: String = "",
    val category: String = "Image",
    val creatorEmail: String = "",
    val imageSeed: Int = 1
)

/**
 * Краткое описание: Расширенная модель игры для экранов Discover Combats и Combat Information.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
data class CombatEntity(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val time: String,
    val creatorEmail: String,
    val opponentEmail: String? = null,
    val status: String = "upcoming",
    val winnerEmail: String? = null,
    val imageSeed: Int = 1
)

/**
 * Краткое описание: Модель статистики игрока для экрана Statistics.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
data class PlayerStatsEntity(
    val weeklyEarnings: Int,
    val wonCircleGames: Int,
    val wonImageGames: Int,
    val scheduledThisWeek: Int
)
