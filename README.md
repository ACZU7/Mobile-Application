# Bristol City Companion

Native Android pilot for UFCF7H-15-3 Mobile Applications, UWE Bristol. Built with Kotlin, Jetpack Compose, Material 3 and feature-based MVVM.

## Services

- **Parking:** Bristol City Council car park locations, search and filters, OpenStreetMap pins, postcode/device-distance sorting and external directions. Live availability and tariffs are not supplied.
- **Permit zones:** Council boundaries and selected-zone details, approximate postcode checks, official rules links, locally saved permits and expiry reminders.
- **Streets:** local issue reports with up to three private photos, address search, an adjustable map pin, validation and status tracking.
- **Housing:** local repair requests with optional photos, progress tracking, sample rent history and reminders.
- **Vehicle details:** real DVLA lookup through a separately configured backend, plus the official Clean Air Zone checker. Vehicle details do not determine charge liability.
- **Home and Profile:** service navigation, local profile details, saved postcode/registration and resident/guest access controls.
- **Staff:** separate Reports, Repairs, Analytics and Account tabs. Status changes are saved locally and reflected in resident views. Staff cannot edit Council parking records.

Council parking and permit feeds, Postcodes.io, map tiles and address lookup require internet for fresh results. Reports, repairs, rent, sign-in and personal permit records remain local demonstrations; the app does not submit Council reports, take payment or access tenancy accounts.

## Build and run

Open the root folder in Android Studio with Android SDK 36 and a JDK compatible with the checked-in Gradle configuration. Sync and run the app module. Minimum Android API: 26; target/compile API: 36.

Build toolchain: Android Gradle Plugin 9.0.1 and Gradle 9.1.0, with built-in Kotlin and Compose compiler plugin 2.2.10. Use Android Studio Otter 3 Feature Drop (2025.2.3), Panda 1 (2025.3.1), or another release whose compatibility table includes AGP 9.0. The Gradle wrapper selects the project Gradle version; no global Gradle installation is required. JDK 17 is the AGP minimum; use a JDK supported by Gradle 9.1.0.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

DVLA setup is documented in [vehicle-api/README.md](vehicle-api/README.md). Credentials belong on the backend and are excluded from Git. Fresh checkouts display an unavailable message until the optional backend is configured.

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Resident | resident@example.com | Resident-Demo-2026 |
| Staff | admin@example.com | Admin-Demo-2026 |

Guest access is available from Login. These fictional accounts are local to the pilot. Passwords are stored as salted PBKDF2 hashes.

## Project documentation

- [Ownership and implementation](docs/implementation-plan.md)
- [Design specification](docs/design/ui-spec.md) and [design report](docs/design/Bristol-City-Companion-Design-Document.pdf)
- [Technical decisions](docs/technical-decisions.md)
- [Testing](docs/test-plan.md)
- [Contributions and assistance](contributions.md)
- [Assessment packaging](docs/submission/README.md)

Room stores repairs and street reports; DataStore stores local profile, permit and session settings. CameraX, Coil, WorkManager and osmdroid support device features. Historical test evidence is dated and applies to the version tested.
