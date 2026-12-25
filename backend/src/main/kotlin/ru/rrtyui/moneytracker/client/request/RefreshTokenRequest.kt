package ru.rrtyui.moneytracker.client.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

data class RefreshTokenRequest(
    @field:Schema(description = "Refresh токен", example = "eyJhbGciOiJIUzI1NiJ9...")
    @field:NotBlank(message = "{validation.field.refreshToken.blank}")
    val refreshToken: String
)