# Implementation plan

Bristol City Companion is a native Android coursework pilot using Kotlin, Compose, Material 3 and feature-based MVVM.

## Ownership

| Owner | Features |
|---|---|
| Omar Abdelatty | Parking, permit zones, Streets, staff Reports and Analytics |
| Mohammad AlAbwah | Home, Profile, Housing, Clean Air Zone, authentication, staff shell and Repairs |
| Shared | Navigation, shared components, integration, design, testing and submission |

## Current scope

Parking uses Bristol City Council Pinpoint MapServer layer 180. Names, coordinates, mapped hours and total capacity are shown only when supplied. Tariffs and available spaces remain unknown. Search, filters, map selection, directions, refresh and a saved-response fallback are supported. Staff cannot edit Council records.

Permit zones use Council layer 204. Coded permit boundaries support holes and disconnected polygons, zone selection and official rule links. A saved postcode is resolved through Postcodes.io; location-to-zone matching is approximate and does not establish permit eligibility. Personal permits and reminders are stored locally.

Streets supports private camera/gallery attachments, Bristol address lookup, explicit map-pin placement, validation, discard confirmation and local report persistence. Staff status updates are visible in resident report views. No Council submission service is connected.

Housing supports a repair wizard with up to three optional private photos, local progress and staff status management. Rent history and reminders are demonstrations. Home/Profile and authentication include guest privacy, editable details and service navigation.

Clean Air Zone offers vehicle details through a private DVLA backend and links to the official checker. Saved registration changes are reflected in lookup. The DVLA key is never embedded in Android code. The development backend is local; no hosted deployment exists. Vehicle details are separate from official charging decisions.

Profile supplies the shared resident name, postcode and vehicle where relevant: Home greeting, Parking ordering, permit-zone location and CAZ lookup. Local permits display the shared vehicle; saving a permit registration updates Profile without replacing its other fields. Clearing Profile removes personalisation, while feature records such as report locations and permit expiry remain independent. Profile contact details do not change sign-in credentials or establish Council entitlement.

## Engineering conventions

- UI follows the approved mockups and supported refinements in ui-spec.md, using shared components, theme tokens and string resources.
- Room stores lists of reports/repairs; DataStore holds settings, profile, session and permit records.
- Persistence succeeds before confirmation or publication of status changes.
- Network sources expose loading, missing-field, cached-data and error states.
- Feature changes use a separate branch and pull request. Peer review precedes merging to main.
- Contribution and test records distinguish original authorship, assistance, executed tests and outstanding checks.

## Completion criteria

Build and relevant checks pass; service and permission failures remain usable; navigation and layout are checked on the selected emulator; contribution attribution is agreed; required documents and group video are complete; both members review the final source and each uploads the correct package.

Historical implementation and review evidence remains under docs/evidence and in Git history. Current responsibilities supersede older sample-only parking and staff-editor descriptions.
