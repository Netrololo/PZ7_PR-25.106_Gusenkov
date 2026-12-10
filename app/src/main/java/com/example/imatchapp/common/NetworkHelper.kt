package com.example.imatchapp.common

import android.util.Log
import com.example.imatchapp.domain.exceptions.DomainException
import retrofit2.HttpException
import java.io.IOException

/**
 * Краткое описание: Обертка для безопасного выполнения сетевых запросов и логирования.
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
object NetworkHelper {
    /**
     * Выполняет сетевой запрос с логированием начала, результата и возможных исключений.
     *
     * @param apiCall Лямбда-функция с вызовом метода API.
     * @return Объект Result<T> с результатом или исключением.
     */
    suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
        Log.i("NetworkHelper", "[NetworkHelper]: Запрос к API — Начало выполнения")
        return try {
            val response = apiCall()
            Log.d("NetworkHelper", "[NetworkHelper]: Запрос к API — Успешный ответ получен")
            Result.success(response)
        } catch (e: IOException) {
            Log.e("NetworkHelper", "[NetworkHelper]: Ошибка сети — Отсутствует соединение с Интернетом", e)
            Result.failure(DomainException.NetworkException("Отсутствует соединение с сетью Интернет"))
        } catch (e: HttpException) {
            Log.e("NetworkHelper", "[NetworkHelper]: Ошибка сервера — Код HTTP ${e.code()}", e)
            Result.failure(DomainException.ServerException("Ошибка сервера: код ${e.code()}"))
        } catch (e: Exception) {
            Log.e("NetworkHelper", "[NetworkHelper]: Исключение — ${e.localizedMessage}", e)
            Result.failure(DomainException.ServerException(e.localizedMessage ?: "Неизвестная ошибка"))
        }
    }
}
