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

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class HybridAiClient(
    private val offline: OfflineAiProvider,
    private val cloud: CloudAiProvider,
    private val mode: AiMode = AiMode.OFFLINE_FIRST,
) : AiClient {

    override suspend fun generate(request: AiRequest): String =
        when (mode) {
            AiMode.OFFLINE_ONLY -> generateOfflineOnly(request)
            AiMode.CLOUD_ONLY -> cloud.generate(request)
            AiMode.OFFLINE_FIRST -> generateOfflineThenCloud(request)
            AiMode.CLOUD_FIRST -> generateCloudThenOffline(request)
        }

    override fun generateStream(request: AiRequest): Flow<String> =
        when (mode) {
            AiMode.OFFLINE_ONLY -> if (request.images.isEmpty()) {
                offlineOnlyStream(request)
            } else {
                flow {
                    throw OfflineAiUnavailableException(OfflineAvailability.UNSUPPORTED)
                }
            }
            AiMode.CLOUD_ONLY -> cloud.generateStream(request)
            AiMode.OFFLINE_FIRST -> if (request.images.isEmpty()) {
                tryStream(request)
            } else {
                cloud.generateStream(request)
            }
            AiMode.CLOUD_FIRST -> tryCloudStream(request)
        }

    override suspend fun chat(messages: List<AiMessage>): String =
        when (mode) {
            AiMode.OFFLINE_ONLY -> generateOfflineOnlyChat(messages)
            AiMode.CLOUD_ONLY -> cloud.chat(messages)
            AiMode.OFFLINE_FIRST -> try {
                ensureOfflineAvailable()
                offline.chat(messages)
            } catch (offlineError: Exception) {
                if (offlineError is CancellationException) throw offlineError
                cloud.chat(messages)
            }
            AiMode.CLOUD_FIRST -> try {
                cloud.chat(messages)
            } catch (cloudError: Exception) {
                if (cloudError is CancellationException) throw cloudError
                try {
                    ensureOfflineAvailable()
                    offline.chat(messages)
                } catch (offlineError: Exception) {
                    if (offlineError is CancellationException) throw offlineError
                    throw cloudError
                }
            }
        }

    private suspend fun generateOfflineOnly(request: AiRequest): String {
        if (request.images.isNotEmpty()) {
            throw OfflineAiUnavailableException(OfflineAvailability.UNSUPPORTED)
        }
        ensureOfflineAvailable()
        return offline.generate(request)
    }

    private suspend fun generateOfflineOnlyChat(messages: List<AiMessage>): String {
        ensureOfflineAvailable()
        return offline.chat(messages)
    }

    private suspend fun generateOfflineThenCloud(request: AiRequest): String {
        if (request.images.isNotEmpty()) return cloud.generate(request)
        return try {
            ensureOfflineAvailable()
            offline.generate(request)
        } catch (offlineError: Exception) {
            if (offlineError is CancellationException) throw offlineError
            cloud.generate(request)
        }
    }

    private suspend fun generateCloudThenOffline(request: AiRequest): String =
        try {
            cloud.generate(request)
        } catch (cloudError: Exception) {
            if (cloudError is CancellationException) throw cloudError
            if (request.images.isNotEmpty()) throw cloudError
            try {
                ensureOfflineAvailable()
                offline.generate(request)
            } catch (offlineError: Exception) {
                if (offlineError is CancellationException) throw offlineError
                throw cloudError
            }
        }

    private fun tryCloudStream(request: AiRequest): Flow<String> {
        var emitted = false
        return flow {
            cloud.generateStream(request).collect { chunk ->
                emitted = true
                emit(chunk)
            }
        }.catch { cloudError ->
            if (cloudError is CancellationException || emitted || request.images.isNotEmpty()) {
                throw cloudError
            }
            try {
                ensureOfflineAvailable()
                emitAll(offline.generateStream(request))
            } catch (offlineError: Exception) {
                if (offlineError is CancellationException) throw offlineError
                throw cloudError
            }
        }
    }

    private fun tryStream(request: AiRequest): Flow<String> {
        var emitted = false
        return flow {
            ensureOfflineAvailable()
            offline.generateStream(request).collect { chunk ->
                emitted = true
                emit(chunk)
            }
        }.catch { offlineError ->
            if (offlineError is CancellationException || emitted) throw offlineError
            emitAll(cloud.generateStream(request))
        }
    }

    private fun offlineOnlyStream(request: AiRequest): Flow<String> =
        flow {
            ensureOfflineAvailable()
            emitAll(offline.generateStream(request))
        }

    private suspend fun ensureOfflineAvailable() {
        val availability = offline.availability()
        if (availability != OfflineAvailability.AVAILABLE) {
            throw OfflineAiUnavailableException(availability)
        }
    }
}

class OfflineAiUnavailableException(
    val availability: OfflineAvailability,
) : IllegalStateException("Offline AI is unavailable: $availability")
