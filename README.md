# Bristol City Companion

Native Android pilot application for Bristol City Council, built for UFCF7H-15-3 Mobile Applications.

The app brings together selected resident services in three areas:

- Parking
- Streets and travel
- Housing

## Features

1. **Login:** guest, resident and admin demo accounts (see below). Passwords are stored only as salted PBKDF2 hashes.
2. **Home dashboard:** greeting, search, six service tiles and the latest repair.
3. **Parking (Omar):** car park finder on an OpenStreetMap map with filters, location sorting and Google Maps directions; resident's permit zone with an expiry reminder.
4. **Streets (Omar):** street issue reports with category, description, optional photos (in-app camera or gallery), location and status tracking.
5. **Housing (Mohammad):** 4-step repair request, My repairs and progress; sample rent account with a payment reminder.
6. **Clean Air Zone (Mohammad):** registration check against prototype rules, with a hand-off to the official council checker.
7. **Profile (Mohammad):** local demo profile, saved vehicle for the CAZ checker, Sign out.
8. **Admin section:** Reports, Map and Analytics for street reports and Parking editing (Omar); Repairs management and repair analytics (Mohammad).

The pilot uses sample/local data until an appropriate public integration is verified. It does not take real payments, submit live Council reports, access real tenancy/rent data, or provide an official CAZ charge decision.

## Technology

- Kotlin
- Android Studio
- Jetpack Compose
- Navigation Compose
- MVVM architecture
- Room (repairs and street reports), Preferences DataStore (profile, session, settings)
- WorkManager and local notifications (permit and rent reminders)
- OpenStreetMap maps via osmdroid; CameraX and Coil for photos

See `docs/` for requirements, technical decisions and the test plan. See `contributions.md` for individual ownership and contribution evidence.

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Resident | `resident@example.com` | `Resident-Demo-2026` |
| Admin | `admin@example.com` | `Admin-Demo-2026` |

Or tap **Continue as guest**. These fictional accounts are also shown on the Login screen. Signing in as admin opens the admin section: filter and update street reports, view them on a map and in a summary, edit the sample car parks, and change housing repair statuses. Changes are saved on this device and appear in the resident views. There is no connection to Council systems.

Test results are summarised in [the test plan](docs/test-plan.md#final-test-summary-2-december-2026). Assessment packaging and the under-eight-minute walkthrough are in [submission instructions](docs/submission/README.md). Generated reports and ZIPs are kept local.

