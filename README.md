# Bristol City Companion

Native Android pilot app for Bristol City Council, built for UFCF7H-15-3 Mobile Applications at UWE Bristol by **Group 7: Mohammad AlAbwah and Omar Abdelatty**. It brings three council service areas into one app (Parking, Streets and travel, and Housing) with a separate staff area for council officers.

Built with Kotlin, Jetpack Compose, Material 3 and feature-based MVVM.

**Demo video:** [Watch the video on OneDrive](https://uweacuk-my.sharepoint.com/:v:/g/personal/mohammad2_alabweh_live_uwe_ac_uk/cQpopgRsglAJRY9h-BOYygQaEgUDvd1FYnhkJYTkF2XjszF8ew) (under 8 minutes: an overview, then each of us demonstrates and explains our own code).

## Guide for markers

### 1. Run the app

1. Open the repository root in **Android Studio Otter 3 Feature Drop (2025.2.3), Panda 1 (2025.3.1), or another version supporting AGP 9.0**. This branch uses Android Gradle Plugin 9.0.1 and Gradle 9.1.0.
2. Install Android SDK 36 if prompted, and let Gradle sync.
3. Run the `app` configuration on an emulator (we used Medium Phone, API 36 and API 37).

Minimum Android version: 8.0 (API 26). Target and compile SDK: 36.

Build toolchain: Android Gradle Plugin 9.0.1 and Gradle 9.1.0, with built-in Kotlin and Compose compiler plugin 2.2.10. Use Android Studio Otter 3 Feature Drop (2025.2.3), Panda 1 (2025.3.1), or another release whose compatibility table includes AGP 9.0. The Gradle wrapper selects the project Gradle version; no global Gradle installation is required. JDK 17 is the AGP minimum; use a JDK supported by Gradle 9.1.0.

The builds, tests and lint checks run with this toolchain are recorded in the [toolchain compatibility check](docs/evidence/toolchain-compatibility/README.md).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

### 2. Sign in

| Role | Email | Password | What you see |
|---|---|---|---|
| Resident | resident@example.com | Resident-Demo-2026 | Home, Parking, Streets, Housing and Profile |
| Staff | admin@example.com | Admin-Demo-2026 | Separate staff area: Reports, Repairs, Analytics and Account |
| Guest | "Continue as guest" on the login screen | – | Public services; personal pages ask you to sign in |

These are fictional demo accounts stored on the device. Passwords are stored as salted PBKDF2 hashes.

### 3. Things to try

| Service | Where | What to try |
|---|---|---|
| Find parking | Parking → Find parking | Real Bristol City Council car parks: search, filter, automatically ordered by proximity, open details, get directions |
| Permit zones | Parking → Permit zones | Real council permit-zone boundaries; add your own permit and turn on the expiry reminder |
| Report a street issue | Streets → Report a street issue | Take a photo, type an address and watch the map pin move, submit, then open My reports |
| Clean Air Zone | Home (under Parking) or Streets → Clean Air Zone | Enter a number plate; real DVLA details need the optional backend (see below), and the official checker is always offered |
| Report a repair | Housing → Report a repair | Four steps: room, problem, up to three photos, appointment; then My repairs |
| Rent account | Housing → Rent account | Balance and history; turn on the rent reminder |
| Profile | Profile | Save a name, postcode and vehicle; Home, Parking, permits and the Clean Air Zone reuse them |
| Two-way service | Sign in as staff | Change a report's or repair's status, then sign in as the resident to see it updated |

### 4. Where the code is

All app code is in `app/src/main/java/com/example/mobileapplication/`, grouped by feature.

| Folder | What it contains | Built by |
|---|---|---|
| `ui/parking`, `ui/parking/permit`, `ui/maps` | Parking, permit zones, maps | Omar |
| `ui/streetissues` | Street issue reporting, camera, address-to-pin | Omar |
| `ui/dashboard` | Staff Reports (list and map) and Analytics | Omar |
| `ui/housing` | Repair wizard, My repairs, rent account and reminder | Mohammad |
| `ui/cleanairzone`, `domain/cleanairzone` | Clean Air Zone screen, plate validation, rules | Mohammad (DVLA lookup added by Omar) |
| `ui/home`, `ui/profile` | Home and Profile | Mohammad |
| `ui/auth`, `domain/auth` | Sign-in, password hashing, lockout, guest access | Mohammad |
| `ui/admin` | Staff area shell and staff Repairs | Mohammad |
| `ui/navigation`, `ui/shared`, `ui/theme` | Navigation, shared components, theme | Both |
| `data/local` | Room database (repairs and street reports) | Both |
| `data/remote` | Council car parks and permit zones, Postcodes.io, DVLA client | Omar |
| `data/repository` | Repositories for every feature | Owner of each feature |
| `vehicle-api/` | Small Node.js server that keeps the DVLA key out of the app | Omar |

Each screen follows the same pattern: the composable shows state, the ViewModel handles events and holds state in a `StateFlow`, and the repository reads and writes Room, DataStore or a network service. Exact file-by-file authorship is in the contribution mini report and in [contributions.md](contributions.md).

### 5. Tests

| Kind | Location | How to run |
|---|---|---|
| Unit tests | `app/src/test/` | `./gradlew :app:testDebugUnitTest` |
| Emulator (instrumented) tests | `app/src/androidTest/` | `./gradlew :app:connectedDebugAndroidTest` with an emulator running |
| Vehicle server tests | `vehicle-api/server.test.mjs` | `node --test vehicle-api/server.test.mjs` |

Final checks (10 December 2026, main after PR 21): 399 unit tests passed, 0 failed; `assembleRelease` builds; lint reports 0 errors and 107 warnings. One full `connectedDebugAndroidTest` run on a wiped emulator ran 64 cases: 53 passed, 11 skipped (they need live data, permissions or other apps) and 0 failed. The vehicle server's 2 tests pass (`node --test`). Details are in the [test plan](docs/test-plan.md#final-state--10-december-2026).

### 6. Documents

| Document | Location |
|---|---|
| Requirements | [docs/requirements.md](docs/requirements.md) |
| Design specification and mockups | [docs/design/ui-spec.md](docs/design/ui-spec.md), [docs/design/ui-mockups.png](docs/design/ui-mockups.png) |
| Design report | [docs/design/Bristol-City-Companion-Design-Document.pdf](docs/design/Bristol-City-Companion-Design-Document.pdf) |
| Contribution mini report and video link | [docs/Contribution-Mini-Report.pdf](docs/Contribution-Mini-Report.pdf) |
| Demo video | [OneDrive](https://uweacuk-my.sharepoint.com/:v:/g/personal/mohammad2_alabweh_live_uwe_ac_uk/cQpopgRsglAJRY9h-BOYygQaEgUDvd1FYnhkJYTkF2XjszF8ew) |
| Technical decisions | [docs/technical-decisions.md](docs/technical-decisions.md) |
| Ownership and scope | [docs/implementation-plan.md](docs/implementation-plan.md) |
| First-time user review (48 issues and fixes) | [docs/first-time-user-review.md](docs/first-time-user-review.md) |
| Final review (74 issues, all fixed) | [docs/final-review.md](docs/final-review.md) |
| Meeting notes | [docs/meetings/](docs/meetings/) |
| Screenshots and test evidence | [docs/evidence/](docs/evidence/), one folder per feature or check |
| Contributions and AI assistance | [contributions.md](contributions.md) |

The signed mini report with the video link is in [docs/Contribution-Mini-Report.pdf](docs/Contribution-Mini-Report.pdf). This copy leaves out our student numbers; the submitted zip has the full version.

The `tools/` folder holds the scripts we used to build the documents and package the submission. They rely on private local files, so they are not needed to build, run or test the app.

## Services and data

- **Parking:** Bristol City Council car parks (council map service, layer 180) with search, filters, automatic postcode or location proximity ordering and external directions. The council does not publish prices or live spaces, so these are shown as unknown.
- **Permit zones:** council permit-zone boundaries (layer 204), approximate postcode checks through Postcodes.io, official rules links, and locally saved permits with expiry reminders.
- **Streets:** local issue reports with up to three private photos, address search, an adjustable map pin, validation and status tracking.
- **Housing:** local repair requests with up to three photos, progress tracking, sample rent history and reminders.
- **Clean Air Zone:** real DVLA vehicle details through the optional backend, plus the official checker. Vehicle details do not decide a charge.
- **Home and Profile:** service navigation, saved name, postcode and vehicle, and resident and guest access controls.
- **Staff:** Reports, Repairs, Analytics and Account. Status changes are saved and shown in resident views. Staff cannot edit council parking records.

Council data, Postcodes.io, map tiles and address lookup need internet; the last good council data is saved for offline use. Reports, repairs, rent, sign-in and personal permits are demonstrations stored on the device: nothing is sent to the council and no payments are taken.

## Optional: real DVLA vehicle lookup

The Clean Air Zone screen can show real vehicle details through the small server in `vehicle-api/`, which holds the DVLA key so it never goes into the app. Setup is in [vehicle-api/README.md](vehicle-api/README.md). Without it, the app says the lookup is unavailable and still offers the official checker.

## Technology

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, Preferences DataStore, WorkManager, CameraX, Coil and osmdroid (OpenStreetMap). Library versions are in [gradle/libs.versions.toml](gradle/libs.versions.toml).
