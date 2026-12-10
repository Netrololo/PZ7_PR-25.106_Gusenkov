package com.example.imatchapp.domain.exceptions

/**
 * Описание: Базовый класс для обработки бизнес-ошибок приложения.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
sealed class DomainException(message: String) : Exception(message) {
    class NetworkException(message: String = "Отсутствует соединение с сетью Интернет") : DomainException(message)
    class ValidationException(message: String) : DomainException(message)
    class ServerException(message: String = "Ошибка сервера") : DomainException(message)
}
