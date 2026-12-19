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

The offline provider uses ML Kit Prompt API (Gemini Nano). Device support and model availability
vary: the first offline request downloads the model when the device reports it as downloadable.
Text generation, streaming, and chat work offline; image requests use the cloud provider in
`OFFLINE_FIRST` and `CLOUD_FIRST` modes and are rejected in `OFFLINE_ONLY` mode. Chat history is
provided to the on-device model as a role-labeled text prompt.

Run the app from this directory after adding an API key to `local.properties`:

```properties
apiKey=YOUR_API_KEY
```

```sh
./gradlew :app:installDebug -PaiMode=CLOUD_ONLY
```

Choose any supported route by setting `-PaiMode=OFFLINE_FIRST`, `-PaiMode=CLOUD_FIRST`,
`-PaiMode=OFFLINE_ONLY`, or `-PaiMode=CLOUD_ONLY`. `OFFLINE_ONLY` does not require an API key,
but requires a device supported by Gemini Nano. The project requires JDK 17 and Android SDK 34.
