# Technical decisions

## Agreed stack

| Area | Decision | Reason |
|---|---|---|
| Platform | Native Android in Kotlin | Required by the assessment. |
| UI | Jetpack Compose and Material 3 | Supports the module learning and the agreed UI design. |
| Architecture | Feature-based MVVM | Keeps Omar Abdelatty and Mohammad AlAbwah's code independent, readable and assessable. |
| Navigation | Navigation Compose | Provides predictable navigation and back-stack behaviour. |
| Data before APIs | Curated sample data and repositories | Lets the group complete working flows without depending on unstable/unauthorised integrations. |
| Local persistence | Room in quality-core phase | Suitable for favourites, local reports, repairs, permits and sample rent history. **Change (Phase 3, Omar):** the single sample resident's permit and its reminder setting use Preferences DataStore (`resident_permit`) instead of Room. It holds one record of five values, which doesn't need a database. This keeps Parking independent of the Room setup Mohammad is adding for Housing, and avoids a second database. **Confirmed (Mohammad):** Room holds lists of records (housing repairs, and street reports since Phase 4, in one shared `AppDatabase`); DataStore holds single values (permit, profile, login session, reminder settings). |
| Directions | Google Maps intent | Gives practical directions without building a navigation engine. |
| In-app maps | OpenStreetMap via osmdroid (added after Phase 3, Omar) | Replaces the drawn illustrations on the Car park finder, permit zone and street report screens with real map tiles. No API key or billing account is needed. The app follows the OSM tile usage policy: an identifying user agent with the repository as contact, tiles cached on the device, no bulk or pre-fetch downloads, at most two parallel requests, and the required "© OpenStreetMap contributors" credit always visible. The fictional permit zone is drawn on a real neighbourhood, so a banner states that it is not a real boundary. Changes the Meeting 02 decision that a static map is enough. **Confirmed (Mohammad).** Embedding Google Maps instead would need a billed Google Cloud project and an API key, so OpenStreetMap is kept, with Google Maps used only for directions. |
| Camera | Android photo picker/camera flow | Supports photo evidence while allowing a clear no-photo path where appropriate. Implemented (Phase 3, Omar): an in-app CameraX camera matching mockup 5, the system photo picker (no storage permission), and Coil for thumbnails. `CAMERA` is requested only after the user taps Add photo. If it is denied, the gallery and "Continue without photo" are still offered. Photos are copied into app-private storage and never uploaded. |
| Location | Android location services | Supports distance ordering and editable report pins; manual fallback is required. Implemented (Phase 3) with the framework `LocationManager`, so no Google Play Services dependency was added. It accepts approximate location and asks only when the user taps Find my location. |
| Notifications | WorkManager/local notifications | Used only after core flows work, for permit/rent reminders. Implemented for the permit (Phase 3): a unique one-time WorkManager job, 14 days before expiry at 9am, so it survives restarts and reboots. `POST_NOTIFICATIONS` is requested only when the reminder switch is turned on. The rent reminder (Mohammad, Phase 3) follows the same pattern: 3 days before the sample payment at 09:00. |
| Authentication | Local demonstration login (implemented 26 November, Mohammad) | Guest, resident and admin roles with two fictional demo accounts. Passwords are stored only as salted PBKDF2-HMAC-SHA256 hashes (120,000 iterations) and compared in constant time; 5 wrong attempts block sign-in for 30 seconds. The session is saved with DataStore and excluded from backup. Only admins can open admin screens (`RouteAccess`). A real council rollout would use a proper identity service (for example Firebase Authentication or the council's own accounts) instead of on-device demo accounts. |

## Proposed package layout

Phase 4 integration (2026-11-22): Street Reports share Mohammad's `AppDatabase` rather than creating a second database. Schema version 2 adds `street_reports` through `MIGRATION_1_2`, preserving the version-one Housing table. The single sample permit and reminder choices continue to use DataStore. Street confirmation follows a successful Room write; a write failure keeps the draft and optional photo references for retry. The combined branch remains subject to human review before merge to main.

```text
app/src/main/java/com/example/mobileapplication/
  data/
    local/          # Room database and DAOs (shared)
    model/
    repository/
  domain/
    auth/           # Mohammad AlAbwah – demo accounts, password hashing
    cleanairzone/   # Mohammad AlAbwah – rules engine, registration validator
  ui/
    admin/          # Mohammad AlAbwah – admin shell, Account, Repairs tab
    auth/           # Mohammad AlAbwah – Login
    cleanairzone/   # Mohammad AlAbwah
    dashboard/      # Omar Abdelatty – staff Reports, Parking, Analytics
    home/           # Mohammad AlAbwah – Home dashboard
    housing/        # Mohammad AlAbwah – repairs and rent
    maps/           # Omar Abdelatty – OpenStreetMap helpers
    navigation/     # shared
    parking/        # Omar Abdelatty
    profile/        # Mohammad AlAbwah
    shared/         # shared components
    streetissues/   # Omar Abdelatty
    theme/          # shared
```

## Guardrails

**Update (2 December 2026):** the two paragraphs below describe 25 November. Since then the full Home dashboard and Profile were merged (PR #8), login with roles was added, and the staff features moved into a separate admin section with its own bottom tabs, reached by signing in as admin (PR #10). Staff access is now limited to the admin demo account.

Ownership correction from Omar (25 November 2026): Home dashboard and Profile belong to Mohammad; Admin/Staff belongs to Omar, alongside Parking and Streets. The agent-created Home/Profile implementation was removed at Omar's request. The Home placeholder is restored and the full Profile dashboard is not implemented on this branch. Profile is the fifth navigation tab. Its minimal placeholder contains only an Admin dashboard entry; Mohammad owns the full Profile dashboard and should retain this entry when building it.

Final Omar scope (2026-11-25): the user requested the Staff dashboard and parking sample administration. Staff is an explicitly labelled local demonstration accessed through Profile, with no production authentication or live Council access. It uses the same `StreetReportRepository` singleton/Room table as resident screens; only successful writes are published. Parking keeps its eight resource-based fictional locations and stores validated staff overrides in private preferences; a shared state flow refreshes the finder/details. Writes run off the UI thread. These implementation changes and retained limitations are described in the local design review edition. Housing/CAZ implementations were not changed by this work.

- No live payments or real Council-account integration.
- No claim that a sample car-park result, report status, rent balance or CAZ answer is official/live data.
- Device features (maps, camera, location, notifications) were added only after the basic local flows worked, as planned.

