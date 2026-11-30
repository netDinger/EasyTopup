# Easy Topup

Local-first Myanmar mobile top-up demo on Android (Kotlin + Compose). Users register/sign in, detect the operator from the phone number, pick a package, confirm, and get a simulated wallet recharge — all on-device with **Room + DataStore + bundled `default.json`**, no live telecom or cloud backend.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Multi--module-1B1F23)](#architecture)
[![Data](https://img.shields.io/badge/Data-Room%20%2B%20default.json-0B57D0)](#data--backend)
[![Version](https://img.shields.io/badge/Version-1.0.0-2970FF)](#project-information)

---

| | |
|---|---|
| **Platform** | Native Android only (Compose + Material 3) |
| **Package** | `com.ppk.easytopup` |
| **Min / Target / Compile SDK** | 24 / 37 / 37 |
| **Data plane** | Room (+ SQLCipher), DataStore, bundled `default.json` |

---

## User journey

1. **Auth** — email/password against local Room users; session in DataStore.
2. **Home** — wallet balance (hide/show), start top-up.
3. **Confirm** — enter `09…` number (contact picker optional); operator auto-detected (MPT / ATOM / U9 / Mytel).
4. **Review** — full-page confirmation → submit.
5. **Result**
   - **Success** → receipt, remaining balance, share + auto-save to gallery, See History / Go Home.
   - **Fail Package** → failure UI, blank transaction ID, no debit, **not** saved to history.
6. **History** — search / filter / sort / detail (full page, no bottom bar) + share.
7. **Profile** — appearance, language (EN/MY), account, logout, version.

---

## Features

| Area | Capability |
|---|---|
| **Authentication** | Phone/password register & sign-in against local Room users; session in DataStore; logout clears user-scoped cache |
| **Operator detection** | Offline prefix matching; normalizes spaces, dashes, `+959…`. |
| **Catalog** | Denominations + data packages (incl. demo **Fail Package**) from `default.json`; Room as runtime cache |
| **Wallet** | Per-user demo balance in DataStore; hide/show on home; updated only on successful top-ups |
| **Top-up flow** | Home → Confirm → Review (submit) → Success / Failed result; contact picker on Confirm |
| **History** | User-scoped list with search, operator/status/date filters, sort, pagination, detail (full page, no bottom bar) |
| **Receipt sharing** | Capture receipt to PNG → Sharesheet; success also saves a copy to the gallery |
| **Failure UX** | Fail Package → dedicated failure page, blank transaction id, no history row, no wallet debit |
| **Appearance** | System / Light / Dark from Profile |
| **Localization** | English (default) + Myanmar (`my`); preference in DataStore; Compose locale without Activity recreate |
| **Shell** | Floating bottom nav on tab roots; nested flows (Confirm, Review, Success, Detail) hide chrome with animation |
| **Startup** | `:baselineprofile` scaffold for Macrobenchmark / baseline profile generation |

> Top-up is **simulated**. The local wallet is charged on success only; no airtime or data is sent to an operator.

---

## Tech stack

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coroutines/Flow, Koin, Room + SQLCipher, DataStore, Coil, AGP 9.4, **minSdk 24 / target+compile 37**, edge-to-edge.

| Layer | Technologies |
|---|---|
| **Language & UI** | Kotlin, Jetpack Compose, Material 3, Material 3 Adaptive |
| **Architecture** | MVVM, Clean Architecture (Presentation → Domain ← Data), multi-module Gradle |
| **Navigation** | Navigation Compose with `@Serializable` typed routes |
| **Async** | Kotlin Coroutines & Flow |
| **DI** | Koin |
| **Local data** | Room + SQLCipher, DataStore Preferences |
| **Catalog seed** | Bundled `feature/topup` asset `default.json` |
| **Images / share** | Coil 3, FileProvider + gallery saver |
| **Build** | AGP 8.8.x, composite `build-logic` (`easytopup.*`), version catalog |

---

## Architecture

**Dependency rule:** `app → feature/* → shared/* → core/*`  
**Layer rule:** Presentation → Domain ← Data (domain never knows Compose/Room).

### Modules

| Module | Role |
|---|---|
| `:app` | `MainActivity`, session shell, `NavHost`, DI root |
| `:feature:auth` | Local login/register |
| `:feature:topup` | Catalog, confirm / review / success / fail |
| `:feature:trnxhistory` | List + detail |
| `:feature:profile` | Settings-like profile |
| `:shared:trnx` | Transaction domain + Room |
| `:core:ui` | Theme, tokens, shared components |
| `:core:prefs` | Appearance / language / wallet cache |
| `:core:common` | `DataResult`, formatters, share helpers |
| `:baselineprofile` | Startup baseline scaffold |

**Navigation:** Features emit `*NavCallbacks`; only `:app` navigates. Routes are `@Serializable`. Bottom bar shows only on tab roots; Confirm / Review / Success / Detail hide it (animated).

**DI:** Koin per module; `NavController` stays in Compose, not in DI.

### Module dependency graph

```mermaid
flowchart TB
  subgraph app_layer["app"]
    APP[":app<br/>Application · MainActivity · NavHost · DI root"]
  end

  subgraph features["feature/*"]
    AUTH[":feature:auth"]
    TOPUP[":feature:topup"]
    HISTORY[":feature:trnxhistory"]
    PROFILE[":feature:profile"]
  end

  subgraph shared_layer["shared/*"]
    TRNX[":shared:trnx"]
  end

  subgraph core_layer["core/*"]
    COMMON[":core:common"]
    UI[":core:ui"]
    PREFS[":core:prefs"]
    NETWORK[":core:network"]
  end

  subgraph local["On-device"]
    ROOM["Room + SQLCipher · DataStore · default.json"]
  end

  APP --> AUTH & TOPUP & HISTORY & PROFILE
  TOPUP --> TRNX
  HISTORY --> TRNX
  AUTH & TOPUP & HISTORY & PROFILE --> COMMON & UI
  TOPUP & AUTH & PROFILE --> PREFS
  TOPUP --> NETWORK
  TRNX --> COMMON & PREFS
  AUTH & TOPUP & TRNX --> ROOM
```

### Layer responsibilities

| Layer | Owns | Must not own |
|---|---|---|
| **Presentation** (`feature/*/presentation`) | Screens, ViewModels, UI state, feature nav trio | Repository impls, DAOs, JSON parsers |
| **Domain** | Models, repository interfaces, use cases | Compose, Room entities, asset DTOs |
| **Data** | Local sources, mappers, `*RepositoryImpl` | ViewModels / screens |

### Navigation ownership

- Only **`:app`** owns `NavHostController` and maps feature `*NavCallbacks` → `navigate(...)`.
- Each feature owns `*Routes.kt`, `*NavCallbacks.kt`, and `*NavGraph.kt`.
- Features never navigate by depending on other features.
- Floating chrome (`EtBottomBar` / design tokens) lives in `:core:ui`; routing stays in `:app`.

### Dependency injection

Koin modules live in each owning module’s `di/` package. `:app` starts Koin and aggregates modules. `NavHostController` is **not** in DI — it stays in composable scope.

### Data & “backend”

Everything is local — same Clean Architecture shape as a cloud app, but reviewers can run it without provisioning anything.

| Concern | Implementation |
|---|---|
| Catalog | Seeded from `default.json`, cached in Room |
| Auth users / session | Room users + DataStore session |
| Transactions | Room in `:shared:trnx` (user-scoped; cleared on logout; **only successful** txs persisted) |
| Wallet / theme / language | DataStore in `:core:prefs` |
| Encryption | SQLCipher passphrase for Room databases |
| Top-up execution | `CompleteTopupUseCase` → `LocalTopupDataSource` |

---

## Project Structure

```text
Easy-Topup/
├── app/                          # Application, MainActivity, AppNavGraph, shell
├── baselineprofile/              # Baseline profile + startup Macrobenchmark scaffold
├── build-logic/                  # Convention plugins (easytopup.android.*, …)
├── core/
│   ├── common/                   # DataResult, session contracts, formatters, share helpers
│   ├── ui/                       # AppTheme, tokens, App* / Qt* components, locale
│   ├── prefs/                    # Appearance, language, wallet preference cache
│   └── network/                  # Local-only network stubs / error mapping
├── feature/
│   ├── auth/                     # Login / Register (local Room)
│   ├── topup/                    # Home, Confirm, Review, Success/Failed, catalog
│   ├── trnxhistory/              # History list + detail + share
│   └── profile/                  # Appearance, language, account, logout, version
├── shared/
│   └── trnx/                     # Transaction domain + Room (top-up & history)
└── gradle/libs.versions.toml     # Version catalog
```

Feature and shared modules follow the same internal layout:

```text
…/<module>/
├── di/
├── domain/          # model, repository, usecase
├── data/            # local/remote stubs, mapper, repository impl
└── presentation/    # feature modules only (screens, viewmodels, navigation)
```

---

## Technical Highlights

- **Fully offline product loop** — no remote auth, wallet RPC, or catalog sync; reviewers can exercise the whole app after install.
- **Room as history source of truth** — UI observes local DB; only **successful** top-ups are persisted.
- **Fail Package as intentional error path** — returns a failed receipt to UI without debit or history insert.
- **User-scoped local data** — wallet keys and transaction rows are cleared on logout.
- **Typed multi-module navigation** — `@Serializable` routes, callback intents from features, single router in `AppNavGraph`.
- **Shell chrome rules** — bottom bar only on tab roots; Detail / payment stack hide it (animated enter/exit).
- **Design-system consistency** — screens use semantic tokens (`appColorScheme`, `appTypography`, `appSpacing`, `appShapes`) via `:core:ui`.
- **Runtime localization** — English / Myanmar via DataStore + `ProvideAppLocale`.
- **Edge-to-edge** — `MainActivity.enableEdgeToEdge()` with status/navigation padding on screens.
- **Baseline profile hook** — `:baselineprofile` ready for `./gradlew :app:generateReleaseBaselineProfile` on a connected device (USB install permission required on some OEMs).

---

## Design System

Owned by `:core:ui`.

| Topic | Approach |
|---|---|
| **Direction** | Clean fintech-style UI — compact home card, solid floating nav (no liquid glass) |
| **Typography** | Manrope across the semantic type scale |
| **Color** | Semantic `AppColorScheme` for light and dark |
| **Components** | Material 3–based `App*` / `Qt*` primitives (buttons, fields, detail rows, operator logo, capture helpers) |
| **Appearance** | System, Light, or Dark via Profile → DataStore |
| **Layout** | Adaptive spacing tokens; scroll content clears floating nav with `bottomNavigationClearance` |

Wrap UI in `EtTheme` / `AppTheme`. Prefer shared components and tokens over one-off styling in features.

---

## Getting Started

### Prerequisites

- Android Studio (compatible with AGP 9.4.x)
- JDK **17**
- Android SDK with compile/target SDK **37** (platform `android-37.0`)
- A device or emulator (API 24+)

### Clone

```bash
git clone <repository-url>
cd Easy-Topup
```

### Local configuration

Create root `local.properties` (gitignored) from the example:

```properties
sdk.dir=/path/to/Android/sdk
```

No backend keys are required for debug. Sync Gradle, then run the **debug** variant.

For signed release / CI, add optional `RELEASE_*` keys to `local.properties` (see `local.properties.example`).

---

## Build Instructions

```bash
# Debug APK
./gradlew :app:assembleDebug

# Install debug on a connected device
./gradlew :app:installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Unit tests (modules that ship tests)
./gradlew test

# Baseline profile (connected device; enable OEM “Install via USB” if install is blocked)
./gradlew :app:generateReleaseBaselineProfile
```

---

## CI/CD (Firebase App Distribution)

GitHub Actions builds a signed **release APK** and uploads it to **Firebase App Distribution** (no Play Store). No Supabase secrets — this app is local-only.

- Workflow: [`.github/workflows/firebase-app-distribution.yml`](.github/workflows/firebase-app-distribution.yml)
- Triggers: push to `release/**`, or manual **Actions → Firebase App Distribution → Run workflow**
- Setup: GitHub **Settings → Secrets and variables → Actions** — `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`, `FIREBASE_APP_ID`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `FIREBASE_TESTER_GROUPS`

---

## Reviewer Notes

| Look for | Where |
|---|---|
| **App entry & session gate** | `app/.../MainActivity.kt`, `MainViewModel.kt`, `EasyTopupAppShell.kt` |
| **Root navigation & tabs** | `app/.../navigation/AppNavGraph.kt` |
| **Local auth** | `feature/auth/` (`LocalAuthRepository`) |
| **Operator detection / catalog / top-up** | `feature/topup/` (`LocalTopupDataSource`, Confirm / Review / Success / Failed) |
| **Transaction domain + Room** | `shared/trnx/` |
| **History + detail share** | `feature/trnxhistory/` |
| **Appearance, language & logout** | `feature/profile/` |
| **Design system / locale** | `core/ui/` |
| **Prefs / wallet cache** | `core/prefs/` |
| **Catalog seed** | `feature/topup/src/main/assets/default.json` |
| **Baseline profile scaffold** | `baselineprofile/` |

Suggested review path: shell + navigation → local auth session → Confirm/Review top-up → Success vs Fail Package → History detail/share → Profile prefs.

---

## Project Information

| Item | Detail |
|---|---|
| **Project** | Easy Topup |
| **Context** | Android coding-test style local demo (no remote backend) |
| **App version** | 1.0.0 (versionCode 1) |
| **SDK** | min 24 · target/compile 37 · AGP 9.4 |
| **Out of scope** | Real telecom recharge, payment gateways, Supabase/remote APIs, social login, MFA, push, Play Store |

This app is intentionally **local-only** so architecture, UX, and offline data flow can be reviewed without provisioning a backend.

---

## Application Screenshots

### Home

Wallet overview with welcome greeting, hide/show balance, Topup / Cash-in actions, and operator shortcuts.

<p align="center">
  <img src="docs/screenshots/home.jpeg" alt="Easy Topup home — wallet balance and operators" width="360" />
</p>

### History

Searchable, filterable transaction list with operator, amount, and status on each row.

<p align="center">
  <img src="docs/screenshots/history.jpeg" alt="Easy Topup history — searchable transaction list" width="360" />
</p>

### Profile

Appearance (system / light / dark), language (EN / MY), signed-in phone, and logout.

<p align="center">
  <img src="docs/screenshots/profile.jpeg" alt="Easy Topup profile — appearance, language, and account" width="360" />
</p>

### Top-up Flow

Mobile number with auto-detected operator, denomination grid, custom amount, and Continue.

<p align="center">
  <img src="docs/screenshots/topup.jpeg" alt="Easy Topup top-up — number entry and denominations" width="360" />
</p>
