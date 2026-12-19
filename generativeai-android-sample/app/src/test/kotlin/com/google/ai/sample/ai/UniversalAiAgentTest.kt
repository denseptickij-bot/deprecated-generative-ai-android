package com.google.ai.sample.ai

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalAiAgentTest {

    @Test
    fun ukrainianLocaleProducesUkrainianInstructions() {
        val profile = UniversalAiAgent.detectEnvironment(Locale("uk", "UA"))

        assertEquals(AgentLanguage.UKRAINIAN, profile.language)
        assertTrue(
            UniversalAiAgent.preparePrompt("Перевірте мережу", profile)
                .contains("Відповідайте завжди українською")
        )
    }

    @Test
    fun englishLocaleProducesEnglishInstructions() {
        val profile = UniversalAiAgent.detectEnvironment(Locale.US)

        assertEquals(AgentLanguage.ENGLISH, profile.language)
        assertTrue(
            UniversalAiAgent.preparePrompt("Check the network", profile)
                .contains("You are a universal assistant")
        )
    }

    @Test
    fun timeoutIsExplainedInUkrainian() {
        val profile = UniversalAiAgent.detectEnvironment(Locale("uk"))
        val message = UniversalAiAgent.diagnosticMessage(
            java.net.SocketTimeoutException("timeout"),
            profile,
        )

        assertTrue(message.contains("час очікування"))
    }
}
