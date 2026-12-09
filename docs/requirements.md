# Requirements and acceptance criteria

## Product goal

Design and evaluate a usable Android application that helps Bristol residents complete selected parking, street-reporting, travel and housing tasks through clear, accessible, mobile-first flows.

## MVP functional requirements

| ID | Requirement | Owner | Acceptance criteria |
|---|---|---|---|
| FR01 | Browse car parks and Park & Ride locations. | Omar Abdelatty | A user can browse Council car park locations in a list and map, with explicit loading, cached and unavailable states. |
| FR02 | Filter and sort parking results. | Omar Abdelatty | A user can filter by parking type/area and sort by distance when location is available. A helpful fallback is shown when it is unavailable. |
| FR03 | View parking details and directions. | Omar Abdelatty | Selecting a location opens a details screen; the Directions action opens the destination in Google Maps or shows a clear fallback. |
| FR04 | Report a street issue. | Omar Abdelatty | A user can select a category, enter a description, attach an optional photo, review/edit a location pin and submit a local report. |
| FR05 | Track a street issue locally. | Omar Abdelatty | A submitted report appears in My Reports with a reference and a visible demonstration status. |
| FR06 | Report a housing repair. | Mohammad AlAbwah | A user can choose a room and issue type, add a description/photo, select an appointment preference and submit a local repair request. |
| FR07 | View repair progress locally. | Mohammad AlAbwah | A submitted repair appears with a reference, selected preference and visible demonstration progress. |
| FR08 | Look up vehicle details and access the official CAZ checker. | Mohammad AlAbwah | A user can use a saved or entered registration for a configured DVLA lookup, see explicit unavailable/error states and open the official checker. No official charge decision is inferred. |
| FR09 | Provide shared navigation. | Omar Abdelatty + Mohammad AlAbwah | A user can reach Home, Parking, Streets and Housing from consistent navigation, and Android back behaviour is predictable. |
| FR10 | Manage local reports through Admin/Staff. | Omar Abdelatty | Staff can filter reports, inspect maps/counts and persist status changes visible to residents. Council parking data is read-only. |

## Quality-core requirements

| ID | Requirement | Owner | Acceptance criteria |
|---|---|---|---|
| QR01 | Save a parking permit and show an expiry reminder. | Omar Abdelatty | A resident can save permit zone/expiry details, share the Profile vehicle, view real Council zone boundaries and enable a local reminder with notification permission. Boundary matching is approximate, not proof of eligibility. |
| QR02 | View sample rent balance/history and set a reminder. | Mohammad AlAbwah | A user can view local sample data, set a reminder and see saved state after reopening the app. |
| QR03 | Persist saved local data. | Omar Abdelatty + Mohammad AlAbwah | Reports, repairs, profile details, local permits and settings survive reopening. Profile vehicle changes reach permits and CAZ; clearing details removes stale personalisation. |

## Scope boundaries

Parking timers, fine appeals, geofence alerts, housing decision trees and Firebase Authentication are outside the implemented pilot. Sign-in uses local demonstration accounts.

## Non-functional requirements

| ID | Requirement | Acceptance criteria |
|---|---|---|
| NFR01 | Accessibility | Text is readable at larger system font sizes; controls have labels; status/errors do not rely on colour alone. |
| NFR02 | Usability | Forms show required fields, validation messages and a clear success/confirmation state. |
| NFR03 | Responsive design | Core screens remain usable on the selected emulator and a second Android screen size. |
| NFR04 | Permission safety | Camera, location and notifications are requested only when needed, with a usable denial fallback. |
| NFR05 | Reliability | Empty, error and permission-denied states are handled without crashes. |
| NFR06 | Privacy | The pilot uses demonstration data and does not collect real payment, tenancy, rent or official permit data. |
| NFR07 | Maintainability | The app follows feature-based MVVM packages, clear names and small reusable composables. |

