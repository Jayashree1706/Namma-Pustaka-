# ನಮ್ಮ ಪುಸ್ತಕ — Namma Pustaka
### Smart School Library Assistant (Kotlin + Jetpack Compose)

## Project Structure
```
app/src/main/java/com/nammapustaka/
├── MainActivity.kt              ← App entry point
├── data/
│   ├── Models.kt                ← Domain models (Book, Student, etc.)
│   └── SampleData.kt            ← Demo data
├── network/
│   └── ClaudeApiService.kt      ← Anthropic API (OkHttp)
├── viewmodel/
│   └── LibraryViewModel.kt      ← State + business logic
├── navigation/
│   └── AppNavHost.kt            ← Navigation + Bottom bar + Top bar
└── ui/
    ├── theme/Theme.kt           ← Material3 dark colour tokens
    └── screens/
        ├── Components.kt        ← Shared composables
        ├── LoginScreen.kt
        ├── HomeScreen.kt
        ├── CatalogScreen.kt
        ├── BookDetailScreen.kt
        ├── BorrowScreen.kt      ← Issue / Return with QR simulation
        ├── LeaderboardScreen.kt
        └── DashboardScreen.kt
```

## Setup Instructions

### 1. Open in Android Studio
- Open Android Studio (Hedgehog or newer)
- File → Open → Select the `NammaPustaka` folder
- Wait for Gradle sync to finish

### 2. Add your API key
In `app/build.gradle.kts`, replace:
```kotlin
buildConfigField("String", "CLAUDE_API_KEY", "\"YOUR_ANTHROPIC_API_KEY_HERE\"")
```
with your actual Anthropic API key from https://console.anthropic.com

### 3. Run
- Connect an Android device (API 26+) or launch an emulator
- Click ▶ Run in Android Studio

## Demo Login
| Role    | Credential |
|---------|-----------|
| Student | A101, B202, C303, D404, E505 |
| Teacher | Any value (e.g. ADMIN123) |

## Features
- 📚 Book catalog with grid/list view, search & category filters
- 🤖 AI-powered Kannada + English book summaries (Claude API)
- 🔄 Issue/Return with simulated QR scan flow
- 🤖 AI book recommendations after return
- 🏆 Reading leaderboard with badges & podium
- 📊 Teacher dashboard with stats & AI weekly report
- ⭐ Student book reviews with star rating
