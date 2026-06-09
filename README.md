# 🍅 Pomodoro Timer — Day 14/1000

A beautiful Pomodoro Timer Android app built with **Jetpack Compose** and **Material 3**, featuring a custom circular countdown animation, automatic phase transitions, and session tracking.

> **Built entirely with [Google Antigravity](https://blog.google/technology/google-deepmind/) AI** — from idea to compiled APK in under 45 minutes, with zero prior Kotlin/Android experience.

---

## ✨ Features

- **Custom Canvas Circular Timer** — Animated progress arc with gradient glow effect, drawn with Compose `Canvas` and `drawArc`
- **Auto Phase Transitions** — Focus (25 min) → Short Break (5 min) → Focus → ... → Long Break (15 min) after every 4th pomodoro
- **Session Tracking** — Visual dots showing progress through the current cycle + scrollable session history log
- **Smooth Animations** — Color transitions between focus (teal) and break (coral) phases, animated progress arc, fade-in history items
- **Play / Pause / Reset / Skip** — Full timer controls with Material 3 icon buttons
- **Dark Theme** — Calming dark UI with a curated teal/coral color palette

---

## 📸 Screenshots

> *Coming soon — deploy to emulator and capture*

---

## 🏗️ Architecture

```
app/src/main/java/com/example/pomodorotimer/
├── MainActivity.kt              # Entry point, sets up Compose + theme
├── Navigation.kt                # Nav3 routing to PomodoroScreen
├── NavigationKeys.kt            # Serializable nav keys
├── PomodoroState.kt             # PomodoroPhase, TimerStatus, SessionRecord
├── PomodoroViewModel.kt         # Timer logic, coroutines, phase transitions
├── theme/
│   ├── Color.kt                 # Teal/coral/dark color palette
│   ├── Theme.kt                 # Material 3 dark-only theme
│   └── Type.kt                  # Custom typography (64sp timer display)
└── ui/
    └── pomodoro/
        └── PomodoroScreen.kt    # Full UI — canvas timer, controls, history
```

| Layer | Details |
|-------|---------|
| **UI** | Jetpack Compose, Material 3, Canvas custom drawing, `animateFloatAsState` / `animateColorAsState` |
| **State** | `ViewModel` + `StateFlow`, reactive with `collectAsStateWithLifecycle()` |
| **Timer** | Coroutine with 50ms tick via `delay()`, managed `Job` for pause/resume |
| **Navigation** | AndroidX Navigation 3 (`androidx.navigation3`) |

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM (ViewModel + StateFlow)
- **Build:** Gradle 9.1, AGP 9.0.1, Compose BOM 2026.03.01
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 36

---

## 🚀 Getting Started

### Prerequisites

- JDK 17+
- Android SDK (API 36)

### Build

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

### Run on Device/Emulator

```bash
# Using Android CLI
android emulator create
android emulator start <name>
android run

# Or using ADB
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 🤖 Built with Antigravity

This app was built as part of my **1000 Days of Code** challenge. It's my first Android app, created entirely through pair programming with Google's Antigravity AI agent.

**What Antigravity did:**
1. Proposed app ideas and created an implementation plan
2. Scaffolded the project with `android create empty-activity`
3. Installed JDK 17 when it detected Java was missing
4. Wrote all 6 Kotlin/Compose source files
5. Fixed a missing dependency and rebuilt until the build passed
6. Pushed the code to GitHub

**Total time:** ~45 minutes from zero to compiled APK.

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<p align="center">
  <b>Day 14 / 1000</b> · <a href="https://github.com/marvingarcia25">@marvingarcia25</a>
</p>
