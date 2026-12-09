# Integration verification - 9 December 2026

The publication branch reconciles the local live-data implementation with origin/main at dacb038, including the 6 December navigation, permit-form and guest-privacy changes.

## Results

- 337 JVM unit tests: no failures/errors, including resident-only profile personalisation checks.
- Debug, unsigned release and instrumented-test APK builds pass. Fresh lint: zero errors, 102 warnings.
- Full 53-case emulator run: 42 passes, three integration failures and eight fixture skips. The three failures were corrected and passed in a dedicated rerun: Profile reminder navigation, permit editing and resident report visibility after a staff status update.
- Final guest-privacy/live-data rerun: six passes and one missing-configuration fixture skip, reported as OK (7 tests) by the runner. This verifies guest restrictions, real Council parking search/map-pin navigation and live permit boundaries after the final personalisation change.
- Across the full run and corrections, 45 applicable distinct instrumented cases passed; eight fixture-specific cases remain skipped. Earlier raw failures are retained and superseded by their targeted results, rather than described as a clean single-suite run.
- No DVLA-key matches were found in staged publication files. Local credentials, assistant instructions, identified submission documents and IDE settings are excluded from the published changes.

## Integration details

The branch retains the current Home/Profile/Housing and guest-access changes, service menus, user-entered local permits, Street address-to-pin/discard handling and staff repair detail navigation. Council parking and permit APIs, postcode personalisation and the private DVLA backend are integrated with that navigation. Saved postcode and registration are exposed only to signed-in residents. The staff parking editor is removed because Council records are read-only.

The README, implementation plan, technical decisions and contribution record describe current behaviour. Obsolete assistant instructions, speculative assessment estimates, rehearsal notes and the superseded review generator were removed from the published tree; private copies remain outside Git. Factual AI assistance is recorded in contributions.md. No authorship or test evidence was reassigned.

## Limits

Verification used an emulator. Separate denied/granted-permission and reboot fixtures, physical-device behaviour and TalkBack were not freshly verified. DVLA uses the documented private local backend; no hosted deployment is supplied. Signed assessment documents, identifiers, the group video and individual coursework uploads remain separate deliverables. The earlier local-only verification in final-check-2026-12-09 predates integration and is historical evidence.

Raw outputs are stored beside this record. Test fixture skips are identified by instrumentation status -4 and are not passes. Test execution is separate from human peer approval.
