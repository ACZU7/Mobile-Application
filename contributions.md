# Contributions record

Update this file throughout the project. The final mini report should refer to the evidence here and be agreed/signed by both group members.

## Ownership

| Owner | Primary responsibilities |
|---|---|
| Omar Abdelatty | Admin/Staff dashboard, Parking finder, filters, car-park details/directions, street issue report, street-report status, parking permit reminder. |
| Mohammad AlAbwah | Home dashboard, Profile, Housing repair report/progress, Clean Air Zone checker, rent account/reminder, local data persistence for their features. |
| Omar Abdelatty + Mohammad AlAbwah | Navigation Compose integration, theme/design components, integration, testing, design document and video. |

Ownership clarified by Omar on 25 November 2026: Home and Profile belong to Mohammad; Admin belongs to Omar.

**Current state (2 December 2026, supersedes earlier placeholder notes below):** Mohammad's full Home dashboard and Profile were merged in PR #8 (25 November). Mohammad's local login with guest, resident and admin roles was merged directly into `main` on 26 November with Omar's agreement. Since PR #10 (merged 1 December), an admin who signs in gets a separate admin section with its own bottom tabs (Reports, Repairs, Parking, Analytics, Account). Omar's staff Reports, Map, Analytics and Parking features were moved into those tabs unchanged; Mohammad added the admin shell, the Repairs (housing management) tab and repair counts on Analytics. The "Profile is only a placeholder" and "Admin is reached through Profile → Admin dashboard" statements further down describe the app on 25 November and are no longer true.

## Contribution log

Main checkpoint (2026-11-25): at Omar's explicit request, PR #7 was merged into `main` at `c7f48b3`. The local main checkout was updated without including local IDE-setting changes or private submission documents. Post-merge unit tests, debug/release builds and lint passed. This supersedes earlier merge-pending statements, without claiming human peer approval. Mohammad's separate Home/Profile feature branch was not merged; the minimal Profile → Admin entry remains as the agreed integration placeholder.

Final handover (2026-11-25), Omar scope with coding-agent assistance: completed the approved Admin/Staff dashboard. The agent-created Home/Profile implementation was removed at Omar's request; the original Home placeholder is restored and Admin is reached through the minimal Profile placeholder. Staff filters/maps/counts and Room-backed status changes share the resident reports flow. Added locally saved parking sample edits (spaces, hourly price, EV flag and category), validation and resident finder/details refresh. Fresh system-gallery testing exposed and fixed navigation off the main thread after a successful photo copy. Added storage/error/update tests, real gallery/Maps checks, responsive Admin evidence and Android CI workflows. Current records show 197 unit tests with no failures, successful debug/release builds and lint with 52 warnings/no errors; core device XML has 9 passes and 6 configured skips, external checks separately pass 2/2 and responsive Admin check passes 1/1. Prepared a local unsigned mini report, design review copy, timed video guide and packaging script; no human review, signature or recording is claimed. See [final evidence](docs/evidence/finalization/README.md). Generated assessment identifiers/documents remain local rather than published to this public repository.

Phase 4 follow-up (2026-11-22), Omar Abdelatty feature; coding agent operated the API 37 emulator: locally combined Mohammad's existing Phase 3 branch in merge `7f21003`, preserving its authored history. Added persistent Street Reports in the shared Room database (schema 2 and migration preserving Housing), save-error recovery and main-thread confirmation navigation. Fixed short landscape Parking/permit layouts using adjacent panels, updated the on-device data disclaimer, and corrected Compose density access in the permit map. Combined debug/release builds and lint pass; 194 unit tests have zero failures/errors. Device verification covers Room reopen/migration, core Parking/Streets/rent navigation, Housing repair/progress, CAZ prototype outcomes, large-font/dark mode, simulated tablet size, RTL, landscape/offline, permission denial, camera capture/switch/removal, location sorting and reminder persistence/cancellation after reboot. See [Phase 4 evidence, limits and walkthrough preparation](docs/evidence/phase4/README.md). PR #5 is merged at `1887c29`; this supersedes its historical pending-merge statements, not the need for review of this new combined branch. No peer approval or merge of the Phase 4 branch to main is claimed.

Phase 4 started on 2026-11-22 from merged `main` commit `1887c29` (PR #5), on `feature/phase-4-verification`. Omar's baseline build, test task and lint check succeeded; existing test XML records 154 tests and zero failures (test task up to date). No emulator was connected, so final UI/device verification remains outstanding. The final-verification backlog, including the Street Report persistence gap and pending Mohammad Phase 3 integration, is recorded in `docs/test-plan.md`. No new peer approval is claimed.

| Date | Owner | Work completed | Files/PR/commit evidence | Reviewed by |
|---|---|---|---|---|
|  | Omar Abdelatty |  |  |  |
| 2026-10-24 | Omar Abdelatty | Redesigned Parking to approved mockup screen 3: local Compose map illustration, fixed teal/coral pins, four category/EV filter chips, settings for type/area filters, location fallback and rounded sample-results sheet linked to details. Added six finder tests; all 52 unit tests and debug build passed. Manually checked map controls, details, Back and empty-state handling on API 37 emulator. | [Parking feature branch](https://github.com/ACZU7/Mobile-Application/tree/feature/parking-finder); PR pending. [Map test record and screenshots 06–10](docs/evidence/parking/README.md#static-map-redesign--2026-10-24) | Pending |
| 2026-10-24 | Omar Abdelatty | Phase 1 Parking Finder: fictional sample `CarPark` model, eight in-memory locations, type/area filters, graph-scoped `ParkingViewModel`, list/details screens and Directions fallback; integrated Parking navigation. Added 12 Parking unit tests. All 46 unit tests and debug build passed. T03 exercised on the running API 37 emulator via ADB; five screenshots retained. | Branch `feature/parking-finder`, based on Housing branch by agreement; implementation recorded on this feature branch, no PR created. [Test and screenshot evidence](docs/evidence/parking/README.md). PR reference pending. | Pending |
| 2026-11-26 | Mohammad AlAbwah | Admin section and housing repair management. When an admin signs in, the app shows a separate admin section with its own bottom tabs (Reports, Repairs, Parking, Analytics, Account); residents and guests keep the resident tabs. Omar's staff features were moved into the Reports, Parking and Analytics tabs without changing their behaviour. New Repairs tab: every repair request from Room with filters by status and room, and a status update (Submitted, Appointment booked, Repair in progress, Completed) that the tenant then sees in My repairs and on the progress screen. Repair counts added to Analytics. Fixed a crash on Sign out from the admin section. 284 unit tests and 17 instrumented tests pass, including the new `AdminRepairsUiTest`. | PR #10 (merged 2026-12-01 by Omar): `d0178bd`, `77c0310`, `091d469`, `ec80420`, `99f02c1` | Omar Abdelatty (merged PR #10) |
| 2026-11-26 | Mohammad AlAbwah | Login with guest, resident and admin access (mockup 1). Two fictional demo accounts whose passwords are stored only as salted PBKDF2-HMAC-SHA256 hashes and compared in constant time; session saved with DataStore and excluded from backup; 30-second block after 5 wrong passwords; field errors and one general message for wrong credentials. The app opens on Login when signed out; Profile shows the signed-in account and Sign out; only admins can open admin screens (`RouteAccess`). Also renamed the app to the agreed name "Bristol City Companion" everywhere (`2aceb36`). | Merged directly into `main` on 2026-11-26 with Omar's agreement: `0e73c3c`, `c76876a`, `cc43fb2`, `67240c9`, `6ad1a4a`, `bb9d1c6`, `2aceb36` | Omar Abdelatty (agreed verbally; no PR) |
| 2026-11-25 | Mohammad AlAbwah | Home dashboard (mockup 2) and local demo Profile. Home: bridge header, time-of-day greeting with the profile name, search that filters six service tiles, each opening the right screen in its tab, and a "Your latest repair" card. Profile: name, email, postcode and saved vehicle stored with DataStore (excluded from backup), with validation, a demo notice and "Clear my data". The CAZ checker offers "Check my saved vehicle". The app-wide top bar was removed (every screen draws its own). Fixed the plate field losing letters while typing. | PR #8 (merged 2026-11-25 by Omar): `19bdb8a`, `dd37b1d`, `15cd970`, `00099c1`, `283d7e1`, `f2a2a9f`, `ee6152f`, `1d89d12`. Evidence: [PR #8 integration](docs/evidence/pr8-integration/README.md) | Omar Abdelatty (merged PR #8) |
| 2026-11-19 | Mohammad AlAbwah | Phase 3 rent account and persistence. Day 1: Room database for housing repair requests (repairs survive closing the app); Housing home screen and My repairs list; sample `RentAccount` model, `RentRepository` and `RentViewModel`; rent account screen from mockup screen 10, labelled as sample data, with "Pay rent" explaining that no payment is taken. Day 2: "Remind me before rent is due" switch (styled like the permit reminder in mockup screen 4); notification permission asked only when the switch is turned on, with the switch turned back off and an explanation if refused; the switch setting saved with Preferences DataStore; a WorkManager reminder 3 days before the sample next payment (09:00), cancelled when the switch is turned off, whose notification says it is sample data; reminder timing in plain Kotlin (`RentReminderTiming`); a debug-only "show test reminder now" button (not in release builds). DataStore 1.1.7 and WorkManager 2.10.3 added with the same names and versions as PR #5; the notification permission helper is kept in `ui/housing` until PR #5 is merged, then the two can be combined. 16 new unit tests (7 reminder timing, 9 reminder ViewModel); all 151 unit tests, the debug build and the release build pass. QR02, QR03 (Housing repairs) and T10 (rent reminder) passed on the Medium Phone API 36.1 emulator. | PR #6 (merged 2026-11-22). Day 1 (2026-11-11): `917fec9`, `05fa3bd`, `214ffa3`, `fa32db4`, `0a579a8`. Day 2 (2026-11-19): `60f75e9`, `efb878e`, `a0a3cea`, `45d8457`, `970d6b9`, `a76e53d`, `246e509`, plus the test-plan and contributions update. Evidence: QR02, QR03 and T10 in `docs/test-plan.md`; screenshots in `docs/evidence/rent-account/` | To confirm (PR #6 merged by Mohammad) |
| 2026-10-31 | Mohammad AlAbwah | Phase 2 Clean Air Zone checker (tasks 1–7): `CazCheckResult` model, prototype `CazRulesEngine` and six fictional sample vehicles with make and model; `RegistrationValidator` for empty/invalid input; `CleanAirZoneViewModel`; checker screen matching mockup screen 8 (bridge illustration, yellow plate with GB strip, result card for no charge / charge / unknown, vehicle details, prominent prototype statement, "Use the official checker" button with a no-browser fallback). Also hid the app-wide top bar on the housing screens. Unit tests for the rules, validator, repository and ViewModel (including the official-checker fallback); all 99 unit tests and the debug build pass. T08 passed. | PR #4 (merged 2026-11-03 by Omar). Day 1 (2026-10-28): `ef90b15`. Day 2 (2026-10-29): `ccd1466`, `0eb82a5`, `5641f74`, `6bb295d`, `6bfe967`. Day 3 (2026-10-31): `b4b38c0`, `b1ba7ba`, `5404385`, `f6a940a`, `d727c13`, `bc4d30c`, `7469243`. Evidence: T08 in `docs/test-plan.md`; screenshots in `docs/evidence/clean-air-zone/` | Omar Abdelatty (merged PR #4) |
| 2026-10-22 | Mohammad AlAbwah | Phase 1 housing repair slice: `RepairRequest` model and housing enums; in-memory `RepairRepository` with reference generator; `HousingViewModel` with form validation; repair form, confirmation and progress screens; housing navigation graph; restyle to the approved UI design (theme tokens, shared components, 4-step wizard). Unit tests for repository, validator, ViewModel and progress steps. T06 and T07 passed. | Commits `7146680`, `75dcc84`, `7beee67`, `d6c903c`, `a78f618`, `dd23141`, `6514d84`, `4a4bc79`; PR #1; evidence in `docs/evidence/housing/` | Omar Abdelatty (approved PR #1) |

## Environment record

| Item | Value |
|---|---|
| Android Studio version | 2026.2.1 (AI-262.9437.185.2621.16467767), bundled OpenJDK 25.0.3 — as recorded in `docs/evidence/finalization/README.md`; Mohammad to confirm his own copy |
| Android Gradle Plugin | 9.0.1 |
| Kotlin version | 2.0.21 |
| Gradle wrapper | 9.1.0 |
| Compose BOM/version | 2024.09.00 (Material 3, Navigation Compose 2.9.5) |
| Compile SDK | 36 |
| Minimum SDK | 26 (Android 8.0) |
| Target SDK | 36 |
| Primary emulator/device | Medium Phone API 36.1 (Mohammad) and Medium_Phone_API_37.0, 1080 × 2400 / 420 dpi (Omar) |
| Secondary test device/emulator | Simulated tablet size 1600 × 2560 / 240 dpi on the API 37 emulator (not a separate device); no physical device tested |

## Omar Abdelatty ? Phase 2 Street Issues, 2026-10-30

Implemented on `feature/street-issue-report` from main `1315c4b`: fictional StreetReport model/enums, in-memory repository and unique references, StateFlow ViewModel and validator, coral category selection, description counter/errors, photo placeholder, static sample map with editable label, local confirmation/disclaimer, My Reports filters/empty state and status timeline. Integrated the nested Streets graph while retaining bottom navigation; Housing and Clean Air Zone files are unchanged.

Actual verification: `./gradlew.bat test` BUILD SUCCESSFUL (67 tests, zero failures/errors; 15 new Street Issues tests); `./gradlew.bat assembleDebug` BUILD SUCCESSFUL. Evidence location: [docs/evidence/streetissues/](docs/evidence/streetissues/README.md). ADB found no connected emulator/device, so manual UI acceptance, screenshots, navigation checks and accessibility/device-size checks remain pending. Peer review pending. No PR created automatically.

## Omar Abdelatty ? Phase 2 emulator verification follow-up, 2026-10-30

On `feature/street-issue-report`, completed T04/T05 local reporting checks and FR05 status/filter/empty-state checks using the API 37 phone emulator through ADB. Verified edited sample location, references SR-2026-0004/SR-2026-0005, disclaimers, Back, Report another issue, tab restoration and Home/Parking/Housing navigation smoke checks. Checked Streets at 150% font scale, landscape, dark mode, actual forced RTL, and a simulated tablet display (1600 x 2560 / 240 dpi on the same API 37 emulator), including draft retention on rotation. The separate API 29 tablet AVD stayed offline; no independent tablet/OS result is claimed.

Fixed two issues found visually: disclaimer punctuation and My Reports selected filters (existing teal theme tokens). Final `./gradlew.bat test assembleDebug`: BUILD SUCCESSFUL in 3s; 67 unit tests, zero failures/errors. Captured 31 unedited screenshots and updated [evidence and verification record](docs/evidence/streetissues/README.md). This supersedes the earlier pending-manual note for the checks above. Human peer review remains pending; Housing and Clean Air Zone files were preserved.

Handover: [PR #3 - Implement Phase 2 street issue reporting flow](https://github.com/ACZU7/Mobile-Application/pull/3), commits `faf9614` and `f748146`. Open for human peer review; no merge or approval performed.

## Omar Abdelatty — Phase 3 directions and location sorting, 2026-11-09

On `feature/parking-directions-location`, branched from `main` at `9b78c5f`:

- **Directions.** Replaced the Phase 1 directions fallback with a confirm-then-open Google Maps intent. If Maps isn't available, it tries a `geo:` link, then a browser. If none can open, a "Directions unavailable" message is shown.
- **Location sorting.** Added on-request location permission (coarse or fine) and a one-off position read through `LocationManager`. The list sorts by haversine distance, and the order survives filter changes.
- **Failure states.** Added explanations for permission denied and location unavailable.
- **Tests.** Added 10 Parking unit tests.

Two bugs were found on the emulator and fixed: a stale cached position, and the list not scrolling to the nearest result after re-sorting.

Verification: `./gradlew.bat test assembleDebug` BUILD SUCCESSFUL, with 126 tests and zero failures. T02 and the T03 directions check passed on the API 37 emulator. Evidence: [parking screenshots 11–17](docs/evidence/parking/README.md#phase-3-directions-and-location-sorting--2026-11-09). Only Parking files, `parking_strings.xml` and the manifest location permissions were changed; Housing, Clean Air Zone, Streets and the shared theme are unchanged. Peer review is pending.

## Omar Abdelatty — Phase 3 resident's permit and reminder, 2026-11-09

On `feature/parking-directions-location` (PR #5), alongside the directions and location work:

- **Screen.** Built the permit zone checker from mockup screen 4: an illustrated zone map, a zone result card, a resident's permit card, the reminder switch, and the sample disclaimers. It is opened from Permit zones in the Car park finder.
- **Storage.** Stored the sample permit and reminder choice in Preferences DataStore. This changes the agreed design (Room) and is recorded in `technical-decisions.md` for Mohammad to confirm.
- **Reminder.** A WorkManager reminder is set 14 days before expiry. Notification permission is asked only when the switch is turned on, with a denied explanation and an Open settings action.
- **Tests.** Added 15 unit tests, using `kotlinx-coroutines-test`.

Dependencies were added to the shared Gradle files: DataStore Preferences 1.1.7, WorkManager 2.10.3, and kotlinx-coroutines-test 1.10.2 (tests only).

Verification: `./gradlew.bat test assembleDebug` BUILD SUCCESSFUL, with 141 tests and zero failures. On the API 37 emulator, these passed: the notification prompt, denied path, allowed and scheduled, persistence after force-stop, notification delivered (job force-run), cancel on switch-off, and dark mode with 150% font. Three visual issues were found and fixed. Evidence: [parking screenshots 18–25](docs/evidence/parking/README.md#phase-3-permit-zone-checker-and-expiry-reminder--2026-11-09). Housing, Clean Air Zone and Streets files are unchanged. Peer review is pending.

## Omar Abdelatty — Phase 3 optional Street Issue photos, 2026-11-09

On `feature/parking-directions-location` (PR #5):

- **Form (mockup 6):** a "Photos (optional)" row with thumbnails, remove buttons and an Add photo tile, up to 3 photos.
- **Camera (mockup 5):** a full-screen in-app CameraX camera with category chips, shutter, gallery, flash and switch-camera buttons.
- **Permission:** camera permission is asked only after Add photo is tapped. If it is denied, the photo picker and "Continue without photo" are offered.
- **Storage:** photos are kept in app-private storage, and removing a photo deletes its file. Report screens show the photo as a thumbnail.
- **Tests:** added 8 unit tests.

Shared changes for Mohammad to review: CameraX 1.4.2 and Coil 2.7.0 were added to the Gradle files; the `CAMERA` permission and an optional camera feature entry were added to the manifest; and `BristolCityCompanionApp.kt` now hides the bottom bar on the camera route only (mockup 5 is full screen).

Verification: `./gradlew.bat test assembleDebug` BUILD SUCCESSFUL, with 149 tests and zero failures. T04 (photo) and T10 (camera denied) passed on the API 37 emulator. One chip-colour mismatch was found and fixed. Evidence: [Street Issues screenshots 33–40](docs/evidence/streetissues/README.md#phase-3-optional-photos--2026-11-09). Housing and Clean Air Zone files are unchanged. Peer review is pending.

## Omar Abdelatty — Real OpenStreetMap maps, 2026-11-09

On `feature/parking-directions-location` (PR #5):

- **Maps:** replaced the drawn maps on the Car park finder, permit zone and street report screens with real OpenStreetMap maps (osmdroid), using a shared `ui/maps` package (map composable, theme-coloured markers, framing helper).
- **Content:** sample car-park pins with selection, the user's location dot, the fictional Zone CM drawn with a not-a-real-boundary banner, and a fixed report-location map.
- **Licence and dark mode:** the OSM credit is always visible, and dark mode uses a dark-grey tile filter.

Five issues were found on the emulator and fixed, including OSM blocking the default osmdroid user agent (fixed with an identifying user agent and a custom tile-source definition that keeps OSM's limits).

Shared changes for Mohammad to review: osmdroid 6.1.20 added to the Gradle files, `INTERNET` and `ACCESS_NETWORK_STATE` permissions, and a change to the Meeting 02 "static map" decision (recorded in `technical-decisions.md`).

Verification: `./gradlew.bat test assembleDebug` BUILD SUCCESSFUL, with 154 tests and zero failures (5 new map-framing tests). Evidence: [parking screenshots 26–29](docs/evidence/parking/README.md#real-openstreetmap-maps--2026-11-09), [street screenshot 41](docs/evidence/streetissues/README.md#real-openstreetmap-location-map--2026-11-09). Housing and Clean Air Zone files are unchanged. Peer review is pending.


## 2 December 2026 - assessment improvements requested by Omar

Codex-assisted changes, pending both students' review and explanation: optional repair photo capture/gallery import, photo persistence and previews in resident/staff views; Street report current-location coordinates and validation; bounded image imports, unique filenames and unreadable-photo feedback; private-data backup exclusions; updated mini report, video rehearsal guide and packaging. The replacement app design PDF was not edited. Original Mohammad/Omar authorship is retained in Git history; this entry does not assert unperformed human review or equal coding contribution. Current verification is recorded in `docs/evidence/assessment-improvements/README.md`. No push, merge or coursework submission was performed.


## 2 December 2026 - authorised design revision

At Omar's further request, Codex revised the design against primary-source research and current implementation: explicit acceptance criteria, 24 refined wireframes, corrected resident/staff navigation, clearer original/refined composites, responsive intent and author-date references. The original PDF and original concepts are preserved; new refinements are dated honestly after implementation. This work and reminder reboot verification are recorded separately from original student authorship. Signatures, Group ID, Mohammad's number and the students' spoken video remain outstanding.


## 2 December 2026 - template alignment and integrated final build

At Omar's explicit request, Codex aligned the report to the supplied Design Report Template, retaining its required headings and supported original concepts. Unsupported language/Settings and live-service promises are excluded from the submitted design. The public report omits student numbers; identified documents and archives remain local.

The assessment branch integrates Mohammad's `docs/final-cleanup` history: three optional repair photos, schema-v3 migration, bridge launcher and notification assets. This supersedes the earlier single-photo implementation. Codex preserved bounded private imports, readable/error/loading previews and failed-save recovery; fixed attachment labels in loading/error states; added working parking name/address search with clear/empty/filter handling and regression tests. Attribution does not transfer Mohammad's original work to Omar or claim human sign-off.

Verification and any remaining test limits are indexed in `docs/evidence/template-alignment/README.md`. The branch/PR update is separate from a merge to main or coursework upload. Both students still need to review the final content, supply missing identifiers, sign and record their own demonstration.

## Changes by Mohammad to Omar's features

6 December 2026, branch `fix/first-time-user-mohammad`. Mohammad asked for these changes to Omar's Parking, Streets and staff code, and a coding agent made them. Omar has not reviewed them yet. The original features are still Omar's work. Paths are under `app/src/main/java/com/example/mobileapplication/` unless they start with `res/`.

| Files | What changed |
|---|---|
| `ui/parking/ParkingNavigation.kt` | Parking opens on the shared menu. Added the route for "Add my permit". Guests do not see the permit. |
| `ui/parking/ParkingListScreen.kt` | Added the title "Find parking" and a Back arrow. Removed the notice over the map. The filter window uses the same type names as the buttons. |
| `ui/parking/ParkingDetailsScreen.kt` | One short note replaces the long sample notice. Shows the same type names as the filters. |
| `ui/parking/ParkingViewModel.kt`, `data/model/CarPark.kt` | One set of type names: Multi-storey, Surface, Park & Ride. The separate "Car Park" type filter was removed, and Surface no longer includes Park & Ride. |
| `ui/parking/permit/PermitForm.kt`, `PermitFormScreen.kt` (new) | The "Add my permit" form: zone, vehicle registration and expiry date. |
| `ui/parking/permit/PermitViewModel.kt`, `data/repository/PermitRepository.kt`, `data/model/ResidentPermit.kt` | Saves the resident's own permit and moves a reminder that is on. The made-up permit is no longer added on first use. |
| `ui/parking/permit/PermitZoneScreen.kt`, `PermitZoneMap.kt` | Title "Permit zones". Removed the search box that did not work. Says "College Road is in Zone CM". The notice is below the map. |
| `ui/parking/permit/PermitReminder.kt` | Date style "6 Dec 2026". |
| `ui/streetissues/StreetIssueNavigation.kt` | Streets opens on the shared menu. Guests who open My reports see the "Sign in" card. Back from a saved report returns to the menu. |
| `ui/streetissues/StreetIssueScreens.kt` | The pin can move, "Discard this report?", scrolling to the first error, one "received" message, the date style, and fewer demo notices. The My reports button moved from the form to the menu. |
| `ui/streetissues/StreetIssuesViewModel.kt` | Finds the typed address, moves the pin, and can discard the form. |
| `ui/streetissues/AddressFinder.kt` (new) | Finds a Bristol address with Android's address search, or from a short list of streets when offline. |
| `ui/streetissues/StreetCameraScreen.kt` | The shutter works only once the camera preview is showing. |
| `data/repository/StreetReportRepository.kt`, `data/model/StreetReport.kt` | The two example reports have plain names and different places. |
| `ui/dashboard/ReportsScreen.kt` | Title "Reports", the date style, and separated map pins. Removed the map notice. |
| `ui/dashboard/ParkingAdminScreen.kt` | Shows the same type names as residents see. |
| `ui/maps/MapFraming.kt`, `MapMarkers.kt` | Added the code that separates overlapping pins. |
| `res/values/parking_strings.xml`, `permit_strings.xml`, `street_strings.xml`, `dashboard_strings.xml` | Wording: shorter notices, and no "Sample" or "Demo" in car park names. |
| Tests for these features | Updated `ParkingViewModelTest`, `PermitViewModelTest`, `StreetIssuesTest`, `MapFramingTest`, `PhaseFourUiTest`, `DashboardUiTest`, `ExternalFlowUiTest`, `StreetLocationUiTest` and `AssessmentImprovementsUiTest`. Added `PermitFormTest` and `ParkingAndStreetsUiTest`. |
