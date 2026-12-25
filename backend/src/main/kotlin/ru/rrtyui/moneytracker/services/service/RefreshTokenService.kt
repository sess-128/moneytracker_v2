package ru.rrtyui.moneytracker.services.service

import java.util.UUID
import ru.rrtyui.moneytracker.application.jwt.data.TokenValidationResult

interface RefreshTokenService {
    fun generateRefreshToken(
        userId: UUID,
        username: String,
        role: String
    ): String

    fun validateAndExtract(
        token: String
    ): TokenValidationResult
}