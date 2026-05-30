# CodeAlpha App Development — Internship Projects

Android app suite built for the **CodeAlpha App Development Internship**. This repository contains **all 4 completed tasks** in a single polished application.

## Completed Tasks

| Task | App | Features |
|------|-----|----------|
| **Task 1** | Flashcard Quiz | Question/answer cards, Show/Hide Answer, Previous/Next navigation, Add/Edit/Delete via SQLite |
| **Task 2** | Random Quote Generator | Random quote on launch, New Quote button, quote text + author display |
| **Task 3** | Fitness Tracker | Log workouts manually, daily summary dashboard, weekly progress bars, SQLite storage |
| **Task 4** | Language Learning | Spanish/French/German, Vocabulary/Grammar/Phrases, flashcards with pronunciation (TTS), quizzes, progress tracking |

## Tech Stack

- **Language:** Kotlin
- **Platform:** Android (min SDK 24, target SDK 36)
- **UI:** Material Design 3
- **Storage:** SQLite (Flashcards & Fitness data)

## Project Structure

```
app/src/main/java/com/example/codealphaproject1/
├── HomeActivity.kt              # Main hub — launches all 3 apps
├── FlashcardActivity.kt         # Task 1: Flashcard Quiz
├── FlashcardDBHelper.kt
├── QuoteGeneratorActivity.kt    # Task 2: Quote Generator
├── QuoteRepository.kt
├── FitnessTrackerActivity.kt    # Task 3: Fitness Tracker
├── FitnessDBHelper.kt
├── LanguageLearningActivity.kt  # Task 4: Language Learning
└── LanguageDBHelper.kt
```

## How to Run

1. Open the project in **Android Studio** (Ladybug or newer recommended).
2. Sync Gradle and wait for dependencies to download.
3. Connect an Android device or start an emulator (API 24+).
4. Click **Run** — the home screen shows all three projects.
5. Tap any card to open that app.

### Build from command line

```bash
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## App Walkthrough

### 1. Flashcard Quiz
- Browse flashcards with **Previous** / **Next**
- Tap **Show Answer** to reveal the back of the card
- Use **Manage Cards** to add, edit, or delete flashcards
- 5 sample cards are pre-loaded on first launch

### 2. Random Quote Generator
- A random inspirational quote appears when you open the app
- Tap **New Quote** for a different quote each time
- Shows quote text and author clearly

### 3. Fitness Tracker
- View today's steps, calories, and workout time with progress bars
- See a 7-day weekly steps chart
- Tap **Log Activity** to manually record workouts (type, duration, calories, steps)
- Daily goals: 10,000 steps · 500 kcal · 60 min workout

### 4. Language Learning
- Choose **Spanish**, **French**, or **German**
- Browse **Vocabulary**, **Grammar**, or **Phrases** categories
- **Learn mode:** flashcards with translation, pronunciation guide, and text-to-speech
- **Quiz mode:** 5-question multiple-choice tests with score tracking
- **Progress panel:** words available, best quiz score, total attempts
- All learning data stored in SQLite

## GitHub Submission

Per CodeAlpha instructions, you can upload this repo as:

**Repository name:** `CodeAlpha_AppDevelopment` (or split into separate repos per task)

Suggested repo names if splitting:
- `CodeAlpha_FlashcardQuiz`
- `CodeAlpha_QuoteGenerator`
- `CodeAlpha_FitnessTracker`
- `CodeAlpha_LanguageLearning`

## Internship Checklist

- [x] Complete all 4 tasks
- [ ] Share internship status on LinkedIn, tagging @CodeAlpha
- [ ] Upload source code to GitHub
- [ ] Post video explanation on LinkedIn with repo link
- [ ] Submit via the WhatsApp submission form

## Author

Built as part of the CodeAlpha App Development Internship Program.

**Website:** [www.codealpha.tech](https://www.codealpha.tech)
