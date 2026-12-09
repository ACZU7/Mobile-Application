# Group video rehearsal guide

Target runtime: 7 minutes 40 seconds. Both students must demonstrate and explain their own code. This guide is not evidence of a recorded video or student understanding.

| Time | Speaker | Show and explain |
|---|---|---|
| 0:00?0:20 | Mohammad | Introduce the three Council service areas and the local pilot boundary. Show the resident Home service tiles. |
| 0:20?1:15 | Omar | Parking search/filter, selected map pin, location sorting and directions confirmation. In ParkingViewModel and DistanceCalculator, explain immutable state, filtering and haversine distance; explain the denied-location fallback. |
| 1:15?1:45 | Omar | Real Council permit boundaries, selected-zone details and sample permit reminder. Explain polygon containment, approximate postcode checks, DataStore, WorkManager and notification consent. Do not claim an official permit decision. |
| 1:45?2:45 | Omar | Street validation, camera/gallery attachment, current-location action, submission/reference and saved status. Explain coordinate persistence, private image copies and save-before-confirmation. Permission refusal keeps a usable sample-location flow. |
| 2:45?3:30 | Omar | Sign out and use the admin demo account. Filter reports, inspect Map, change status and explain shared repository flows. Explain that staff cannot edit Council parking data. Show one error-path or persistence test and its result. |
| 3:30?4:15 | Mohammad | Explain LoginViewModel, AuthRepository, password hashing/lockout and RouteAccess. Show why residents cannot enter the admin area. Explain that credentials/session are local demonstrations. |
| 4:15?5:25 | Mohammad | Housing wizard, up to three optional photos, confirmation and saved progress. Explain HousingViewModel, RepairRepository and Room; show the photo reference surviving a database reopen. Explain the schema-v3 migration and original photo work from Mohammad's branch, plus the separately acknowledged Codex-assisted integration and hardening. |
| 5:25?6:10 | Mohammad | Admin repair status update and Analytics, then resident repair status. Explain observation of the shared Room records and errors when writes fail. |
| 6:10?6:50 | Mohammad | Profile editing, saved-vehicle CAZ check and official checker; rent/history/reminder. Explain that DVLA provides vehicle details through a local backend, while the official checker determines charges. Show one validator/reminder test. |
| 6:50?7:40 | Both | Show actual test totals and one landscape/large-font example. Explain a bug/fix, limitations, sources and AI assistance. State what each person checked and can justify. |

## Questions each student should answer without reading code aloud

- Where does state live, and why are composables kept separate from repositories?
- How do asynchronous writes fail without losing a draft or publishing a false result?
- What survives rotation, process death and a device restart? These are different cases.
- Why Room for lists of reports/repairs, and DataStore for preferences?
- Why copy a picker image into private storage, restrict deletion and bound import size?
- How do the map marker, address label and saved coordinates relate?
- How are staff/resident routes separated, and why is local sign-in still only a prototype?
- How are the next reminder date and reference numbers calculated?
- Which tests were skipped, which were actually run, and which claims remain unverified?

## Recording

Use your own voices and explain decisions in your own words. Show the app and relevant code, rather than only scrolling through files. Use fictional inputs. Rehearse once with a timer and keep the final combined runtime strictly below eight minutes. If using a OneDrive link, include it in the signed mini report and check marker access. Each student submits their own correctly named ZIP.

## Current data and demonstration setup (9 December 2026)

Parking locations and permit boundaries come from Bristol City Council; saved postcode lookup uses Postcodes.io. Parking prices/live availability remain unknown. Street and Housing submissions, rent, personal permits and sign-in remain local demonstrations. Start the private DVLA backend and connect port 8787 with ADB reverse before demonstrating vehicle lookup; a fresh checkout needs its own private credentials and local configuration as described in vehicle-api/README.md. The DVLA key must never appear in the recording or submitted source. The backend is not hosted, so vehicle lookup will not work independently on another computer/device without setup.
