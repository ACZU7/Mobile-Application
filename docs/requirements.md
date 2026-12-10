# Requirements and acceptance criteria

These requirements match the final app (9 December 2026) and the design document. The October baseline is kept in Git history; later changes are explained in the design document's "Changes Made During Development" section.

## Product goal

Design and evaluate a usable Android application that helps Bristol residents complete selected parking, street-reporting, travel and housing tasks through clear, accessible, mobile-first flows, with a separate staff area so council officers can act on what residents report.

## Functional requirements

Priorities use MoSCoW (Must, Should, Could).

| ID | Requirement | Owner | Priority | Acceptance criteria |
|---|---|---|---|---|
| FR01 | Browse Bristol City Council car parks in a list and on a map. | Omar Abdelatty | Must | Car parks load from the council's published data (Pinpoint layer 180) with loading, saved-copy and error states. Fields the council does not supply, such as prices and live spaces, are shown as unknown. |
| FR02 | Search and filter car parks. | Omar Abdelatty | Must | Search and filters narrow the list; results are automatically ordered by proximity to the phone location or saved postcode; a clear fallback appears when neither is available. |
| FR03 | View car park details and directions. | Omar Abdelatty | Must | Selecting a car park opens its details; Directions opens a maps app or shows a clear fallback. |
| FR04 | Report a street issue. | Omar Abdelatty | Must | A user selects an issue type, writes a description, adds up to three optional photos, sets the location by address or map pin and submits. Invalid input is highlighted, and Back on a half-filled report asks before discarding it. |
| FR05 | Track street reports. | Omar Abdelatty | Must | A saved report appears in My reports with a reference and status (Submitted, In progress, Fixed). |
| FR06 | Report a housing repair. | Mohammad AlAbwah | Must | A signed-in resident completes four steps (room, problem, up to three photos, appointment preference); each step is validated, and a failed save keeps the answers. |
| FR07 | Track repairs. | Mohammad AlAbwah | Must | A saved repair appears in My repairs with a reference and progress. |
| FR08 | Check a vehicle for the Clean Air Zone. | Mohammad AlAbwah (DVLA lookup: Omar Abdelatty) | Must | A valid UK registration, typed or taken from Profile, shows the vehicle's DVLA details when the vehicle-api backend is configured, or a clear unavailable message when it is not. The official Clean Air Zone checker is always offered; the app makes no charge decision. |
| FR09 | Provide shared navigation. | Omar Abdelatty + Mohammad AlAbwah | Must | A bottom bar reaches Home, Parking, Streets, Housing and Profile; every service tab opens the same kind of menu; Back behaves predictably. |
| FR10 | Manage street reports as staff. | Omar Abdelatty | Must | Staff filter reports, see them on a map and as counts, and change their status; residents see the new status. Staff cannot edit council parking records. |
| FR11 | Sign in with roles. | Mohammad AlAbwah | Must | Residents and staff sign in with demo accounts (salted PBKDF2 hashes, lockout after five failures); guests can continue without an account; staff get a separate area; guests see a "Sign in" card instead of personal pages. |
| FR12 | Personal Home and Profile. | Mohammad AlAbwah | Should | Home shows the resident's own activity first, then services grouped by area. Profile saves a name, postcode and vehicle that Home, Parking, permits and the Clean Air Zone reuse. |
| FR13 | Manage repairs as staff. | Mohammad AlAbwah | Should | Staff open a repair, see its photos and details, and change its status; the resident sees the change in My repairs. |
| FR14 | Check permit zones. | Omar Abdelatty | Should | The council's permit-zone boundaries (Pinpoint layer 204) are drawn, including holes and separate parts; the saved postcode or device location is matched to a zone approximately; each zone links to the council's official rules. |

## Quality-core requirements

| ID | Requirement | Owner | Acceptance criteria |
|---|---|---|---|
| QR01 | Save a personal parking permit with an expiry reminder. | Omar Abdelatty | A resident adds or changes their permit; after notification permission is granted, a WorkManager reminder follows the saved expiry date. |
| QR02 | View rent balance and history and set a reminder. | Mohammad AlAbwah | Sample rent data is shown; a WorkManager reminder is scheduled for 9am three days before payment and survives the app closing. |
| QR03 | Keep saved data. | Omar Abdelatty + Mohammad AlAbwah | Reports, repairs, profile, permits and settings are kept after the app closes, using Room and DataStore. |

## Non-functional requirements

| ID | Requirement | Acceptance criteria |
|---|---|---|
| NFR01 | Accessibility | Text is readable at larger system font sizes; controls have labels; status and errors do not rely on colour alone. |
| NFR02 | Usability | Forms show required fields, scroll to the first error, and end with a confirmation and reference. |
| NFR03 | Responsive design | Core screens remain usable on the selected emulator, a second screen size, landscape, dark mode and right-to-left layout. |
| NFR04 | Permission safety | Camera, location and notifications are requested only when needed, with a usable fallback if refused. |
| NFR05 | Reliability | Empty, error, offline and permission-denied states are handled without crashes; network calls have timeouts. |
| NFR06 | Privacy and security | No real payment, tenancy or official permit data is collected; personal data is excluded from cloud backup; the DVLA key stays on the backend, never in the app. |
| NFR07 | Maintainability | Feature-based MVVM packages, repositories, clear names, small reusable composables and string resources. |

## Out of scope

Real payments, submitting reports or repairs to council systems, council account sign-in, and a hosted DVLA backend. Ideas considered but not built: a parking timer, parking fine lookup, a Clean Air Zone geofence alert and a housing-help decision tree.
