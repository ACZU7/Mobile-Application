# Android build-tool compatibility

## Configuration under test

Verified on 9 December 2026, initially based on main commit `6762f46`. Mohammad's marker-guide update from `4b4eea7` was integrated before publication; it does not change app/backend or test source.

| Component | Previous configuration | Compatibility configuration |
|---|---|---|
| Android Gradle Plugin | 9.4.1 | 9.0.1 |
| Gradle wrapper | 9.6.0 | 9.1.0 |
| Kotlin / Compose compiler plugin | 2.2.10 | 2.2.10 |
| KSP | 2.3.6 | 2.3.6 |
| Compile / target SDK | 36 / 36 | 36 / 36 |
| Minimum SDK | 26 | 26 |

Only the AGP version and wrapper distribution/checksum change. Application, backend, dependencies, Room schemas and test source are unchanged. This is a build compatibility adjustment, not a return to the earlier application implementation.

AGP 9.0 supports built-in Kotlin 2.2.10; the version catalogue's Kotlin entry also selects the Compose compiler plugin. The Kotlin version printed by `gradlew --version` describes Gradle's embedded Kotlin and is not the application's compiler version.

## Executed build checks

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug :app:assembleDebugAndroidTest --console=plain
```

- Gradle 9.1.0 with the installed Android Studio JetBrains Runtime 25.0.3.
- Build successful; all 135 tasks executed.
- 345 unit tests passed, zero failures/errors/skips.
- Debug, unsigned release and instrumented test APKs generated successfully.
- Android lint passed. Existing compiler/resource warnings are not represented as zero warnings.

## Emulator regression

Installed the debug application and its test APK built by AGP 9.0.1, then ran:

```text
adb shell am instrument -w -r -e liveDataSmoke true com.example.mobileapplication.test/androidx.test.runner.AndroidJUnitRunner
```

Medium Phone API 37 emulator: 55 cases discovered, 47 passed, eight assumption skips, zero failures. Raw runner reported `OK (55 tests)` in 245 seconds; skipped cases are not passes. Coverage includes live Council parking and permit boundaries, map navigation, profile synchronisation/clearing, guest access, Streets and Housing flows, staff status changes, persistence and private photo handling. The missing-configuration DVLA fixture and special permission/camera/reboot fixtures remain conditional; this run does not newly certify a live DVLA response.

The pre-test DataStore/database backup was restored byte-for-byte and the compatibility build reopened with the original local records. Private backups and raw logs remain excluded from Git.

## Android Studio compatibility

Android's published table includes AGP 9.0 in Otter 3 Feature Drop (2025.2.3) and Panda 1 (2025.3.1). It does not imply compatibility with every older Android Studio release. The Gradle wrapper supplies the matching project Gradle version. AGP requires at least JDK 17; the selected JDK must also be supported by Gradle 9.1.0.

Build and emulator checks here do not establish a successful IDE sync on a separate machine or an actual older Android Studio installation. The receiving member should open the branch in their installed supported IDE, sync and run it before adopting it as the shared baseline.

Sources: [AGP 9.0 release notes](https://developer.android.com/build/releases/agp-9-0-0-release-notes), [Android Studio compatibility](https://developer.android.com/build/releases/about-agp), [built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin).
