# Template-aligned integration verification - 2 December 2026

Codex-operated checks of the integrated assessment branch, including Mohammad's `docs/final-cleanup` history. This supersedes the earlier single-photo/schema-v2 checkpoint. It is not human peer approval, a mark guarantee or a coursework submission.

## Changes checked

- Report loads the supplied Design Report Template and retains its ordered required headings and section geometry. All prompts/example content are replaced. The original template's SHA-256 remains `62ecb972c31e2d2216546427aecba4a63425e159b0187d6c5e243c403e81ac69`.
- Three optional repair photos and schema-v3 migration from Mohammad's branch are integrated with bounded private imports, save-failure recovery and shared loading/error previews. Preview labels now remain accessible even if an attachment cannot be read.
- Parking search resolves local name/address/area/type strings, combines terms with filters, preserves distance ordering, provides clear/empty states and dismisses the keyboard through its Search action.
- Actual bridge launcher/notification assets are retained. The report removes unsupported translated Settings/live-service promises and explains the supported original design refinements. Current scope and design decisions are recorded in [the implementation plan](../../implementation-plan.md) and [technical decisions](../../technical-decisions.md).

## Actual results

| Check | Result / retained evidence |
|---|---|
| JVM tests | 299 tests, zero failures/errors/skips; includes photo serialization, migration-related model rules, failed-save recovery and parking search/filter regressions. |
| Debug and release | `assembleDebug` and `assembleRelease` passed. Release APK is unsigned; submit the Android Studio project as required. |
| Lint | `lintDebug` passed, 51 warnings and zero errors. Warnings are not claimed resolved. |
| Default device suite | Gradle succeeded; 20 executed passes out of 26 cases. Six unmet-fixture assumptions are serialized as failure elements by this runner, so raw XML is not described as zero failures: `default-raw-results.xml`. No actual assertion failure remains in that run. |
| Final phone journeys | Three executed passes: real repair CameraX image saved/displayed, Street location action and search clear/no-match/name results. `app-journeys.xml`, screenshots 01-06. Search checks assert visible results after the keyboard action. |
| External picker/directions | Two executed passes with explicit `externalFlows=true`: real system picker/private image copy/removal; external Maps and forced no-handler fallback. `external-flows.xml`. Camera consent is granted explicitly because refusal is a different fixture. |
| Larger responsive configuration | Three executed passes at simulated 1600x2560/240dpi, landscape, dark mode, font scale 1.5: `responsive-results.xml`. The final keyboard/visible-results regression passed separately: `responsive-search-results.xml` (one executed pass). This is the same emulator, not an independent tablet or physical device. |
| Persistence/migrations | Default executed cases pass v1-to-v3 and v2-to-v3 upgrade, preserving legacy repair/photo and street data; Room reopen and readable private imports also pass. Three-photo add/limit/remove and confirmation labels pass. |
| Earlier permission/reboot fixtures | Separate granted/denied camera/location/notification and actual reboot/cancellation runs are retained in [the earlier checkpoint](../assessment-improvements/README.md). They were executed on that earlier build, not newly represented as rerun on this integration. Natural future delivery remains unverified. |
| Documents | All 21 design pages and three mini-report pages rendered/inspected. No overflow-only pages remain. Public design pages 2-21 render identically to private; public cover omits student numbers. Required heading order, template geometry, replaced prompts and original-template checksum checked. |

The first full integration run exposed a missing label on unreadable photo previews; it was fixed, and the full suite rerun successfully. The first external-picker fixture lacked explicit camera permission; fixture setup was corrected and both external cases passed. Earlier failed runs are not counted as passes.

## Reproduce

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease lintDebug --offline
.\gradlew.bat connectedDebugAndroidTest --offline
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.AssessmentImprovementsUiTest'
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.mobileapplication.ExternalFlowUiTest' '-Pandroid.testInstrumentationRunnerArguments.externalFlows=true'
```

Use the documented permission/reboot fixture setup from the earlier checkpoint for those special cases. Screenshots are binary exports from the app-private test evidence directory, validated as PNGs; no shell error text is renamed to an image. The emulator is restored to its normal phone configuration afterwards.

No new TalkBack, independent physical-camera/flash, real-world GPS accuracy, natural future reminder-delivery or cloud backup/restore claim is made. English is supported; no language-switching feature or translated-language test is claimed. Both students must review the AI-assisted changes, confirm attribution and explain the work themselves.
