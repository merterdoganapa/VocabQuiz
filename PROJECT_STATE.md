# Project State

## Current Status
- Compose + Lexicon redesign is complete on branch `feature/compose-lexicon`: Splash, Login, Home
  (streak, actions, recommended words), Profile, My Words, Quiz (+ result) and Flashcards (swipe stack,
  flip, text-to-speech, + result) are all Compose.
- Navigation is a single `NavHost` in `:app` (`AppNavHost`); the old Activity navigator
  (`:core-navigation`), `BaseActivity/BaseFragment/BaseViewModel`, XML layouts and DataBinding are removed.
- Quiz now shows 4 choices (the correct one plus 3 distinct distractors picked client-side). Previously only the
  first 4 of the backend's 11 answers were shown, so the correct answer was often missing.

## Next Tasks
- Backend (separate work item, see `VocabQuizBackend`): verify Firebase ID tokens in Cloud Functions, renew the expired
  Realtime Database rules (they expired 2025-05-14), make `getRecommendedWords` read `words` like the other functions.
- Optionally reduce the quiz payload server-side (currently 10 distractors per question).
- Add UI tests (Compose test rule) and unit tests for the ViewModels.
- Remove unused scaffolding: Room dependency in `:core-data`, mock/local data sources, example tests, stale
  `mipmap` folders in `:feature-main`.
- Enable minify/R8 for release.
