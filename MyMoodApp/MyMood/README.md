# MyMood (Kotlin + Jetpack Compose) — Offline Mood Journal

**Stack**
- Kotlin + Jetpack Compose + Material 3
- Room (local database)
- DataStore (local password + settings)
- WorkManager (daily reminder at 9:00 PM)
- MVVM (ViewModels + repository)

## How to run (Android Studio)
1. Open Android Studio → **Open** → select this project folder.
2. Let Gradle sync finish.
3. Run on an emulator/device (Android 8+ recommended).

## App flow
- First run: you set a local password.
- Next runs: login screen asks for password.
- Home: latest entries + quick add.
- History: all entries, tap to edit.
- Settings: theme toggle + reminder on/off.

## Notes
- Password is stored **hashed** (PBKDF2 + random salt). No plain text password is stored.
- This project is **offline only** (no Firebase, as requested).
