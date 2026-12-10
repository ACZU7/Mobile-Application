# Final review verification

This evidence applies to `fix/review-regressions`, before peer review and merge. The [resolution record](../../final-review.md#follow-up-changes) retains Mohammad's original 74 findings and 31 text entries.

- 354 JVM tests and two vehicle-server tests passed.
- All 60 discovered Android cases were checked across three batches and focused reruns: 49 passed and 11 fixture-dependent cases skipped in the default configuration.
- Six layout configurations passed two checks each: compact portrait and landscape, wide landscape, a tablet-sized viewport, font scale 2.0 and dark compact landscape.
- 8 additional opt-in test invocations passed. They exercise live council parking, pin selection, gallery/directions and granted/denied permissions, including camera Settings return.
- Debug and unsigned release builds passed. Lint: 0 errors, 103 warnings.

Machine-readable results: [build summary](build-summary.json) and [device cases](device-results.json). APK SHA-256 values identify the local build outputs; APKs and private API configuration are not committed here. Screenshots use synthetic test profiles and reports.

Environment: Android API 37 emulator, density 420 dpi. Viewport sizes are pixel overrides; the tablet-sized check is not a physical tablet. The original emulator data and display settings were restored after testing. A system emulator crash was recovered before the successful verification runs.

The default skipped cases require opt-in fixtures. The additional runs cover live parking and external/permission fixtures separately; they are not added to the default suite's distinct-case total. Physical-device and spoken TalkBack testing, a real valid-registration vehicle response, reboot reminder delivery and waiting until a future scheduled notification arrives are not claimed.

[Camera after returning from Settings](camera-settings-return.png) confirms the permission change is applied. A Google Maps not-responding dialog from the external navigation check was dismissed before this successful final test.
