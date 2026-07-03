# AlzGame

Memory training games for people with early-stage Alzheimer's to reinforce short-term and long-term memory.

## Features

- **3 game types**: Colors, Letters, and Words
- **3 difficulty levels**: increasing wait times (5s, 10s, 15s)
- **Short-term memory**: remember the stimulus after a countdown delay
- **Long-term memory**: scheduled daily reminders via notifications
- **Audio alerts**: beeps and tones for attention, countdown warnings, and answer feedback
- **Progress reports**: daily, weekly, and monthly statistics
- **Automatic recommendations**: personalized tips based on performance
- **Bilingual**: English and Spanish (auto-detects device language)

## Screens

| Screen | Description |
|--------|-------------|
| **Home** | Main menu with 4 game options |
| **Game Selection** | Choose game type (Color/Letter/Word) and difficulty level |
| **Game Play** | Show stimulus → wait (countdown) → recall → result feedback |
| **Reports** | Daily, weekly, and monthly performance charts |
| **Recommendations** | Personalized suggestions to improve memory |

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material3
- **Navigation**: Navigation Compose
- **Background Tasks**: WorkManager
- **Data Storage**: SharedPreferences (JSON via Gson)
- **Audio**: Android ToneGenerator
- **Min SDK**: 24
- **Target SDK**: 36

## Architecture

```
com.manalejandro.alzgame/
├── data/          # Repository + data models
├── ui/
│   ├── theme/     # Senior-friendly theme (large fonts, high contrast)
│   ├── navigation/
│   ├── components/# Reusable composables (timer, buttons, stimulus display)
│   └── screens/   # 5 screens (Home, GameSelection, GamePlay, Reports, Recommendations)
├── viewmodel/     # GameViewModel, ReportViewModel
├── worker/        # GameReminderWorker (daily notifications)
└── util/          # SoundManager, Constants
```

## Building

```bash
./gradlew assembleDebug
```

APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## License

[MIT](LICENSE)
