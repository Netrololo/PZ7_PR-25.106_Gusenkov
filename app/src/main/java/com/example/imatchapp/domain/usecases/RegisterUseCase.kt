package com.example.imatchapp.domain.usecases

import com.example.imatchapp.domain.entities.UserEntity
import com.example.imatchapp.domain.exceptions.DomainException
import com.example.imatchapp.domain.repository.AppRepository

/**
 * Краткое описание: Сценарий использования для регистрации нового пользователя.
 *
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
class RegisterUseCase(private val repository: AppRepository) {
    /**
     * Проверяет корректность email по паттерну name@domenname.ru и регистрирует пользователя.
     * @param email Почта пользователя.
     * @param password Пароль пользователя.
     * @return Результат регистрации [UserEntity].
     */
    suspend operator fun invoke(name: String, email: String, password: String): Result<UserEntity> {
        if (name.isBlank()) {
            return Result.failure(DomainException.ValidationException("Введите имя"))
        }
        val emailRegex = Regex("^[a-z0-9]+@[a-z0-9]+\\.ru$")
        if (!emailRegex.matches(email)) {
            return Result.failure(
                DomainException.ValidationException("Email должен соответствовать формату name@domenname.ru (только маленькие буквы и цифры)")
            )
        }
        if (password.isBlank()) {
            return Result.failure(DomainException.ValidationException("Введите пароль"))
        }
        return repository.register(name, email, password)
    }

}
