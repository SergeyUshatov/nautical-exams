# Nautical Exams

Mobile app for preparing for Spanish nautical license exams
(Patrón de Navegación Básica, Patrón de Embarcaciones de Recreo, Patrón de Yate, Capitán de Yate).

The app includes an exam question bank (loaded from Firestore, cached locally in Room),
by-subject and full-exam practice modes, statistics, work-on-mistakes mode, Google Sign-In,
a paid Pro subscription (ad-free) and rewarded ads (AdMob).

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Features](#features)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Domain Model](#domain-model)
- [Exam Categories](#exam-categories)
- [Data Layer](#data-layer)
  - [Room (local DB)](#room-local-db)
  - [Firestore (remote data)](#firestore-remote-data)
  - [DataStore (settings)](#datastore-settings)
- [Authentication](#authentication)
- [Subscriptions (Billing)](#subscriptions-billing)
- [Ads (AdMob)](#ads-admob)
- [Navigation](#navigation)
- [Design System](#design-system)
- [Build & Configuration](#build--configuration)
  - [Requirements](#requirements)
  - [Local configuration (local.properties)](#local-configuration-localproperties)
  - [Firebase & WireMock emulators](#firebase--wiremock-emulators)
- [Testing](#testing)
- [Build System (build-logic)](#build-system-build-logic)
- [Known quirks and TODOs](#known-quirks-and-todos)

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.4.10, Kotlin DSL (Gradle) |
| UI | Jetpack Compose, Material 3, Navigation3, Compose BOM 2026.08.00 |
| DI | Koin 4.2.2 |
| Local DB | Room 2.8.4 |
| Settings | DataStore Preferences |
| Backend | Firebase Firestore, Firebase Auth |
| Analytics/errors | Firebase Analytics, Firebase Crashlytics |
| Purchases | Google Play Billing 9.1.0 |
| Ads | Google AdMob (play-services-ads 25.4.0) |
| Serialization | kotlinx-serialization 1.11.0 |
| Dates | kotlinx-datetime 0.8.0 |
| Logging | Timber |
| Images | Coil |
| Tests | JUnit 4/5, MockK, Turbine, Espresso, Compose UI Test, uiautomator, Firebase Test Lab, JaCoCo |

Project parameters: `applicationId = com.sergius.nautical.exams`, `minSdk = 26`, `targetSdk = 37`, `compileSdk = 37`, `versionCode = 4`, `versionName = 1.0.0`.

---

## Features

- **Exam modes**:
  - **By subject** (`ExamBySubject`) — practice a selected subject;
  - **Exam simulation** (`SimulateExam`) — full exam for a category (all subjects of the category);
  - **"Work on mistakes"** sub-mode (`WORK_ON_MISTAKES`) — only unanswered/incorrect questions.
- **Result validation** per category rules: allowed total mistakes + per-subject mistake limits.
- **Statistics** per subject: correct/incorrect/unanswered questions, progress, result history.
- **Question sync** from Firestore with a local cache (offline-first).
- **Google Sign-In** (Credential Manager), sign out, delete account.
- **Pro subscription** (1 and 3 months) — disables ads.
- **Ads**: rewarded ads — watching grants perks (moving between questions, etc.), plus a banner.
- **Settings**: exam category selection, sync, reset progress, legal documents, app version.
- **Localization**: English and Spanish (EN/ES).
- Adapts to portrait and landscape orientation (bottom bar / navigation rail).

---

## Architecture

Multi-module app following **Clean Architecture**: every feature module is split into
`domain` (pure business logic, no Android), `data` (repository implementations, data sources)
and `presentation` (ViewModels, Compose screens). Shared code lives in the `core` and `common` modules.
Modules are decoupled via interfaces (`ExamRepository`, `LocalExamDataSource`, `RemoteExamDataSource`,
`AppSettings`) whose implementations are registered in Koin.

Data flow: `ViewModels → (Koin) → Repositories (OfflineFirst) → LocalExamDataSource (Room) / RemoteExamDataSource (Firestore)`.

```mermaid
graph LR
    UI[Compose UI / Screens] --> VM[ViewModels]
    VM --> Repo[ExamRepository<br/>OfflineFirstExamRepository]
    Repo --> Local[LocalExamDataSource<br/>RoomLocalExamDataSource]
    Repo --> Remote[RemoteExamDataSource<br/>FirestoreExamDataSource]
    Local --> DB[(Room exams.db)]
    Remote --> FS[(Firebase Firestore<br/>collection exams_questions)]
    VM --> Settings[AppSettings<br/>DataStore]
    VM --> Billing[StoreViewModel<br/>Play Billing]
    VM --> Ads[RewardedAdManager]
```

---

## Project Structure

| Module | Purpose |
|---|---|
| `app` | Entry point: `Application`, `MainActivity`, `NavigationRoot`, `MainViewModel`, DI aggregator |
| `auth/domain` | `AuthRepository` (contract), sign-in model |
| `auth/data` | `FirebaseAuthRepository`: Credential Manager + Firebase Auth (Google Sign-In) |
| `auth/presentation` | `SignInViewModel`, sign-in screen |
| `exam/domain` | Exam business logic: categories, subjects, result, statistics |
| `exam/data` | Presentation DTOs and question mappers |
| `exam/presentation` | All exam screens, ViewModels, components, DI modules |
| `firestore/domain` | `FirestoreQuestion` DTO (for Firestore REST) |
| `firestore/data` | `FirestoreExamDataSource` — `RemoteExamDataSource` implementation |
| `billing/domain` | Subscription types (`PRO_1_MONTH`, `PRO_3_MONTHS`) and benefits |
| `billing/data` | `BillingClientWrapper` on top of Google Play Billing |
| `billing/presentation` | Stub module (empty package; the subscription UI lives in `exam:presentation`) |
| `admob/data` | Rewarded ad and banner managers, `IAdManager` interface |
| `admob/presentation` | On-screen banner container (`AdManagerBannerContainer`) |
| `admob/domain` | Empty package |
| `core/domain` | Pure domain model, repository interfaces, error types |
| `core/data` | `OfflineFirstExamRepository`, `DataStoreSettings`, (unwired `EncryptedSessionStorage`) |
| `core/database` | Room: `ExamDatabase`, entities, DAOs, mappers, `RoomLocalExamDataSource` |
| `core/presentation/designsystem` | Theme, colors, typography (Poppins), icons, base components |
| `core/presentation/ui` | Localized exam subject names (EN/ES) |
| `common/android-test` | Instrumentation test infra: `KoinTestApplication`, `KoinTestRule`, `KoinTestRunner`, Truth subjects |
| `common/test` | Shared test utilities (`MainCoroutineExtension`) |
| `mocks` | WireMock mappings (mock backend `/exams`) |
| `build-logic/convention` | Gradle convention plugins (`sergius.*`) |

---

## Domain Model

Package `com.sergius.core.domain.exam` (module `core:domain`, pure JVM):

- `Exam(id, year, month, liberated, category, examNumber, questions)` — an exam paper.
- `Question(id, question, subject, options, examId)` — a question with answer options.
- `QuestionOption(id, answerOption, optionText, isCorrect)` — an answer option (A–D).
- `Answer(id, userId, answeredAt, questionId, questionNumber, selectedOption, correctOption, examResultId)`.
- `AnswerDetails` — answer + linked question, `isCorrect`.
- `ExamResult(id, createdAt, category, type, answers)` — an attempt result with:
  `correctBySubject()`, `correctAnswers()`, `incorrectAnswers()`, `verify(): ExamStatus`.
- `ExamHistory(id, category, correctAnswers, totalQuestions, date)` — a history record.
- `SubjectWithStatistics(...)` — per-subject statistics + `completionPercentage`.
- `ExamStatus { Failed, Passed, NotStarted }`, `ExamResultType { Simulation, BySubject }`,
  `ExamSubMode { ALL_QUESTIONS, WORK_ON_MISTAKES }`, `AnswerOption { A, B, C, D }`.
- `ExamSubject(questionsAmount, order, maxMistakes)` — 19 exam subjects.
- `ExamCategory { PNB, PER, PER_REDUCED, PY, CY, UNDEFINED }`.
- DTOs for serialization: `QuestionDto`, `QuestionOptionDto`, `AnswerOptionDto`.

Key interfaces:

| Interface | Implementation | Where |
|---|---|---|
| `ExamRepository` | `OfflineFirstExamRepository` | `core:data` |
| `LocalExamDataSource` | `RoomLocalExamDataSource` | `core:database` |
| `RemoteExamDataSource` | `FirestoreExamDataSource` | `firestore:data` |
| `AppSettings` | `DataStoreSettings` | `core:data` |
| `AuthRepository` | `FirebaseAuthRepository` | `auth:data` |

Result validation: an exam is passed when total mistakes ≤ `ExamMaxMistakes[category]`
(and no per-subject limit is exceeded).

---

## Exam Categories

| Category | Name | Allowed mistakes |
|---|---|---|
| `PNB` | Patrón de Navegación Básica | 10 |
| `PER` | Patrón de Embarcaciones de Recreo | 13 |
| `PER_REDUCED` | PER (simplified revalidation) | 3 |
| `PY` | Patrón de Yate | 12 |
| `CY` | Capitán de Yate | 12 |

The subject composition per category is defined in `ExamCategorySubjects`. Example subjects:
`PNB_PER_NAUTICAL_NOMENCLATURE` (nomenclature), `PNB_PER_ANCHORING_MOORING` (anchoring/mooring),
`PNB_PER_SAFETY` (safety), `PNB_PER_LEGISLATION` (legislation), `PNB_PER_BEACONING` (buoyage),
`PNB_PER_COLLISIONS_REGULATIONS` (RIPA), `PER_MANEUVERING`, `PER_EMERGENCIES`, `PER_METEOROLOGY`,
`PER_NAVIGATION_THEORY`, `PER_CHARTS`, `PY_*`, `CY_*`, etc.

Note: `PNB` statistics also include question counts from `PER` (shared base subjects) — intentional behavior.

---

## Data Layer

### Room (local DB)

- Database `exams.db`, version **1**, `exportSchema = true`, no migrations
  (`fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)`).
- Schema: `core/database/schemas/com.sergius.core.database.ExamDatabase/1.json`.
- Entities: `ExamEntity`, `QuestionEntity`, `QuestionOptionEntity`, `AnswerEntity`, `ExamResultEntity`
  (table `exam_result`). `UserEntity` is defined but **not registered** in `@Database` (dead code).
- View: `ExamResultHistoryView` — result history with correct-answer counts (ORDER BY createdAt DESC).
- DAOs: `ExamDao`, `QuestionDao`, `OptionDao`, `AnswerDao`, `ExamResultDao`, `QuestionsWithOptionsDao`
  (randomized question fetch via `ORDER BY RANDOM()`), `ExamResultWithAnswers` (`@Transaction`).
- IDs generated with `ObjectId.get().toHexString()` (`org.mongodb:bson`).
- `RoomLocalExamDataSource` deduplicates exams by composite key
  (year, month, category, examNumber, liberated) and maps `SQLiteFullException` → `DataError.Local.DISK_FULL`.

### Firestore (remote data)

- Collection **`exams_questions`**, documents are questions with options (see `mocks/mappings/exams-2.json`).
- `FirestoreExamDataSource.getQuestions()`:
  - connects to the emulator if `BuildConfig.DEBUG && USE_EMULATOR`;
  - reads documents and maps `NauticalSubject` (Spanish string) → `ExamSubject`;
  - groups questions into `Exam` by `ExamGroupBy(year, month, liberated, category, examNumberInt)`;
  - stores the question count via `appSettings.setQuestionsAmountRemote(...)`.
- Usage: `OfflineFirstExamRepository.syncQuestions()` is called after sign-in and manually from Settings.

### DataStore (settings)

File `app_settings` (Preferences DataStore). Key preferences:

| Key | Purpose |
|---|---|
| `questions_amount_remote` | Number of questions on the remote server |
| `active_exam_category` | Selected category (default `PNB`) |
| `active_user` | Current userId |
| `selected_subject` | Selected subject |
| `selected_sub_mode` | `ALL_QUESTIONS` / `WORK_ON_MISTAKES` mode |
| `selected_exam_id` | Selected result to view |
| `app_engagement_score`, `app_min_engagement_score` | User "engagement" |
| `ad_cooldown_period`, `ad_last_shown_timestamp` | Ad cooldown and last show time |
| `ad_opportunity_count`, `ad_opportunity_threshold` | Ad opportunity counter and threshold |
| `is_premium_user`, `is_freemium_user` | Pro / freemium status |
| `purchase_date_time`, `subscription_end_date_time` | Purchase date / subscription end date |

Default values for ad thresholds come from `BuildConfig` (see `local.properties`).

---

## Authentication

- **Google Sign-In** via AndroidX Credential Manager (`GetGoogleIdOption`) + `GoogleAuthProvider`
  (Firebase Auth). The Auth emulator is used in debug builds (`BuildConfig.USE_EMULATOR`).
- `FirebaseAuthRepository`: `isLoggedIn()`, `getCurrentUserId()`, `signInWithGoogle(...)`,
  `signOut()`, `deleteAccount(...)`.
- After a successful sign-in, `SignInViewModel` stores the userId in DataStore and calls `syncQuestions()`
  (the question bank loads immediately).
- On sign-out / account deletion, the auth state, DataStore userId and Credential Manager are cleared.
- `SessionStorage` / `EncryptedSessionStorage` exist but are **not registered in Koin** (dead code).

---

## Subscriptions (Billing)

- Products: `PRO_1_MONTH` (1 month) and `PRO_3_MONTHS` (3 months).
- `BillingClientWrapper`: Play Billing connection, `queryActivePurchases()`, `queryProducts()`,
  `launchPurchaseFlow()`; exposes `purchaseState` and `activePurchases` flows.
- `StoreViewModel`: purchase status, active subscriptions, premium flag, subscription start/end dates.
- **Pro perk**: ads are not shown. On app start (`MainViewModel.onStart`) active purchases are
  checked and `isPremiumUser` is set in DataStore.

---

## Ads (AdMob)

- **Rewarded ads**: `RewardedAdManager`, used from the base `ExamViewModel`
  (`loadAndShowAd`) — not shown to premium users, has a random delay.
- **Banner**: `AdManagerBannerContainer` (on-screen container).
- Test ad IDs are used (`rewarded_test_ad_id`, `banner_test_ad_id`);
  the App ID `ca-app-pub-3940256099942544~3347511713` (test) comes from the manifest.
- Ad display is limited by cooldown and an "engagement" threshold
  (`app_engagement_score` / `ad_opportunity_count`). In `MainActivity`, ads are initialized
  only for non-premium users.
- Note: `incrementAdOpportunityCount()` stores `appEngagementScore + 1` instead of incrementing the
  counter — a likely bug.

---

## Navigation

- **Navigation3** (`androidx.navigation3`). Root `NavigationRoot`:
  `initialNavKey = if (isLoggedIn) ExamBySubjectOverviewNavKey else AuthorizeNavKey`.
- `NavKey` objects are defined in `app/.../navigation/ExamNavKey.kt`:
  `Authorize`, `ExamBySubjectOverview`, `ExamBySubject`, `SimulateExamOverview`, `SimulateExam`,
  `ExamResult`, `SettingsOverview`, `Document(documentType)`, `Subscribe`.
- Bottom navigation: `BottomNavBar` (portrait) / `NavRail` (landscape) — sections
  "By subject" / "Exam simulation" / "Settings".
- `ExamBySubject` and `SimulateExam` receive parameters (subject/category) through the state holder.

---

## Design System

Module `core:presentation:designsystem`:

- **Theme**: dark-only (`NauticalExamsTheme`), `DarkColorScheme`, light status bars.
- **Colors**: `NauticalExamsBlue` (primary), `NauticalExamsBlack`, `NauticalExamsDarkGray`,
  result colors (`SelectedCorrectResult` / `SelectedIncorrectResult`), gold ramp for subscriptions.
- **Typography**: Poppins font (5 weights, bundled `.ttf` resources).
- **Components**: `NauticalExamsScaffold`, `NauticalExamsNavigationRail`, `GradientBackground`,
  `NauticalExamsToolbar`, `ExamDialog`, `QuestionOptionCard`, `QuestionNumberBox`, `ProgressBox`,
  `NextQuestionButton`, `StopExamButton`, `SubjectOutlinedCard`, etc.
- Icons: vector drawables (per-subject icons, exam-mode icons, action buttons, Google Sign-In).

---

## Build & Configuration

### Requirements

- JDK 11+ (JVM target 11), Android SDK 37.
- Android Gradle Plugin 9.3.1, Gradle (wrapper), Kotlin 2.4.10.
- `google-services.json` in `app/` (Firebase).

### Local configuration (`local.properties`)

Emulator and ad parameters are picked up into `BuildConfig` via the convention plugin
(`BuildTypes.kt`) and are **only active in debug builds**:

```properties
USE_EMULATOR=true
AUTH_EMULATOR_HOST=192.168.1.35
AUTH_EMULATOR_PORT=10001
FIRESTORE_EMULATOR_HOST=192.168.1.35
FIRESTORE_EMULATOR_PORT=10002
BASE_URL=http://192.168.1.35:18080
AD_COOLDOWN_PERIOD=600000
AD_OPPORTUNITY_THRESHOLD=20
APP_MIN_ENGAGEMENT_SCORE=20
```

In release builds, emulator flags are forced off, minification is enabled
(`proguard-android-optimize.txt` + `app/proguard-rules.pro`), `ndk.debugSymbolLevel = FULL`.

### Firebase & WireMock emulators

- Firebase emulators start script: `scripts/firebase_emulators_start.ps`
  (`firebase emulators:start` with `JAVA_TOOL_OPTIONS=-Xmx4g`).
- WireMock mock backend: `docker compose -f wiremock.yaml up`
  (server on port 18080, mappings from `mocks/mappings/`).

---

## Testing

- **Unit tests**: JUnit 5 (Jupiter), MockK, Turbine, coroutines-test, Google Truth.
  Common modules add these dependencies automatically via convention plugins.
- **Instrumentation tests** (`androidTest`): `common:android-test` provides
  `KoinTestApplication`, `KoinTestRule`, `KoinTestRunner`; Compose UI Test, Espresso, uiautomator,
  Firebase Test Lab, `androidx.test.orchestrator`.
- Examples: `core:data` — `OfflineExamRepoAIT`, `SettingsAIT`.
- **Coverage**: JaCoCo tasks `create<Variant>CombinedCoverageReport` merge
  unit-`*.exec` and androidTest-`*.ec` (plugins `sergius.android.application.jacoco` /
  `sergius.android.library.jacoco`).

---

## Build System (build-logic)

Module `build-logic/convention` — a set of convention plugins registered as `sergius.*`:

| Plugin | Purpose |
|---|---|
| `sergius.android.application` | `com.android.application` + common configuration (SDK, buildTypes, buildConfig) |
| `sergius.android.application.compose` | + Compose (Kotlin compose plugin, BOM) |
| `sergius.android.library` | `com.android.library`, test dependencies, `consumer-rules.pro` |
| `sergius.android.library.compose` | + Compose |
| `sergius.android.feature.ui` | Feature library with dependencies on designsystem/ui, Koin-compose, Compose |
| `sergius.android.room` | Room + KSP, `schemaDirectory("$projectDir/schemas")` |
| `sergius.jvm.library` | Pure Kotlin/JVM + kotlinx-serialization |
| `sergius.jvm.ktor` | Adds the Ktor client (currently unused in code — networking goes through the Firestore SDK) |
| `sergius.android.application.jacoco` / `sergius.android.library.jacoco` | Aggregated JaCoCo coverage |

Shared versions live in `gradle/libs.versions.toml` (version catalog), also wired into `build-logic`.

---

## Known quirks and TODOs

1. `createdAt` is not round-trip compatible between `ExamResult.toExamResultUi()` (raw epoch) and
   `String.toCreatedAt()` (expects `"dd-MM-yyyy HH:mm"`).
2. `incrementAdOpportunityCount()` copies `appEngagementScore + 1` into the ad-opportunity counter
   instead of incrementing it — a likely bug.
3. `Answer.toAnswerEntity()` uses `examResultId!!` — crashes when `null`.
4. `FirestoreExamDataSource.getQuestions()` returns `Success(emptyList())` when no documents exist —
   sync "silently" completes without data.
5. `UserEntity`, `UserWithExamResult`, `ExamWithQuestions`, `SessionStorage`/`EncryptedSessionStorage`
   are dead code (not registered in Room/Koin).
6. Result history `ExamHistory` only marks an exam as passed at 100% correct answers
   (the real verdict is in `ExamResult.verify()`).
7. `SubjectWithStatistics.completionPercentage` divides by zero when a subject has no questions.
8. `billing:presentation`, `admob:domain`, `billing:domain` are partially empty/stubs;
   the subscription UI actually lives in `exam:presentation`.
9. Ktor dependencies are wired up (`sergius.jvm.ktor`), but `io.ktor` is not used in code.
