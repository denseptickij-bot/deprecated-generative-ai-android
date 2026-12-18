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

package com.google.ai.sample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.google.ai.sample.ai.AiMode
import com.google.ai.sample.ai.CloudGenerativeAiProvider
import com.google.ai.sample.ai.HybridAiClient
import com.google.ai.sample.ai.UnavailableOfflineProvider
import com.google.ai.sample.feature.chat.ChatViewModel
import com.google.ai.sample.feature.multimodal.PhotoReasoningViewModel
import com.google.ai.sample.feature.text.SummarizeViewModel

val GenerativeViewModelFactory = object : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(
        viewModelClass: Class<T>,
        extras: CreationExtras
    ): T {
        val config = generationConfig {
            temperature = 0.7f
        }

        return with(viewModelClass) {
            val createModel = {
                GenerativeModel(
                    modelName = "gemini-1.5-flash-latest",
                    apiKey = BuildConfig.apiKey,
                    generationConfig = config
                )
            }
            val createClient = {
                HybridAiClient(
                    offline = UnavailableOfflineProvider(),
                    cloud = CloudGenerativeAiProvider(createModel()),
                    mode = AiMode.valueOf(BuildConfig.aiMode),
                )
            }

            when {
                isAssignableFrom(SummarizeViewModel::class.java) -> {
                    SummarizeViewModel(createClient())
                }

                isAssignableFrom(PhotoReasoningViewModel::class.java) -> {
                    PhotoReasoningViewModel(createClient())
                }

                isAssignableFrom(ChatViewModel::class.java) -> {
                    ChatViewModel(createClient())
                }

                else ->
                    throw IllegalArgumentException("Unknown ViewModel class: ${viewModelClass.name}")
            }
        } as T
    }
}
