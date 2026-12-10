package com.example.imatchapp.domain.repository

import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.UserEntity

/**
 * Краткое описание: Интерфейс репозитория для абстракции работы с данными приложения.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
interface AppRepository {
    suspend fun login(email: String, password: String): Result<UserEntity>
    suspend fun register(name: String, email: String, password: String): Result<UserEntity>
    suspend fun scheduleGame(game: GameEntity): Result<Unit>
    fun isFirstLaunch(): Boolean
    fun setFirstLaunchDone()
    fun saveUserSession(email: String)
    fun getSavedEmail(): String?
    fun clearSession()
}
