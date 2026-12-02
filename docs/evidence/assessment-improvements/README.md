# Assessment improvement verification - 2 December 2026

This records actual Codex-operated checks of the working source based on `e646ede`. It is not human peer approval, a signed contribution agreement, a push/merge, or a coursework submission. The original design PDF was preserved privately before the later user-authorised design revision. The submission now contains the revised design.

> Historical checkpoint: the newer integrated three-photo/schema-v3 build is verified in [template-alignment](../template-alignment/README.md). The single-photo description and test counts below describe the earlier build.

## Changes

- Repair Photos step now supports optional CameraX capture/system-gallery import, removal and private attachment storage. The existing nullable `imageUri` column is used; no database migration is required. Saved photos appear in confirmation, progress and staff repair cards.
- Street reports can request device location explicitly. The form map and repository use those coordinates; a failed or refused request leaves the existing pin usable. Editing the address label alone does not move it. Coordinates are checked before storage.
- Shared repair previews show loading/unreadable-file states. Picker imports are capped at 20 MB, reject invalid image contents, clean failed copies and use unique filenames. Deletion remains restricted to the private photo directory.
- Backup and device-transfer rules exclude the private files, databases and preferences that hold reports/photos/profile/session/permit information. On-device persistence remains enabled; no live Council upload is implemented.
- The mini report now reflects current Home/Profile/authentication/staff work, current tool versions and the separately acknowledged AI-assisted final enhancements. The generator, rehearsal guide and package script are updated. The package uses the replacement PDF and includes new uncommitted source files.

## Results

| Check | Actual result |
|---|---|
| JVM regression suite | 289 tests, zero failures/errors/skips. Includes retaining a repair photo after a failed save and retry, attachment removal, coordinate persistence and invalid-coordinate rejection. |
| Debug/release builds | `assembleDebug` and `assembleRelease` passed. The release APK is unsigned; the assessment deliverable is the Android Studio project. |
| Lint | `lintDebug` passed: 53 warnings, zero errors. Warnings are not claimed to be resolved. |
| Default device invocation | Gradle succeeded. Raw XML contains 22 cases: 16 executed passes and 6 unmet-fixture assumption exceptions. This toolchain serialises those assumptions as failure elements rather than skipped elements. `default-raw-results.xml` is retained unchanged; it must not be called 22 passes or zero XML failures. |
| Explicit fixture runs | Six further distinct cases passed with setup: real system-gallery import/removal, Maps hand-off/no-handler fallback, street CameraX capture/removal, permitted location sorting, camera/location/notification denial fallbacks, and reminder retention/cancellation across reboot. The reminder fixture also passed both enable and verification phases around an actual emulator reboot; verification confirmed the scheduled job persisted and cancellation worked. Across default and explicit fixtures, all 22 distinct cases were executed successfully. |
| Focused integration/persistence | 12 cases passed across the separately retained photo UI, admin repairs, Home/Profile, staff reports/parking, Housing/CAZ, Room reopen/migration/image-copy, and Street GPS classes. These overlap the default cases; do not add them to the distinct total. |
| Responsive | The two new UI cases passed again with tablet dimensions, landscape, 150% font and dark mode. This is the same emulator, not another physical device. Normal display settings were restored. |
| Mini report | Final generated DOCX rendered to three pages; every page visually inspected. Both signatures, Group ID, Mohammad's number and the video remain human inputs. |

Primary device: `Medium_Phone_API_37.0`, Android API 37, x86_64. Normal display 1080 x 2400 / 420 dpi. Responsive setup used `wm size 1600x2560`, density 240, `user_rotation 1`, font scale 1.5 and night mode. Captures show the actual configuration, not separate-device coverage.

## Reproduction

Build/unit/lint:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease lintDebug
```

Run device classes one at a time and retain each XML immediately. On this machine the command-line comma list selected only its first class, so a comma list is not evidence that all named classes ran.

```powershell
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.StreetPersistenceTest'
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.AssessmentImprovementsUiTest'
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.StreetLocationUiTest'
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.ExternalFlowUiTest' '-Pandroid.testInstrumentationRunnerArguments.externalFlows=true'
```

Other focused classes: `AdminRepairsUiTest`, `HomeProfileIntegrationTest`, `DashboardUiTest`, `PhaseFourSharedServicesTest`. The GPS regression installs a test GPS provider with a known 51.47 / -2.52 position and removes it in `finally`; it does not claim real-world GPS accuracy. Test reports have unique fictional descriptions so old fixture records cannot satisfy the assertions. Emulator camera scenes are synthetic.

For PhaseFourUiTest fixture methods, target `com.example.mobileapplication.PhaseFourUiTest#METHOD`. Use `permissionMode=allowed` for `cameraCaptureAndRemoval` and `permittedLocationSortsResults`. For `deniedPermissionsKeepCoreFlowsUsable`, revoke camera/fine/coarse/notification permissions and set their user-fixed flags, then use `permissionMode=denied`. Clear those flags and restore the prior permission state afterwards. The actual run's results are retained separately.

## Evidence and boundaries

The XML files are unmodified test output. Phone screenshots 01-04 and the `responsive/` screenshots show the repair photo, saved details/progress and location action. Earlier failing test harness runs were corrected: an appointment label used the wrong dash, and a reused report description matched an older fixture. Final assertions use resource text or unique fixture IDs.

Natural future reminder delivery, physical camera/flash, TalkBack, Arabic translation, independent physical-device coverage and live Council services are not newly verified. Source/settings backup exclusions were inspected and linted; no cloud backup/restore operation was performed. No fabricated video, student signature, contribution agreement or assessment mark is supplied.

## Design revision

At the later explicit request, the design was revised against current source and verified primary sources. It includes 24 labelled refined wireframes, current navigation/recovery states, original and refined composites, responsive intent, icon studies, acceptance criteria and author-date references. Original mockups and the prior PDF are preserved; refinements are dated after implementation. The generator is `tools/build-design-document.py`; the editable Word source accompanies the final PDF locally. Both students must review the attribution and the final package.

## GitHub review boundary at the earlier checkpoint

Superseded by the integrated template-alignment build: Mohammad's branch is now reconciled on the assessment branch. The paragraph below records the earlier state.

The assessment updates are proposed separately on `feature/assessment-finalisation`. A fresh remote check found Mohammad's unmerged `docs/final-cleanup` branch, including a three-photo repair schema and launcher-icon changes. This review branch is based on main and does not claim to integrate those later changes. Reconcile the overlapping repair-photo implementations before merging either branch. The public design omits student identifiers; identified documents and ZIPs remain local. The retained after-reboot screenshot comes from Gradle's additional test output; the enable phase is evidenced by its passing XML.
