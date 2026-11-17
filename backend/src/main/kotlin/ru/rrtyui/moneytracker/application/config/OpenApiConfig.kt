package ru.rrtyui.moneytracker.application.config

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import io.swagger.v3.oas.models.security.SecurityRequirement
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@SecurityScheme(
    name = OpenApiConfig.SECURITY_SCHEME_NAME,
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    description = "Введите JWT Access Token, полученный после успешной аутентификации через /api/v1/users/login"
)
class OpenApiConfig {

    companion object {
        const val API_TITLE = "MoneyTracker API"
        const val API_VERSION = "1.0.0"
        const val SECURITY_SCHEME_NAME = "Bearer Authentication"
        const val LICENSE_NAME = "MIT License"
        const val LICENSE_URL = "https://opensource.org/licenses/MIT"

        val API_DESCRIPTION = """
            # 🚀 Добро пожаловать в MoneyTracker API
            
            Это RESTful API для сервиса учета личных финансов. Система позволяет эффективно управлять доходами, расходами, категориями и аналитикой.
            
            ## ✨ Основные возможности:
            - **Учет транзакций:** Быстрое добавление доходов и расходов с детализацией
            - **Категоризация:** Гибкая система категорий и подкатегорий (поддержка иерархии)
            - **Аналитика:** Получение статистики по периодам, типам операций и категориям
            - **Безопасность:** JWT-аутентификация с механизмом refresh токенов
            
            ## 🔐 Аутентификация:
            1. **Login** (`POST /api/v1/users/login`) — получите пару токенов (access + refresh)
            2. **Refresh** (`POST /api/v1/users/refresh`) — обновите токены когда access истек
            3. Используйте **Access Token** в заголовке `Authorization: Bearer <token>`
            
            ## 🛠 Технологический стек:
            Kotlin, Spring Boot, PostgreSQL, Exposed ORM, Liquibase, JWT
            
            ---
            *Для авторизации используйте схему **$SECURITY_SCHEME_NAME**. Токен получается через endpoint `/api/v1/users/login`.*
        """.trimIndent()
    }

    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title(API_TITLE)
                    .version(API_VERSION)
                    .description(API_DESCRIPTION)
                    .contact(
                        Contact()
                            .name("Андрей Павленко")
                            .email("ARuPavlenko@sberbank.ru")
                    )
                    .license(
                        License()
                            .name(LICENSE_NAME)
                            .url(LICENSE_URL)
                    )
            )
            .components(Components())
            .addSecurityItem(SecurityRequirement().addList(SECURITY_SCHEME_NAME))
    }
}