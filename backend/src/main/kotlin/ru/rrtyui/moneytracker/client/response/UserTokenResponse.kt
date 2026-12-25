package ru.rrtyui.moneytracker.client.response

import io.swagger.v3.oas.annotations.media.Schema

data class UserTokenResponse(
    @field:Schema(description = "JWT токен доступа (Access Token)", example = "eyJhbGciOiJIUzI1NiJ9...")
    val accessToken: String,

    @field:Schema(description = "JWT токен обновления (Refresh Token)", example = "eyJhbGciOiJIUzI1NiJ9...")
    val refreshToken: String,

    @field:Schema(description = "Тип токена", example = "Bearer")
    val tokenType: String = "Bearer",

    @field:Schema(description = "Время жизни access токена в миллисекундах", example = "900000")
    val expiresIn: Long
)
