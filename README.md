<img src="screenshots/logo.png" alt="Habit-ify logo" width="72" />

# Habit-ify

A local-first Android habit tracker with flexible schedules, streaks, and a home-screen widget.

[<img src="https://www.rustore.ru/help/icons/logo-color-dark.png" height="63" alt="Download on RuStore">](https://www.rustore.ru/catalog/app/com.dyusov.habit_ify) [<img src="https://user-images.githubusercontent.com/663460/26973090-f8fdc986-4d14-11e7-995a-e7c5e79ed925.png" height="70" alt="Download APK from GitHub">](https://github.com/meekieD/Habit-ify/releases/latest/download/Habitify_2.0.1.apk)

<p>
  <img src="screenshots/main_screen_one_habit.png" alt="Agenda screen with one habit" width="230" />
  <img src="screenshots/add_edit_habit_screen.png" alt="Create or edit habit screen" width="230" />
  <img src="screenshots/habit_details_1.png" alt="Habit details and statistics screen" width="230" />
</p>

## Features

- Habits on a daily schedule, on selected weekdays, or on specific days of the month.
- Agenda for today with swipe-to-complete habits.
- Month calendar per habit with current and best streaks, total completions, and success rate.
- Home-screen widget to follow a habit's progress.
- On-device Room storage, system/light/dark theme, and English/Russian localization.

## Tech Stack

- Kotlin, Jetpack Compose, Material 3
- Hilt/KSP, Navigation 3
- Coroutines/Flow, Room, DataStore, kotlinx-datetime
- Glance, WorkManager

## Architecture

Compose screens emit intents to ViewModels, which call use cases; use cases go through repositories to Room. Each feature is split into `api` (navigation/entry contracts) and `impl` (screen, ViewModel, and wiring).

```text
app/
core/
  common/
  model/
  domain/
  data/
  database/
  ui/
  designsystem/
  widget/
feature/
  habit-agenda/      api, impl
  habit-add-edit/    api, impl
  habit-details/     api, impl
```

## Build and Run

Prerequisites: JDK 17+ (JDK 11 is only the bytecode target), Android SDK 36, and a device or emulator running Android 8.0/API 26+.

```bash
git clone https://github.com/meekieD/Habit-ify.git
```

Alternatively, open the cloned project in Android Studio and run the `app` configuration.

Linux/macOS (the wrapper is not executable, so use `sh gradlew`):

```bash
sh gradlew :app:assembleDebug
sh gradlew :app:installDebug
```

Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Tests

JVM unit tests cover domain and data logic.

```bash
sh gradlew :core:domain:testDebugUnitTest :core:data:testDebugUnitTest
```
