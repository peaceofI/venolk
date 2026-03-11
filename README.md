# 🌿 BarakahFocus

A beautiful Islamic study productivity app for Android.

[![Android CI/CD](https://github.com/YOUR_USERNAME/BarakahFocus/actions/workflows/android.yml/badge.svg)](https://github.com/YOUR_USERNAME/BarakahFocus/actions/workflows/android.yml)

## ✨ Features

- 🎯 **Pomodoro Timer** — Focus sessions with alarm sounds and foreground service
- 🃏 **Flashcards** — SM-2 spaced repetition algorithm (Again/Hard/Good/Easy)
- ✅ **Task Manager** — Priorities, deadlines, swipe-to-delete
- 📝 **Notes** — Full-text search, tags, subjects
- ⏰ **Alarm System** — Multiple alarm types with custom sounds
- 🕌 **Prayer Integration** — Prayer time notifications (Adhan library)
- 📊 **Stats & Analytics** — Weekly charts with MPAndroidChart
- 🎮 **Gamification** — Points, levels (Student → Grand Master), streaks
- 🌙 **Dark Mode** — Full Material Design 3 dark theme
- 🔔 **Smart Notifications** — Flashcard reminders, task deadlines, routines

## 🚀 Tech Stack

| Layer | Library |
|-------|---------|
| Language | Kotlin 2.1.20 |
| DI | Hilt 2.55 |
| Database | Room 2.7.0 |
| Navigation | Navigation Component 2.9.0 |
| Async | Coroutines + StateFlow |
| Settings | DataStore Preferences |
| Background | WorkManager |
| UI | Material Design 3 |
| Charts | MPAndroidChart |
| Prayer Times | Adhan-java |

## 🛠️ Setup

### Prerequisites
- Android Studio Ladybug (2024.2.1) or newer
- JDK 17
- Android device or emulator running API 26+

### Steps

1. **Clone the repo**
   ```bash
   git clone https://github.com/YOUR_USERNAME/BarakahFocus.git
   cd BarakahFocus
   ```

2. **Add real audio files**
   
   Replace placeholder files in `app/src/main/res/raw/` with real `.mp3` files:
   ```
   alarm_bell.mp3        ← bell sound
   alarm_ding.mp3        ← ding sound
   alarm_xylophone.mp3   ← xylophone
   alarm_birds.mp3       ← birds
   alarm_piano.mp3       ← piano
   alarm_chime.mp3       ← chime (used for session end)
   nasheed_soft.mp3      ← nasheed clip
   quran_fatiha.mp3      ← Quran recitation
   prayer_makkah.mp3     ← Makkah Azan
   prayer_madinah.mp3    ← Madinah Azan
   level_up.mp3          ← level-up sound
   ```

3. **Open in Android Studio**
   - File → Open → select the `BarakahFocus` folder
   - Wait for Gradle sync (requires internet for first download)

4. **Run**
   - Select device/emulator
   - Click ▶ Run

---

## 📦 GitHub Actions CI/CD

This project includes a full CI/CD pipeline. Every push builds a debug APK and runs tests.
When you push a version tag, a **signed release APK** is built and published to GitHub Releases automatically.

### One-Time Setup

1. **Create a keystore** (if you don't have one):
   ```bash
   keytool -genkey -v -keystore barakahfocus-key.jks \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -alias barakahfocus
   ```

2. **Encode keystore to Base64**:
   ```bash
   # Mac/Linux:
   base64 -i barakahfocus-key.jks | tr -d '\n'
   
   # Windows PowerShell:
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("barakahfocus-key.jks"))
   ```

3. **Add GitHub Secrets**:
   
   Go to: GitHub repo → ⚙️ Settings → Secrets and variables → Actions → New repository secret
   
   | Secret Name | Value |
   |------------|-------|
   | `KEYSTORE_BASE64` | Base64-encoded keystore (from step 2) |
   | `KEYSTORE_PASSWORD` | Your keystore password |
   | `KEY_ALIAS` | Your key alias (e.g. `barakahfocus`) |
   | `KEY_PASSWORD` | Your key password |

### Triggering a Release

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions will automatically:
1. ✅ Run unit tests
2. 🔨 Build the signed release APK
3. 🚀 Create a GitHub Release with the APK attached

---

## 🌿 Islamic Values

> "Seek knowledge from the cradle to the grave." — Prophet Muhammad ﷺ

Built with the intention of helping Muslim students maintain focus, consistency, and barakah in their studies.

## 📄 License

MIT License — free to use, modify, and distribute.
