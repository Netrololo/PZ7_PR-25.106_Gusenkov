package com.example.imatchapp.data.repository

import android.content.Context
import android.util.Log
import com.example.imatchapp.common.NetworkHelper
import com.example.imatchapp.data.datasource.ApiService
import com.example.imatchapp.data.dto.AuthRequestDto
import com.example.imatchapp.data.mappers.DataMappers
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.UserEntity
import com.example.imatchapp.domain.repository.AppRepository

/**
 * Краткое описание: Реализация репозитория для работы с API и SharedPreferences.
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
class AppRepositoryImpl(
    private val apiService: ApiService,
    context: Context
) : AppRepository {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    override suspend fun login(email: String, password: String): Result<UserEntity> {
        Log.i("AppRepository", "[AppRepository]: Авторизация — Отправка запроса для $email")
        return NetworkHelper.safeApiCall {
            val responseDto = apiService.login(AuthRequestDto(email = email, password = password))
            val entity = DataMappers.mapUserDtoToEntity(responseDto)
            saveUserSession(email)
            Log.d("AppRepository", "[AppRepository]: Авторизация — Сессия сохранена для $email")
            entity
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<UserEntity> {
        Log.i("AppRepository", "[AppRepository]: Регистрация — Отправка запроса для $email")
        return NetworkHelper.safeApiCall {
            val responseDto = apiService.register(AuthRequestDto(email = email, password = password))
            val entity = DataMappers.mapUserDtoToEntity(responseDto)
            saveUserSession(email)
            Log.d("AppRepository", "[AppRepository]: Регистрация — Сессия сохранена для $email")
            entity
        }
    }

    override suspend fun scheduleGame(game: GameEntity): Result<Unit> {
        Log.i("AppRepository", "[AppRepository]: Создание игры — Отправка '${game.title}'")
        return NetworkHelper.safeApiCall {
            val gameDto = DataMappers.mapGameEntityToDto(game)
            apiService.scheduleGame(gameDto)
            Log.d("AppRepository", "[AppRepository]: Создание игры — Успешно сохранено в БД")
        }
    }

    override fun isFirstLaunch(): Boolean = prefs.getBoolean("is_first_launch", true)

    override fun setFirstLaunchDone() {
        prefs.edit().putBoolean("is_first_launch", false).apply()
    }

    override fun saveUserSession(email: String) {
        prefs.edit().putString("saved_user_email", email).apply()
    }

    override fun getSavedEmail(): String? = prefs.getString("saved_user_email", null)

    override fun clearSession() {
        Log.i("AppRepository", "[AppRepository]: Выход — Очистка пользовательской сессии")
        prefs.edit().remove("saved_user_email").apply()
    }
}
