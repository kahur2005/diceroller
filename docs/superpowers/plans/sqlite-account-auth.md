# SQLite account authentication and persistent player balance

## Goal

Add local account creation and login to Crossing. Store player credentials, balance, and account-scoped round history in SQLite while preserving the existing deposit buttons and game flow.

## Global constraints

- Android + Jetpack Compose + Material 3; no new remote service.
- Reuse the existing dark Crossing visual language.
- Never store plain-text passwords.
- Existing game mechanics and deposit actions must remain usable after login.
- Work in the current checkout because the user explicitly requested implementation in the existing project; preserve unrelated dirty files.

## Task 1 — Define account persistence behavior with tests

Files: `app/src/test/...`, `app/src/main/.../history/RoundHistory.kt`

- Add unit coverage for password hashing, username normalization, account creation, duplicate usernames, login success/failure, and balance updates.
- Run the focused tests and observe the expected failures before implementation.

Expected: focused tests fail because the account API does not exist.

## Task 2 — Add SQLite player storage and account repository

Files: `app/src/main/java/com/example/diceroller/history/RoundHistory.kt` or new history/account files.

- Add a `players` table with unique normalized username, password hash, balance, and timestamps.
- Add account data classes and repository methods for create, authenticate, balance update, and lookup.
- Add a migration from the existing rounds schema so old installs retain history and can still open the database.
- Add `player_id` to rounds and scope new history writes/reads to the authenticated player.
- Run focused tests, then the existing unit suite.

Expected: account and scoped-history tests pass; existing game tests remain green.

## Task 3 — Add account session state and authentication UI

Files: `MainActivity.kt`, new account UI/state files, theme resources if needed.

- Add a small session owner that exposes signed-out, signed-in, and signing-out states.
- Render login/create-account screens before `ChickenRoadScreen`.
- Use Material 3 text fields, clear validation, password masking, and 48dp actions.
- Sign in immediately after account creation; provide logout from the game screen.
- Run Compose UI tests for account creation, duplicate username, login error, and successful entry to the game.

Expected: UI tests demonstrate the complete account gate flow.

## Task 4 — Connect the logged-in player to the game and deposits

Files: `ChickenRoadScreen.kt`, game/session classes, repository integration.

- Initialize the wallet from the signed-in player's stored balance.
- Persist deposits and round settlement on `Dispatchers.IO` without blocking Compose.
- Keep the existing `+50` and `+100` deposit buttons and current balance display.
- Scope History to the logged-in player and preserve the current dialog behavior.
- Add logout affordance and return to the account gate cleanly.

Expected: a player can create an account, deposit chips, play/cash out, logout, log back in, and see the persisted balance/history.

## Task 5 — Verification and emulator smoke test

- Run `./gradlew.bat testDebugUnitTest assembleDebug`.
- Install the debug APK on the available Pixel emulator.
- Verify login, create-account, deposit persistence, logout, and re-login behavior with the emulator.
- Run a self-review of changed files for SQL migration safety, password handling, UI accessibility, and regressions.

Expected: build and tests pass; APK installs; the smoke flow works on the emulator.
