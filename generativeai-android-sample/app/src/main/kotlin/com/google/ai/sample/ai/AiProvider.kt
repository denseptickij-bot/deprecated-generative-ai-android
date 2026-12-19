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

interface OfflineAiProvider {
    suspend fun availability(): OfflineAvailability
    suspend fun prepare(): OfflineAvailability = availability()
    suspend fun generate(request: AiRequest): String
    fun generateStream(request: AiRequest): Flow<String>
    suspend fun chat(messages: List<AiMessage>): String
}

interface CloudAiProvider {
    suspend fun generate(request: AiRequest): String
    fun generateStream(request: AiRequest): Flow<String>
    suspend fun chat(messages: List<AiMessage>): String
}

interface AiClient {
    suspend fun generate(request: AiRequest): String
    fun generateStream(request: AiRequest): Flow<String>
    suspend fun chat(messages: List<AiMessage>): String
}
