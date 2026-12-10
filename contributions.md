# Contributions

## Ownership

| Contributor | Responsibility |
|---|---|
| Omar Abdelatty | Parking, permit zones, Streets, staff street-report management and analytics |
| Mohammad AlAbwah | Home, Profile, Housing, Clean Air Zone, authentication, staff shell and repair management |
| Shared | Requirements, design, navigation integration, testing and assessment deliverables |

Git commits and merged pull requests retain individual implementation history. The feature allocations describe responsibility; later integration work does not change original authorship.

## Implementation record

- **October-November:** service requirements, approved layouts and feature MVVM structure; Parking and Streets flows; Housing and CAZ flows; Room/DataStore persistence, maps, photos, reminders, role-based navigation and staff status updates.
- **2 December:** integration of Mohammad's three-photo repairs, schema-v3 migration and bridge assets; bounded private photo import, failed-save recovery, Street coordinates, parking search, backup exclusions and regression verification.
- **6 December:** Mohammad's first-time-user fixes and related integration: guest privacy, Home/Profile organisation, service menus, repair details and camera readiness. Parking/Streets refinements include editable personal permits, address-to-pin updates, discard confirmation, validation scrolling and distinct staff map pins. Details remain in the merged commit history and dated test evidence.
- **8-9 December:** Council parking layer 180 and permit-boundary layer 204, provider/cache/error handling, selected map/zone details, saved postcode/registration personalisation, removal of staff parking editing and the separate private DVLA backend.
- **9 December profile consistency:** shared registration across Profile, permits and CAZ, live updates and clearing, save-failure handling and guest greeting privacy; regression tests are in commit `3862dd1`. These changes are included in main through PR #14.
- **9 December publication preparation:** reconciliation with the newer main branch, repository documentation cleanup, removal of obsolete review/instruction files and integration verification. Final combined-version results are recorded separately from earlier local checks.

- **Final review remediation:** Mohammad supplied the final review. Omar addressed its 74 findings and 31 text entries across the authorised app-wide pass, with ownership migration, profile retention, responsive layouts, validation, navigation and presentation changes. The review and resolution record retain the original findings.

## AI assistance

OpenAI Codex assisted Omar with implementation, debugging, automated testing, integration and documentation. The December integration, live-data and documentation changes include AI-assisted work and are not attributed as Mohammad's original implementation. Each contributor remains responsible for reviewing and understanding the submitted work. The signed contribution report records the final agreed allocation and each student's actual AI use.

## Verification

Review-branch verification is recorded in [the final review resolutions](docs/final-review.md#follow-up-changes): 354 unit tests pass, 49 emulator cases pass with 11 special-fixture skips, and debug/release builds and lint pass. Earlier dated results remain in [the test plan](docs/test-plan.md). Test execution is distinct from student agreement and coursework submission.
