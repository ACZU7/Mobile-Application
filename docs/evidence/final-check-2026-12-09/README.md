# Final app check - 9 December 2026

The app passes the applicable automated checks described below. The submission documents/package are not yet signed off. No commit, push, merge or coursework upload was performed. Existing unrelated working changes were preserved.

## Verified results

- Debug and unsigned release APK builds succeeded. Fresh lint completed with zero errors and 74 warnings (including dependency/update suggestions, unused resources and style recommendations). These warnings were not suppressed.
- 308 JVM unit tests: zero failures/errors. Two Node backend tests passed.
- 29 distinct applicable instrumented tests passed across the main run and targeted reruns. This includes resident Home/Profile/navigation, staff report/repair status changes and route separation, Housing photo submission/progress, Street validation/GPS/persistence/private imports, Room migrations, real Council parking search and marker navigation, live permit boundaries and zone dialogs, DVLA not-found handling without invented charge results, gallery import/removal and external Maps/no-handler fallback.
- Four additional executions passed with simulated tablet size 1600x2560, density 240, landscape, dark mode and font scale 1.5: Home/Profile navigation, repair camera/persistence/progress, parking search and Street form. Original physical phone size 1080x2400, density 420, font, rotation and night settings were restored.
- DVLA key scan: no matches in submission-eligible project files or decompressed contents of either APK. The backend key stays in the private external file; the client uses a separate pilot token in ignored local properties.
- Reviewed exported phone screenshots for Home, Council parking search and repair photo progress against the approved design/spec refinements. This is representative review, not a pixel-by-pixel audit of every screen.

## Fixes and result interpretation

Fresh lint found missing includeSubdomains attributes on the three debug-only loopback domains. They now explicitly use false, preserving loopback-only cleartext exceptions.

Updated obsolete regression expectations for the removed staff Parking editor, fictional car parks, location-dependent parking heading, sample permit heading and sample CAZ charge outcomes. The parking navigation fixture now selects All after checking EV filtering; selecting EV twice did not clear that filter. Updated the external directions test to use a real Council car park. No feature screen layout or teammate implementation was changed during this check.

The retained main live-service run contains 25 passes, two old-heading failures and eight assumption skips. The navigation/external rerun verified the Home/Profile correction and both external flows, but exposed the EV fixture issue. The final dedicated parking navigation rerun passes after that correction. Together these establish 29 distinct passing cases. Do not describe either earlier raw run as a clean single-suite run.

Six cases remain unexecuted for their specific fixture: missing-backend message, unconfigured saved-profile scenario, denied-permission journey, explicitly allowed street-camera controls, explicitly allowed parking GPS sort and permit reminder reboot. Camera capture and Street GPS are covered by other executed tests; that does not establish these six cases. This runner can serialize assumptions as XML failures; raw instrumentation status -4 is a skip, not a pass. Fresh physical-device, TalkBack, real-world GPS accuracy and natural future notification delivery were not tested. Earlier evidence does not become a new result.

## Submission blockers and limitations

1. The 2 December design PDF and contribution report need review/update for the later Council parking/permit APIs, Postcodes.io personalisation, DVLA local backend, removed staff parking editor and current test totals. The report generator still describes all Council records as samples and staff parking as present. The rehearsal guide was corrected during this check, but the Word/PDF deliverables were not regenerated or signed.
2. Confirm the Group ID and both student identifiers, review attribution/AI acknowledgement, obtain both genuine signatures and complete/check the group video under eight minutes. Then regenerate and inspect each student's correctly named final ZIP. Existing review archives are not final submissions.
3. DVLA works through a local backend and ADB reverse. Credentials and local.properties are intentionally excluded from the package. A marker/fresh checkout needs the documented private setup to use DVLA; no hosted backend exists. Release HTTP is not permitted. Council maps/parking/permit data need internet for fresh responses. Housing, Streets submissions, rent and personal permits retain local demonstration boundaries; DVLA details do not determine an official CAZ charge.
4. Current working source includes uncommitted/untracked files. The packaging script includes these, but an older ZIP or Git checkout may omit recent work. Peer review, merge and individual upload remain separate actions.

## Evidence

- final-recheck-build.log: successful debug/release/lint/test-APK build.
- final-device-tests.txt: main live-data run, including superseded failures and actual skips.
- final-navigation-external.txt: navigation/external run; its parking filter failure is superseded by the next result.
- final-parking-navigation.txt: corrected parking/details/permit navigation passes.
- final-responsive-tests.txt: four responsive checks pass.

The private .tooling directory retains initial logs, original display settings and exported screenshots. Unit results remain under app/build/test-results/testDebugUnitTest. Commands used Gradle build/test/lint tasks and adb shell am instrument with liveDataSmoke=true or externalFlows=true as appropriate. Agent-operated tests do not constitute the students' peer approval or proof of their understanding.
