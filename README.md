# LexiDiary - Voice Diary App

A modern Android voice diary application built with Jetpack Compose, Room database, and Material Design 3.

## Features

- **Voice Recording**: Record diary entries using your device's microphone
- **Speech-to-Text**: Automatic transcription of voice recordings
- **Local Storage**: All data stored locally on your device for privacy
- **Edit Entries**: Edit transcribed text after recording
- **Audio Playback**: Listen to your recorded entries
- **Modern UI**: Beautiful Material Design 3 interface
- **Dark/Light Theme**: Automatic theme switching based on system settings

## Project Updates (Android Studio 2025 Compatibility)

This project has been updated to be compatible with Android Studio 2025 and the latest Android development tools:

### Updated Dependencies
- **Android Gradle Plugin**: 8.4.0
- **Kotlin**: 1.9.22
- **Gradle**: 8.6
- **Java**: 17
- **Compose BOM**: 2024.02.00
- **Room**: 2.6.1
- **Navigation**: 2.7.6
- **Lifecycle**: 2.7.0

### Fixed Issues
- ✅ Type mismatch errors in ViewModels (StateFlow type inference)
- ✅ Smart cast issues in Compose UI
- ✅ Deprecated API usage (ArrowBack icon)
- ✅ Unused variables and parameters
- ✅ Java version compatibility issues

## Prerequisites

- **Android Studio**: 2025.1 or later
- **Java**: JDK 17 or later
- **Android SDK**: API level 34
- **Minimum Android Version**: API level 21 (Android 5.0)

## How to Run

### 1. Clone the Repository
```bash
git clone <repository-url>
cd "app diary"
```

### 2. Open in Android Studio
- Open Android Studio 2025
- Select "Open an existing project"
- Navigate to the project folder and select it

### 3. Sync Project
- Android Studio will automatically sync the project with Gradle
- Wait for the sync to complete (this may take a few minutes on first run)

### 4. Build and Run
- Connect an Android device or start an emulator
- Click the "Run" button (green play icon) or press `Shift + F10`
- Select your target device and click "OK"

### 5. Grant Permissions
When you first run the app:
- Grant microphone permission when prompted
- This is required for voice recording functionality

## Project Structure

```
app/
├── src/main/
│   ├── java/com/lexidiary/app/
│   │   ├── data/                    # Database and repository layer
│   │   │   ├── AppDatabase.kt       # Room database setup
│   │   │   ├── DiaryEntry.kt        # Data entity
│   │   │   ├── DiaryEntryDao.kt     # Data access object
│   │   │   └── DiaryRepository.kt   # Repository pattern
│   │   ├── ui/                      # UI layer
│   │   │   ├── components/          # Reusable UI components
│   │   │   ├── screens/             # Screen composables
│   │   │   ├── EntryViewModel.kt    # Entry screen ViewModel
│   │   │   └── HomeViewModel.kt     # Home screen ViewModel
│   │   ├── navigation/              # Navigation setup
│   │   └── MainActivity.kt          # Main activity
│   └── res/                         # Resources
└── build.gradle.kts                 # App-level build configuration
```

## Key Technologies Used

- **Jetpack Compose**: Modern declarative UI toolkit
- **Room Database**: Local data persistence
- **ViewModel & StateFlow**: State management
- **Navigation Compose**: Screen navigation
- **Material Design 3**: Modern design system
- **Coroutines**: Asynchronous programming
- **Speech Recognition**: Android's built-in speech-to-text

## Permissions

The app requires the following permissions:
- `RECORD_AUDIO`: For voice recording functionality
- `WRITE_EXTERNAL_STORAGE`: For saving audio files (Android 9 and below)
- `READ_EXTERNAL_STORAGE`: For accessing audio files (Android 12 and below)

## Troubleshooting

### Build Issues
1. **Gradle sync fails**: Try "File > Invalidate Caches and Restart"
2. **Java version issues**: Ensure you have JDK 17 installed
3. **Missing dependencies**: Run "File > Sync Project with Gradle Files"

### Runtime Issues
1. **Microphone not working**: Check app permissions in device settings
2. **Speech recognition fails**: Ensure internet connection for speech-to-text
3. **Audio playback issues**: Check device volume and audio settings

## Development Notes

- The app uses local storage only - no cloud services
- Audio files are stored in the app's internal storage
- All transcriptions are processed locally using Android's SpeechRecognizer
- The UI automatically adapts to light/dark theme changes

## License

This project is for educational purposes. Feel free to use and modify as needed.
