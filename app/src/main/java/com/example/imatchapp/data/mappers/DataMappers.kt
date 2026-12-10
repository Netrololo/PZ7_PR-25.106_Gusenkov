package com.example.imatchapp.data.mappers

import com.example.imatchapp.data.dto.GameDto
import com.example.imatchapp.data.dto.UserResponseDto
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.UserEntity

/**
 * Описание: Маппер для преобразования сетевых моделей (DTO) в бизнес-модели (Entity) и обратно.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
object DataMappers {
    /**
     * Преобразует сетевой ответ пользователя в доменную сущность.
     * @param dto Сетевая модель [UserResponseDto].
     * @return Бизнес-модель [UserEntity].
     */
    fun mapUserDtoToEntity(dto: UserResponseDto): UserEntity {
        return UserEntity(
            id = dto.user?.id ?: "1",
            email = dto.user?.email ?: "",
            token = dto.access_token
        )
    }

    /**
     * Преобразует доменную сущность игры в DTO для отправки на сервер.
     * @param entity Бизнес-модель [GameEntity].
     * @return Сетевая модель [GameDto].
     */
    fun mapGameEntityToDto(entity:GameEntity): GameDto {
        return GameDto(
            title = entity.title,
            date = entity.date,
            time = entity.time,
            location = entity.location
        )
    }
}
