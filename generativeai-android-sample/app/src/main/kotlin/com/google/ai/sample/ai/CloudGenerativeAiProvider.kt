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

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CloudGenerativeAiProvider(
    private val model: GenerativeModel,
) : CloudAiProvider {

    override suspend fun generate(request: AiRequest): String =
        model.generateContent(toSdkContent(request)).text.orEmpty()

    override fun generateStream(request: AiRequest): Flow<String> =
        model.generateContentStream(toSdkContent(request)).map { it.text.orEmpty() }

    override suspend fun chat(messages: List<AiMessage>): String {
        val history = messages.dropLast(1).map { message ->
            content(role = message.role.name.lowercase()) {
                text(message.text)
            }
        }
        val latest = messages.lastOrNull()?.text.orEmpty()
        return model.startChat(history).sendMessage(latest).text.orEmpty()
    }

    private fun toSdkContent(request: AiRequest) =
        content {
            request.images.forEach { image(it) }
            text(request.prompt)
        }
}
