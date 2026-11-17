package ru.rrtyui.moneytracker.application.jwt.data

sealed class TokenValidationResult {
    data class Valid(val claims: JwtClaimsData) : TokenValidationResult()
    data class Invalid(val reason: String) : TokenValidationResult()
}