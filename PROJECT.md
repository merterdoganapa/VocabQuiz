# Project: Oxford 3000 Word Learning App

## 1. Overview
This project aims to help users learn the **Oxford 3000** words, a curated list of essential English vocabulary. The app provides two learning methods: **flashcards** and **quizzes**, making the learning process interactive and efficient.

## 2. Learning Methods

### 2.1 Flashcards
- Each card displays an English word on the front.
- Users can flip the card to reveal the meaning.
- Cards can be categorized into **learned** and **not learned**.

### 2.2 Quiz Mode
- Multiple-choice and fill-in-the-blank quizzes.
- Immediate feedback on correct/incorrect answers.
- Score tracking to monitor progress.

## 3. Technologies & Architecture

### 3.1 UI & Framework
- **Jetpack Compose** with Material 3 and the custom **Lexicon** theme (`:core-ui`).
- Single `MainActivity` hosting **Navigation Compose**; every feature module exposes its screens as a
  `NavGraphBuilder` extension (e.g. `splashScreen`, `loginScreen`, `mainScreen`, `quizScreen`, `flashcardsScreen`).
- **ViewModel + StateFlow** with one `UiState` data class per screen.

### 3.2 Data & Storage
- **Ktor** client (+ Gson) against Firebase Cloud Functions (`https://vocab-quiz-a098c.web.app/api/...`).
- **DataStore** for tokens; user session held in `UserManager`.
- **Firebase Auth** with Google One Tap sign-in.

### 3.3 Architecture
- **MVVM + Clean Architecture** (ui / domain / data per feature), **Hilt** for DI.
- Multi-module: `:app`, `:core-ui`, `:core-data`, `:core-network`, `:feature-splash`, `:feature-auth`,
  `:feature-main`, `:feature-quiz`, `:feature-flashcards`.

### 3.4 Design system (Lexicon)
- Ink-navy on warm paper (`#1F2A44` / `#FAF6EE`), gold accent (`#FFD54F`), sage green for correct, coral for wrong.
- Serif font for words (dictionary-entry look), sans-serif for UI. Light and dark themes.
- Reusable components live in `:core-ui` (`LexiconButton`, `LexiconCard`, `AnswerOption`, `WeeklyStreak`,
  `SwipeCardStack`, `ScoreRing`, ...). Semantic colors: `LexiconTheme.colors`.

## 4. Features
- **Word Categories**: Words grouped by difficulty or topic.
- **Daily Word Reminders**: Notifications to reinforce learning.
- **Progress Tracking**: Users can see how many words they have mastered.

## 5. Future Improvements
- **Offline Mode**: Learning without an internet connection (not implemented yet).
- **AI-powered word recommendations** based on user progress.
- **Leaderboard & Challenges** to encourage engagement.

## 6. Deployment & Maintenance
- The app will be published on **Google Play Store**.
- Regular updates will add new features and fix potential bugs.
- User feedback will be incorporated for continuous improvement.

---
This document serves as a foundation for the app's development and evolution.

