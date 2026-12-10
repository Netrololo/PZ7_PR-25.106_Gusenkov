package com.example.imatchapp.domain.usecases

import com.example.imatchapp.domain.entities.UserEntity
import com.example.imatchapp.domain.exceptions.DomainException
import com.example.imatchapp.domain.repository.AppRepository

/**
 * Краткое описание: Сценарий использования для авторизации пользователя.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
class LoginUseCase(private val repository: AppRepository) {
    /**
     * Запускает процесс авторизации с предварительной проверкой полей.
     * @param email Почта пользователя.
     * @param password Пароль пользователя.
     * @return Результат авторизации [UserEntity].
     */
    suspend operator fun invoke(email: String, password: String): Result<UserEntity> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(DomainException.ValidationException("Заполните все поля"))
        }
        return repository.login(email, password)
    }
}
