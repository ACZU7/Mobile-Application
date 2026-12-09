# Profile consistency verification — 9 December 2026

## Corrected behaviour

- Profile vehicle registration is shared with the local resident permit and CAZ. Legacy permit plates cannot override it or reappear after clearing it.
- Editing the permit vehicle updates only the shared vehicle field in Profile; name, email and postcode are preserved.
- Profile and permit forms wait for successful persistence before returning. Failed saves keep the form available for retry.
- Home hides resident names in guest sessions even if clearing stored details failed.
- Parking and permit-zone postcode lookups discard superseded responses, including responses arriving after explicit location selection.
- Permit reference, zone and expiry, rent records and submitted report locations remain feature-specific. Profile details do not establish entitlement or change login credentials.

## Executed checks

- Debug unit tests: 345 passed; no failures, errors or skips.
- Full Android instrumentation run on Medium Phone API 37 emulator: 55 discovered, 47 passed, 8 assumption skips, no failures. Command used `-e liveDataSmoke true`; this does not enable every permission/reboot/device-specific scenario.
- Release assembly, Android lint and Android test assembly passed.
- `git diff --check` passed.

The new instrumented tests reproduce a conflicting legacy permit vehicle, then exercise Profile editing, Home greeting, Parking postcode ordering, permit postcode/vehicle display, permit-form edits reflected in Profile and CAZ, activity recreation, cleared registration, cleared profile, unchanged report records and guest access. A separate case checks late Profile changes in a pristine permit form and preservation of deliberate vehicle edits.

Unit regressions cover shared vehicle changes, clearing/reopening, preservation of other profile fields, missing permits, guest restrictions, failed writes and failed-save retry/navigation behaviour.

The original emulator DataStore and database files were backed up before device testing, restored byte-for-byte afterward and the corrected application reopened. Private backup files and raw test fixtures are excluded from Git. Physical-device testing and hosted-backend deployment are not claimed by this run.
