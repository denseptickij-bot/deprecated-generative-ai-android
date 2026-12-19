/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.sample.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class HybridAiClientTest {

    private class FakeOfflineProvider(
        private val availability: OfflineAvailability = OfflineAvailability.AVAILABLE,
        private val result: Result<String> = Result.success("offline"),
    ) : OfflineAiProvider {
        override suspend fun availability(): OfflineAvailability = availability

        override suspend fun generate(request: AiRequest): String =
            result.getOrThrow()

        override fun generateStream(request: AiRequest): Flow<String> =
            if (result.isSuccess) {
                flowOf(result.getOrThrow())
            } else {
                flow {
                    emit(result.getOrThrow())
                }
            }

        override suspend fun chat(messages: List<AiMessage>): String =
            result.getOrThrow()
    }

    private class FakeCloudProvider(
        private val result: Result<String> = Result.success("cloud"),
    ) : CloudAiProvider {
        override suspend fun generate(request: AiRequest): String =
            result.getOrThrow()

        override fun generateStream(request: AiRequest): Flow<String> =
            if (result.isSuccess) flowOf(result.getOrThrow()) else flowOf()

        override suspend fun chat(messages: List<AiMessage>): String =
            result.getOrThrow()
    }

    @Test
    fun cloudOnlyUsesCloudEvenWhenOfflineIsUnavailable() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(availability = OfflineAvailability.UNAVAILABLE),
            FakeCloudProvider(),
            AiMode.CLOUD_ONLY,
        )

        assertEquals("cloud", client.generate(AiRequest("hello")))
    }

    @Test
    fun offlineFirstReturnsOfflineText() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(),
            FakeCloudProvider(),
            AiMode.OFFLINE_FIRST,
        )

        assertEquals("offline", client.generate(AiRequest("hello")))
    }

    @Test
    fun offlineFirstFallsBackToCloud() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(
                result = Result.failure(IllegalStateException("offline failure"))
            ),
            FakeCloudProvider(),
            AiMode.OFFLINE_FIRST,
        )

        assertEquals("cloud", client.generate(AiRequest("hello")))
    }

    @Test
    fun offlineOnlyReturnsOfflineChat() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(),
            FakeCloudProvider(),
            AiMode.OFFLINE_ONLY,
        )

        assertEquals(
            "offline",
            client.chat(listOf(AiMessage(AiRole.USER, "hello")))
        )
    }

    @Test
    fun offlineOnlyReportsUnavailableProviderInsteadOfUsingCloud() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(availability = OfflineAvailability.UNAVAILABLE),
            FakeCloudProvider(),
            AiMode.OFFLINE_ONLY,
        )

        try {
            client.generate(AiRequest("hello"))
            throw AssertionError("Expected offline-unavailable failure")
        } catch (error: OfflineAiUnavailableException) {
            assertEquals(OfflineAvailability.UNAVAILABLE, error.availability)
        }
    }

    @Test
    fun cloudFirstFallsBackToOffline() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(),
            FakeCloudProvider(Result.failure(IllegalStateException("cloud failure"))),
            AiMode.CLOUD_FIRST,
        )

        assertEquals("offline", client.generate(AiRequest("hello")))
    }

    @Test
    fun streamingOfflineFailureCanFallBackToCloud() = runBlocking {
        val client = HybridAiClient(
            FakeOfflineProvider(
                result = Result.failure(IllegalStateException("offline failure"))
            ),
            FakeCloudProvider(),
            AiMode.OFFLINE_FIRST,
        )

        assertEquals(listOf("cloud"), client.generateStream(AiRequest("hello")).toList())
    }
}
