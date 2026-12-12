package com.example.imatchapp.domain.repository

import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.PlayerStatsEntity
import com.example.imatchapp.domain.entities.UserEntity

/**
 * Краткое описание: Интерфейс репозитория для абстракции работы с данными (Спринт-3 и Спринт-4).
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
interface AppRepository {
    suspend fun login(email: String, password: String): Result<UserEntity>
    suspend fun register(name: String, email: String, password: String): Result<UserEntity>
    suspend fun scheduleGame(game: GameEntity): Result<Unit>

    suspend fun getCombats(): Result<List<CombatEntity>>
    suspend fun joinCombat(combatId: String, opponentEmail: String): Result<Unit>
    suspend fun finishCombat(combatId: String, winnerEmail: String): Result<Unit>
    suspend fun getPlayerStats(userEmail: String): Result<PlayerStatsEntity>

    fun isFirstLaunch(): Boolean
    fun setFirstLaunchDone()
    fun saveUserSession(email: String)
    fun getSavedEmail(): String?
    fun clearSession()
    fun saveAvatarUri(uri: String)
    fun getAvatarUri(): String?
}
