# Project State

## Current Status
- Compose + Lexicon redesign is complete on branch `feature/compose-lexicon`: Splash, Login, Home
  (streak, actions, recommended words), Profile, My Words, Quiz (+ result) and Flashcards (swipe stack,
  flip, text-to-speech, + result) are all Compose.
- Navigation is a single `NavHost` in `:app` (`AppNavHost`); the old Activity navigator
  (`:core-navigation`), `BaseActivity/BaseFragment/BaseViewModel`, XML layouts and DataBinding are removed.
- Quiz now shows 4 choices (the correct one plus 3 distinct distractors picked client-side). Previously only the
  first 4 of the backend's 11 answers were shown, so the correct answer was often missing.

## Feature Roadmap (stats, badges, review, variety)
Source: the "VocabQuiz: Yeni Özellik Analizi" doc. Backend lives in `VocabQuizBackend` (branch `feature/stats-badges`).
Deploy order: backend first (`firebase deploy`), then ship the app. Set `REQUIRE_AUTH=true` in `functions/.env`
only after the new app version is the one most users have (older versions send no ID token).

| Phase | Scope | Status |
| --- | --- | --- |
| 1 Foundation | ID-token verification, `complete-session` (idempotent), session/daily/stats records, study-day streak, DB rules locked, client `SessionRepository` + `Authorization` header | done |
| 2 Stats and badges | `get-stats`, badge rules on the server, Statistics tab, Badges page, badge card on result screens | done (server `get-stats` + client Statistics tab, Badges page, new-badge card) |
| 3 Habit | Review mode (spaced repetition, `get-review-words`), daily goal ring, reminder notification, settings | done (server `get-review-words`; client review card, daily goal, reminder, settings) |
| 4 Variety | Level picker for flashcards, cloze quiz, listening quiz | done (level filter on Home; cloze and listening quiz via `mode`) |

## Next Tasks
- Backend (separate work item, see `VocabQuizBackend`): verify Firebase ID tokens in Cloud Functions, renew the expired
  Realtime Database rules (they expired 2025-05-14), make `getRecommendedWords` read `words` like the other functions.
- Optionally reduce the quiz payload server-side (currently 10 distractors per question).
- Add UI tests (Compose test rule) and unit tests for the ViewModels.
- Remove unused scaffolding: Room dependency in `:core-data`, mock/local data sources, example tests, stale
  `mipmap` folders in `:feature-main`.
- Enable minify/R8 for release.


## Round 2 (local only, not deployed)
- Word-type (noun/verb/adjective/adverb) filter for new flashcards, backend `category` param.
- Smart Home recommendations (most-missed word first, then current level) and "Practice these words" from Statistics (`focus: hard`).
