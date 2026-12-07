# Course material coverage

This project demonstrates the following course topics in the running Android application.

## Internet image loading

- `AndroidManifest.xml` requests the `INTERNET` permission.
- `ChickenRoadScreen.kt` loads a remote reference image from an HTTPS URL.
- The image is decoded off the main thread with `Dispatchers.IO`.
- The interface displays a local color fallback when the emulator is offline or the remote image cannot be downloaded.

## SQL and SQLite

- `HistoryDatabase` extends `SQLiteOpenHelper`.
- The database creates `players`, `rounds`, and `transactions` tables.
- Account credentials, balances, deposits, bets, payouts, and round results are persisted.
- Database version 3 includes upgrade logic for older installations.
- Repository classes use parameterized queries and player IDs to scope data to the signed-in account.
- Database instrumentation tests cover account isolation and schema migration.

## Other demonstrated topics

- Kotlin data and sealed classes for game state.
- Jetpack Compose UI and Material 3 controls.
- Coroutines for database work and animation.
- ViewModel-backed session state.
- Unit testing, instrumentation testing, Gradle builds, and Android emulator validation.
