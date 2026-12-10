package com.example.imatchapp.domain.usecases

import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.exceptions.DomainException
import com.example.imatchapp.domain.repository.AppRepository

/**
 * Краткое описание: Сценарий использования для создания и публикации новой игры.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
class ScheduleGameUseCase(private val repository: AppRepository) {
    /**
     * Проверяет заполнение данных игры и отправляет её на сервер.
     * @param game Бизнес-модель создаваемой игры [GameEntity].
     * @return Результат сохранения.
     */
    suspend operator fun invoke(game: GameEntity): Result<Unit> {
        if (game.title.isBlank() || game.date.isBlank() || game.time.isBlank()) {
            return Result.failure(DomainException.ValidationException("Заполните обязательные поля игры"))
        }
        return repository.scheduleGame(game)
    }
}
