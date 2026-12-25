package ru.rrtyui.moneytracker.application.security.service.impl

import java.util.Date
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service
import ru.rrtyui.moneytracker.application.jwt.JwtTokenService
import ru.rrtyui.moneytracker.application.jwt.data.TokenValidationResult
import ru.rrtyui.moneytracker.application.security.data.UserPrincipal
import ru.rrtyui.moneytracker.application.security.service.AuthenticationService
import ru.rrtyui.moneytracker.client.request.UserLoginRequest
import ru.rrtyui.moneytracker.client.response.UserTokenResponse
import ru.rrtyui.moneytracker.services.service.RefreshTokenService

@Service
class AuthenticationServiceImpl(
    private val authManager: AuthenticationManager,
    private val jwtTokenService: JwtTokenService,
    private val refreshTokenService: RefreshTokenService,
    @param:Value("\${jwt.accessTokenExpiration}") private val accessTokenExpiration: Long,
) : AuthenticationService {

    companion object {
        private const val TOKEN_TYPE_ACCESS = "access"
    }

    override fun authentication(requestDto: UserLoginRequest): UserTokenResponse {
        val authenticate = authManager.authenticate(
            UsernamePasswordAuthenticationToken(
                requestDto.username,
                requestDto.password
            )
        )

        val principal = authenticate.principal as UserPrincipal

        val accessToken = createAccessToken(principal)
        val refreshToken = refreshTokenService.generateRefreshToken(
            userId = principal.id,
            username = principal.username,
            role = principal.role.name
        )

        return UserTokenResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = "Bearer",
            expiresIn = accessTokenExpiration
        )
    }

    fun refreshTokens(refreshToken: String): UserTokenResponse {
        val validationResult = refreshTokenService.validateAndExtract(refreshToken)

        // Проверяем, что токен валидный
        if (validationResult is TokenValidationResult.Invalid) {
            throw IllegalArgumentException("Invalid refresh token: ${validationResult.reason}")
        }

        // Извлекаем claims из валидного результата
        val claims = (validationResult as TokenValidationResult.Valid).claims

        val principal = UserPrincipal(
            id = claims.userId,
            username = claims.username,
            role = claims.role
        )

        val newAccessToken = createAccessToken(principal)
        val newRefreshToken = refreshTokenService.generateRefreshToken(
            userId = principal.id,
            username = principal.username,
            role = principal.role.name
        )

        return UserTokenResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken,
            tokenType = "Bearer",
            expiresIn = accessTokenExpiration
        )
    }

    private fun createAccessToken(user: UserPrincipal): String =
        jwtTokenService.generateToken(
            subject = user.id.toString(),
            expiration = Date(System.currentTimeMillis() + accessTokenExpiration),
            additionalClaims = mapOf(
                "username" to user.username,
                "role" to user.role.name,
                "type" to TOKEN_TYPE_ACCESS
            )
        )
}