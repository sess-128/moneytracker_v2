package ru.rrtyui.moneytracker.services.service.impl

import java.util.Date
import java.util.UUID
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.rrtyui.moneytracker.application.jwt.JwtTokenService
import ru.rrtyui.moneytracker.application.jwt.data.TokenValidationResult
import ru.rrtyui.moneytracker.services.service.RefreshTokenService

@Service
class RefreshTokenServiceImpl(
    private val jwtTokenService: JwtTokenService,
    @Value("\${jwt.refreshTokenExpiration}") private val refreshTokenExpiration: Long
): RefreshTokenService {

    companion object {
        private const val TOKEN_TYPE_REFRESH = "refresh"
    }

    override fun generateRefreshToken(userId: UUID, username: String, role: String): String {
        return jwtTokenService.generateToken(
            subject = userId.toString(),
            expiration = Date(System.currentTimeMillis() + refreshTokenExpiration),
            additionalClaims = mapOf(
                "username" to username,
                "role" to role,
                "type" to TOKEN_TYPE_REFRESH
            )
        )
    }

    override fun validateAndExtract(token: String): TokenValidationResult {
        val claims = jwtTokenService.extractClaims(token)

        if (claims.type != TOKEN_TYPE_REFRESH) {
            return TokenValidationResult.Invalid("Invalid token type")
        }

        return TokenValidationResult.Valid(claims)
    }

    fun isValid(token: String): Boolean {
        return try {
            val claims = jwtTokenService.extractClaims(token)
            claims.type == TOKEN_TYPE_REFRESH
        } catch (e: Exception) {
            false
        }
    }
}