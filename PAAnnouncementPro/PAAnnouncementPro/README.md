# PA Announcement Pro

Offline Public Address announcement app for Android 8.0+ (minSdk 26). Kotlin + Jetpack Compose,
Material 3, dark theme by default. No ads, no login, **no INTERNET permission**.

## Build the APK (Android Studio)

1. Install Android Studio (latest stable) - it brings JDK 17 and the Android SDK.
2. **File > Open** and choose this folder. Let Gradle sync (needs internet once to download libraries).
   If Studio offers to upgrade the Android Gradle Plugin, you can accept.
3. Installable APK for testing (debug-signed, no keystore needed):
   **Build > Build Bundle(s) / APK(s) > Build APK(s)** ->
   `app/build/outputs/apk/debug/app-debug.apk`
4. Signed release APK:
   **Build > Generate Signed App Bundle / APK > APK**, create or pick your keystore,
   choose `release`. Output: `app/build/outputs/apk/release/app-release.apk`.

Command line alternative (JDK 17 + Android SDK installed, `ANDROID_HOME` set):

```
./gradlew assembleDebug
```

Automatic release signing: copy `keystore.properties.example` to `keystore.properties`, fill in
your keystore details, then run `./gradlew assembleRelease`. Keep the keystore and passwords safe:
Android only accepts updates signed with the same key.

## Install on the tablet

Copy the APK to the device and open it (allow "Install unknown apps"), or:
`adb install app-debug.apk`

## Features

| Area | What it does |
|---|---|
| Dashboard | Emergency evacuation button (asks for confirmation), Play, Stop, Repeat (loops until Stop, 1.5 s gap), volume slider, audio status bar, microphone, audio-file playback, pinned favourites |
| Text to Speech | Android TextToSpeech, English / Tamil / Hindi (India locales), male / female selection, speed, pitch |
| Speech to Text | Mic button -> offline recognition (when the language pack is installed) -> text is spoken immediately |
| Import | TXT, PDF, DOCX text extraction (offline), edit before playing, save to library |
| Audio files | MP3, WAV, AAC, OGG via MediaPlayer |
| Library | 7 predefined announcements; add / edit / delete / favourite custom ones |
| Recording | Microphone to .m4a (AAC), replay, export to any storage or USB drive |
| Settings | Language, voice, speed, pitch, volume, dark mode, shortcut to Android TTS settings |

## Audio output / PA amplifier

The app plays on Android's normal media stream. Android sends it to whichever output is active:
3.5 mm jack, USB audio, Bluetooth, or HDMI. Connect the PA amplifier's input to that output.
The media volume slider in the app controls the system media volume.

## Things to know

- **Voices:** Indian male/female voices depend on the TTS engine installed on the tablet
  (Google Speech Services is recommended). Tamil and Hindi offline voices must be downloaded in
  Android Settings > Text-to-speech. Voice names rarely say male or female, so if "Male" or "Female"
  picks the wrong voice, choose the exact voice in Settings > Voice. Use **Test Voice** to compare.
- **Speech input** needs a recognizer on the device (Google app / Speech Services) and an offline
  language pack for fully offline use.
- **Recording format:** Android cannot record MP3 natively, so recordings are AAC `.m4a`
  (plays on any modern device). True MP3 would need a bundled encoder such as LAME.
- **PDF import** reads text PDFs only; scanned PDFs need OCR and are not supported. Complex
  Tamil / Hindi PDF fonts may extract imperfectly.
- **UI language** is English. The Language setting changes the speech / recognition language.
- **Safety:** this is a convenience PA tool. It does not replace a certified fire-alarm or
  voice-evacuation system.

## Project layout

```
app/src/main/java/com/paannounce/pro/
  MainActivity.kt        entry point (keeps screen awake)
  PaViewModel.kt         all app state and actions
  audio/                 TtsController, SpeechInput, FilePlayer, VoiceRecorder
  data/                  models, built-in announcements, storage
  importer/              TXT / PDF / DOCX text extraction
  ui/                    Compose screens and theme
```
