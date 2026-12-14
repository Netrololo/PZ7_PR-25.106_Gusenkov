package com.example.imatchapp.common

import android.content.Context
import android.util.Log
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig

/**
 * Краткое описание: Трекер аналитики (Яндекс AppMetrica) для фиксации действий в игре Image.
 * Дата создания: 14-12-2026
 * Автор создания: Гусенков
 */
object AnalyticsHelper {
    private var isInitialized = false

    /**
     * Инициализирует SDK AppMetrica при старте приложения.
     *
     * @param context Контекст приложения.
     */
    fun init(context: Context) {
        try {
            // Используется валидный формат тестового UUID-ключа AppMetrica
            val config = AppMetricaConfig.newConfigBuilder("00000000-0000-0000-0000-000000000000")
                .withLogs()
                .build()
            AppMetrica.activate(context, config)
            isInitialized = true
            Log.i("AnalyticsHelper", "[AnalyticsHelper]: Инициализация AppMetrica — Успешно")
        } catch (e: Exception) {
            Log.e("AnalyticsHelper", "[AnalyticsHelper]: Ошибка инициализации AppMetrica — ${e.message}", e)
        }
    }

    /**
     * Отправляет событие аналитики с набором параметров.
     *
     * @param eventName Название события.
     * @param params Словарь параметров события.
     */
    fun reportGameEvent(eventName: String, params: Map<String, Any> = emptyMap()) {
        Log.i("AnalyticsHelper", "[AnalyticsHelper]: Событие '$eventName' — $params")
        if (isInitialized) {
            try {
                AppMetrica.reportEvent(eventName, params)
            } catch (e: Exception) {
                Log.e("AnalyticsHelper", "[AnalyticsHelper]: Ошибка отправки события — ${e.message}", e)
            }
        }
    }
}
