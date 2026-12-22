# I help — Android

Android version of the floating AI helper. The app displays a small overlay above other apps, lets you choose its background and outline colors, and can capture the screen after the user grants Android's screen-capture permission.

## Build APK with GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Build I help Android APK**.
3. Open the latest successful run.
4. In **Artifacts**, download **I-help-Android-APK**.
5. Extract the ZIP file; it contains `app-debug.apk`.

A push that changes files in `android/` also starts the build automatically.

## Install and use

1. Install the APK on an Android phone or tablet.
2. Open **I help** and allow **Display over other apps**.
3. Tap **Увімкнути плаваюче віконце**.
4. In the floating window, open **Вигляд і налаштування**, choose the window and outline colors, and add your OpenAI API key.
5. Tap **Зчитати екран** and approve Android's screen-capture prompt. Then enter a question if needed and tap **Запитати AI**.

## Privacy and permissions

- The app only captures the screen after the user taps the capture button and approves Android's system prompt.
- The screenshot is sent to the OpenAI API only when the user taps **Запитати AI**.
- The API key is stored in the app's private Android preferences. Do not commit API keys to GitHub.
- The floating window requires Android's **Display over other apps** permission.

## Project

The Android application is in `android/`. The previous Electron desktop files are not used by the Android APK workflow.
