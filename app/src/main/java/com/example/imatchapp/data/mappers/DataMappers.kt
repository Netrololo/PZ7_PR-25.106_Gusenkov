package com.example.imatchapp.data.mappers

import com.example.imatchapp.data.dto.CombatResponseDto
import com.example.imatchapp.data.dto.GameDto
import com.example.imatchapp.data.dto.UserResponseDto
import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.UserEntity

/**
 * Краткое описание: Маппер для преобразования сетевых моделей (DTO) в бизнес-модели (Entity).
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
object DataMappers {
    fun mapUserDtoToEntity(dto: UserResponseDto): UserEntity {
        return UserEntity(
            id = dto.user?.id ?: "1",
            email = dto.user?.email ?: "",
            token = dto.access_token
        )
    }

    fun mapGameEntityToDto(entity:GameEntity): GameDto {
        return GameDto(
            title = entity.title,
            date = entity.date,
            time = entity.time,
            location = entity.location,
            category = entity.category,
            creator_email = entity.creatorEmail,
            status = "upcoming",
            image_seed = entity.imageSeed
        )
    }

    fun mapCombatDtoToEntity(dto: CombatResponseDto): CombatEntity {
        return CombatEntity(
            id = dto.id.toString(),
            title = dto.title,
            category = dto.category?.replace("'", "") ?: "Image",
            date = dto.date,
            time = dto.time,
            creatorEmail = dto.creator_email ?: "gamer@imatch.ru",
            opponentEmail = dto.opponent_email,
            status = dto.status?.replace("'", "") ?: "upcoming",
            winnerEmail = dto.winner_email,
            imageSeed = dto.image_seed ?: 1
        )
    }
}
