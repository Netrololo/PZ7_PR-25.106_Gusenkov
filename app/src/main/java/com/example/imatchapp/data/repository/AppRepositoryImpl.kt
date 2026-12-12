package com.example.imatchapp.data.repository

import android.content.Context
import android.util.Log
import com.example.imatchapp.common.NetworkHelper
import com.example.imatchapp.data.datasource.ApiService
import com.example.imatchapp.data.dto.AuthRequestDto
import com.example.imatchapp.data.dto.UpdateCombatDto
import com.example.imatchapp.data.mappers.DataMappers
import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.PlayerStatsEntity
import com.example.imatchapp.domain.entities.UserEntity
import com.example.imatchapp.domain.repository.AppRepository

/**
 * Краткое описание: Реализация репозитория для работы с Supabase REST API и SharedPreferences.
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
            val email = getSavedEmail() ?: "gamer@imatch.ru"
            val gameDto = DataMappers.mapGameEntityToDto(game.copy(creatorEmail = email))
            apiService.scheduleGame(gameDto)
            Log.d("AppRepository", "[AppRepository]: Создание игры — Успешно сохранено в БД")
        }
    }
    override suspend fun getCombats(): Result<List<CombatEntity>> {
        Log.i("AppRepository", "[AppRepository]: Список игр — Запрос всех матчей из БД")
        return NetworkHelper.safeApiCall {
            val list = apiService.getCombats().map { DataMappers.mapCombatDtoToEntity(it) }
            Log.d("AppRepository", "[AppRepository]: Список игр — Загружено ${list.size} записей")
            list
        }
    }

    override suspend fun joinCombat(combatId: String, opponentEmail: String): Result<Unit> {
        Log.i("AppRepository", "[AppRepository]: Вход в игру — Игрок $opponentEmail входит в матч #$combatId")
        return NetworkHelper.safeApiCall {
            apiService.updateCombat(
                idFilter = "eq.$combatId",
                body = UpdateCombatDto(opponent_email = opponentEmail)
            )
            Log.d("AppRepository", "[AppRepository]: Вход в игру — Соперник добавлен в матч #$combatId")
        }
    }

    override suspend fun finishCombat(combatId: String, winnerEmail: String): Result<Unit> {
        Log.i("AppRepository", "[AppRepository]: Завершение игры — Победитель $winnerEmail в матче #$combatId")
        return NetworkHelper.safeApiCall {
            apiService.updateCombat(
                idFilter = "eq.$combatId",
                body = UpdateCombatDto(status = "finished", winner_email = winnerEmail)
            )
            Log.d("AppRepository", "[AppRepository]: Завершение игры — Результат матча #$combatId сохранен")
        }
    }

    override suspend fun getPlayerStats(userEmail: String): Result<PlayerStatsEntity> {
        Log.i("AppRepository", "[AppRepository]: Статистика — Расчёт показателей для $userEmail")
        return NetworkHelper.safeApiCall {
            val allGames = apiService.getCombats().map { DataMappers.mapCombatDtoToEntity(it) }
            val wonImage = allGames.count { it.winnerEmail == userEmail && it.category.equals("Image", ignoreCase = true) }
            val wonCircle = allGames.count { it.winnerEmail == userEmail && it.category.equals("Circle", ignoreCase = true) }
            val scheduled = allGames.count { it.creatorEmail == userEmail }
            val earnings = (wonImage + wonCircle) * 50
            PlayerStatsEntity(
                weeklyEarnings = earnings,
                wonCircleGames = wonCircle,
                wonImageGames = wonImage,
                scheduledThisWeek = scheduled
            )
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

    override fun saveAvatarUri(uri: String) {
        prefs.edit().putString("saved_avatar_uri", uri).apply()
    }

    override fun getAvatarUri(): String? = prefs.getString("saved_avatar_uri", null)
}
