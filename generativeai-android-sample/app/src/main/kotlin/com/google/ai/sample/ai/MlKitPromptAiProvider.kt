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

import com.google.mlkit.genai.prompt.DownloadStatus
import com.google.mlkit.genai.prompt.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MlKitPromptAiProvider : OfflineAiProvider {
    private val model = Generation.getClient()
    private val downloadMutex = Mutex()

    override suspend fun availability(): OfflineAvailability =
        when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> OfflineAvailability.AVAILABLE
            FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING ->
                OfflineAvailability.MODEL_DOWNLOAD_REQUIRED
            else -> OfflineAvailability.UNAVAILABLE
        }

    override suspend fun prepare(): OfflineAvailability = downloadMutex.withLock {
        when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> OfflineAvailability.AVAILABLE
            FeatureStatus.DOWNLOADABLE -> {
                model.download().collect { status ->
                    if (status is DownloadStatus.DownloadFailed) {
                        throw status.e
                    }
                }
                availability()
            }
            FeatureStatus.DOWNLOADING -> OfflineAvailability.MODEL_DOWNLOAD_REQUIRED
            else -> OfflineAvailability.UNAVAILABLE
        }
    }

    override suspend fun generate(request: AiRequest): String {
        ensureSupported(request)
        ensureAvailable()
        return model.generateContent(request.prompt).candidates.firstOrNull()?.text.orEmpty()
    }

    override fun generateStream(request: AiRequest): Flow<String> =
        flow {
            ensureSupported(request)
            ensureAvailable()
            emitAll(
                model.generateContentStream(request.prompt).map { response ->
                    response.candidates.firstOrNull()?.text.orEmpty()
                }
            )
        }

    override suspend fun chat(messages: List<AiMessage>): String {
        ensureAvailable()
        val prompt = messages.joinToString(separator = "\n") { message ->
            val role = when (message.role) {
                AiRole.USER -> "User"
                AiRole.MODEL -> "Assistant"
                AiRole.SYSTEM -> "Instructions"
            }
            "$role: ${message.text}"
        }
        return model.generateContent(prompt).candidates.firstOrNull()?.text.orEmpty()
    }

    private suspend fun ensureAvailable() {
        val status = prepare()
        if (status != OfflineAvailability.AVAILABLE) {
            throw OfflineAiUnavailableException(status)
        }
    }

    private fun ensureSupported(request: AiRequest) {
        if (request.images.isNotEmpty()) {
            throw OfflineAiUnavailableException(OfflineAvailability.UNSUPPORTED)
        }
    }
}
