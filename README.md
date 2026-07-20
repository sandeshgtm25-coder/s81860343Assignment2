# MyEvents

A native Android application built with **Kotlin**, **MVVM + Repository** architecture, and **Hilt** dependency injection, that authenticates against the NIT3213 API and displays a dynamic dashboard of entities.

## 1. Project Overview

The app has exactly three screens:

1. **Login Screen** — collects First Name + Student ID, validates them locally, authenticates against the API, and remembers the last successful login for next time.
2. **Dashboard Screen** — fetches and displays a list of entities returned for the logged-in keypass, one Material Card per entity, showing every property except `description`.
3. **Details Screen** — shown when a dashboard card is tapped; displays every property of the selected entity, including `description`, each in its own Material Card.

Navigation between screens is done with plain Android `Activity` + `Intent` (as required by the brief) rather than the Jetpack Navigation component.

## 2. Architecture Diagram

```
┌─────────────────┐        ┌───────────────────┐        ┌────────────────────┐
│   UI (Activity)  │ ─────▶ │     ViewModel      │ ─────▶ │     Repository      │
│ LoginActivity     │◀─────  │ LoginViewModel     │◀─────  │ DashboardRepository │
│ DashboardActivity │ LiveData│ DashboardViewModel │ Result  │ (interface + impl)  │
│ DetailsActivity    │        │                     │        └─────────┬──────────┘
└─────────────────┘        └───────────────────┘                  │
                                                                     ▼
                                                          ┌────────────────────┐
                                                          │     ApiService      │
                                                          │  (Retrofit + Gson)  │
                                                          └─────────┬──────────┘
                                                                     ▼
                                                     https://nit3213api.onrender.com/
```

* **di** — Hilt modules providing Retrofit/OkHttp/Gson singletons and binding the repository interface to its implementation.
* **network** — Retrofit `ApiService` interface.
* **model** — plain data classes (`LoginRequest`, `LoginResponse`, `DashboardResponse`, `EntityItem`).
* **repository** — `DashboardRepository` interface + `DashboardRepositoryImpl`, wraps every API call and returns `Result<T>`, mapping `IOException` / `HttpException` / unexpected exceptions into readable errors.
* **viewmodel** — `LoginViewModel`, `DashboardViewModel`; expose `LiveData<UiState>` with `Loading` / `Success` / `Error` states.
* **adapter** — `EntityAdapter` (`ListAdapter` + `DiffUtil`) for the dashboard list, `DetailAdapter` for the details screen.
* **ui** — Activities (`ui.login`, `ui.dashboard`, `ui.details`), one package per screen.
* **utils** — `Constants`, `PreferencesManager` (SharedPreferences), validation/formatting extension functions.

## 3. How to Build

1. Open the project root folder in **Android Studio (Ladybug or newer)**.
2. Let Gradle sync automatically (uses AGP 8.10.1, Kotlin 2.0.21).
3. Run the `app` configuration on an emulator or device with **API 24+**.

Command line:

```bash
./gradlew assembleDebug
```

## 4. Dependencies

| Purpose              | Library                                   |
|-----------------------|--------------------------------------------|
| DI                     | Hilt (`com.google.dagger:hilt-android`)    |
| Networking             | Retrofit2, OkHttp Logging Interceptor, Gson Converter |
| Async                  | Kotlin Coroutines                          |
| Image loading          | Coil                                       |
| UI                     | Material Components 3, ConstraintLayout, RecyclerView, CardView |
| Testing                | JUnit4, Mockito, mockito-kotlin, kotlinx-coroutines-test, AndroidX Arch Core Testing |

Full version numbers are in `gradle/libs.versions.toml`.

## 5. Screenshots

> Placeholder — add screenshots after running the app:
> - `docs/screenshot_login.png`
> - `docs/screenshot_dashboard.png`
> - `docs/screenshot_details.png`

## 6. API Endpoints

Base URL: `https://nit3213api.onrender.com/`

| Method | Endpoint              | Purpose                                  |
|--------|------------------------|-------------------------------------------|
| POST   | `/sydney/auth`          | Authenticate with `{ "username", "password" }`, returns `{ "keypass" }` |
| GET    | `/dashboard/{keypass}`  | Returns the list of entities for that keypass |

> If your class location differs from "sydney", update the path in `network/ApiService.kt`.

## 7. Testing Instructions

Unit tests live under `app/src/test` and cover `LoginViewModel`, `DashboardViewModel`, and `DashboardRepositoryImpl` (17 test cases total — validation, success, and every exception branch).

Run all unit tests:

```bash
./gradlew testDebugUnitTest
```

Run the (minimal) instrumented test:

```bash
./gradlew connectedDebugAndroidTest
```

Test report output: `app/build/reports/tests/testDebugUnitTest/index.html`
