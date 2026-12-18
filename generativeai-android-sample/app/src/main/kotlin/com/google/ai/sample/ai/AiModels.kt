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

import android.graphics.Bitmap

enum class AiMode {
    OFFLINE_FIRST,
    CLOUD_FIRST,
    OFFLINE_ONLY,
    CLOUD_ONLY,
}

enum class OfflineAvailability {
    AVAILABLE,
    MODEL_DOWNLOAD_REQUIRED,
    UNSUPPORTED,
    UNAVAILABLE,
}

data class AiRequest(
    val prompt: String,
    val images: List<Bitmap> = emptyList(),
)

data class AiMessage(
    val role: AiRole,
    val text: String,
)

enum class AiRole {
    USER,
    MODEL,
    SYSTEM,
}
