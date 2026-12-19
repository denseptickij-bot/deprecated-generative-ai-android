# Google Generative AI Sample for Android (Kotlin)

This Android sample app demonstrates how to use state-of-the-art 
generative AI models (like Gemini) to build AI-powered features and applications.

To try out this sample app, you need to use latest stable version of Android Studio. 
However, if you want to latest lint checks and AI productivity features in Android 
Studio use the latest preview version of [Android Studio](https://developer.android.com/studio/preview).

You can clone this repository or import the project from Android Studio following the steps
[here](https://developer.android.com/jetpack/compose/setup#sample).

## Screenshots

<img src="screenshots/screenshots.png" alt="Screenshot">

## Requirements

1. Follow the instructions on Google AI Studio [setup page](https://makersuite.google.com/app/apikey) to obtain an API key.
2. Add your API Key to the `local.properties` file in this format

```txt
apiKey=YOUR_API_KEY
```
## Features

This sample showcases the following API capablilites:
* Generate Text - demonstrates the Text feature from the SDK
* Photo Reasoning - demonstrates the MultiModal feature from the SDK
* Chat - demonstrates the Multi-turn Conversations feature from the SDK

## Documentation

You can find the quick start documentation for the Android Generative AI API [here](https://ai.google.dev/tutorials/android_quickstart).

## Hybrid AI routing

The sample app routes text and chat requests through `HybridAiClient`:

- `OFFLINE_FIRST` tries a local provider before cloud generation.
- `CLOUD_FIRST` tries cloud generation before local generation.
- `OFFLINE_ONLY` rejects requests that require a network and rejects image requests.
- `CLOUD_ONLY` always uses the cloud provider.

The default app configuration is `OFFLINE_FIRST`. Set the Gradle property `aiMode` to
`CLOUD_FIRST`, `OFFLINE_ONLY`, or `CLOUD_ONLY` to select another route, for example
`./gradlew :app:assembleDebug -PaiMode=CLOUD_ONLY`.

The offline provider is an integration contract because Gemini Nano availability and ML Kit
APIs vary by Android version and device. Replace `UnavailableOfflineProvider` in
`GenerativeAiViewModelFactory` with an implementation that performs `availability()`, model
download, text generation, streaming, and chat through the selected on-device runtime.

## Universal AI agent

The chat client adds an environment-aware system instruction before each request. Ukrainian
system locales receive Ukrainian technical assistance by default; other locales use English.
The agent is designed for network setup, environment integration, conflict diagnostics, and
safe fallback between cloud and local providers. Provider-specific models can be replaced
through `AiProvider` and `HybridAiClient` without changing the chat UI.
