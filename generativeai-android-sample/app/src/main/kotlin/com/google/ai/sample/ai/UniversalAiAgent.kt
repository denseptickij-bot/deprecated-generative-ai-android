/*
 * Copyright 2026
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */

package com.google.ai.sample.ai

import java.util.Locale

enum class AgentLanguage(val localeTag: String, val displayName: String) {
    UKRAINIAN("uk", "Українська"),
    ENGLISH("en", "English"),
}

data class EnvironmentProfile(
    val language: AgentLanguage,
    val localeTag: String,
)

object UniversalAiAgent {
    fun detectEnvironment(locale: Locale = Locale.getDefault()): EnvironmentProfile {
        val language = if (locale.language.equals("uk", ignoreCase = true)) {
            AgentLanguage.UKRAINIAN
        } else {
            AgentLanguage.ENGLISH
        }
        return EnvironmentProfile(language, locale.toLanguageTag())
    }

    fun preparePrompt(
        prompt: String,
        profile: EnvironmentProfile = detectEnvironment(),
    ): String = when (profile.language) {
        AgentLanguage.UKRAINIAN ->
            """
            Ти — універсальний помічник з налаштування мереж, програмного середовища та налагодження інтеграцій.
            Відповідайте завжди українською, крім технічних кодових ідентифікаторів.
            Визначай проблеми точно, пропонуй практичні кроки та обирай найшвидше безпечне рішення.
            Не видавай невірні факти за перевірені; зазначай невизначеність.

            Запит користувача:
            $prompt
            """.trimIndent()

        AgentLanguage.ENGLISH ->
            """
            You are a universal assistant for networking, environment setup, and integration debugging.
            Resolve problems precisely, prefer practical steps, and choose the fastest safe solution.
            Do not present uncertain facts as verified.

            User request:
            $prompt
            """.trimIndent()
    }

    fun diagnosticMessage(error: Throwable, profile: EnvironmentProfile = detectEnvironment()):
        String = when (profile.language) {
            AgentLanguage.UKRAINIAN -> when (error) {
                is OfflineAiUnavailableException ->
                    "Локальний асистент недоступний (${error.availability}). Перевірте мережу або виберіть хмарний режим."
                is java.net.UnknownHostException ->
                    "Проблема з мережевим іменем або DNS. Перевірте підключення та повторіть спробу."
                is java.net.SocketTimeoutException ->
                    "Перевищено час очікування відповіді. Перевірте стабільність мережі."
                else ->
                    "Не вдалося завершити запит. Перевірте API-ключ, доступ до мережі та налаштування середовища."
            }

            AgentLanguage.ENGLISH -> when (error) {
                is OfflineAiUnavailableException ->
                    "The local assistant is unavailable (${error.availability}). Check connectivity or select cloud mode."
                is java.net.UnknownHostException ->
                    "A network host or DNS problem occurred. Check connectivity and retry."
                is java.net.SocketTimeoutException ->
                    "The response timed out. Check network stability."
                else ->
                    "The request could not be completed. Check the API key, network access, and environment settings."
            }
        }
}
