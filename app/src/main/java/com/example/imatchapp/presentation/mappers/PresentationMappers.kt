package com.example.imatchapp.presentation.mappers

import com.example.imatchapp.domain.entities.GameEntity

/**
 * Описание: Модель игры, подготовленная для отображения в UI.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
data class GameUiModel(
    val title: String,
    val formattedDateTime: String,
    val location: String
)

/**
 * Описание: Маппер для преобразования доменных сущностей в модели представления (UI).
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
object PresentationMappers {
    /**
     * Преобразует бизнес-модель игры в UI-модель.
     * @param entity Бизнес-модель [GameEntity].
     * @return Модель для экрана [GameUiModel].
     */
    fun mapGameToUi(entity:GameEntity): GameUiModel {
        return GameUiModel(
            title = entity.title,
            formattedDateTime = "${entity.date} в ${entity.time}",
            location = entity.location
        )
    }
}
