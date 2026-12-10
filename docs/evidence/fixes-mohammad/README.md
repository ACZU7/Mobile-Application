# Final polish – Mohammad (10 December 2026)

Medium Phone emulator, API 36, 1080×2400.

| # | Screenshot | Shows |
|---|---|---|
| 01 | 01-repair-step2-after-guest-sign-in.png | Resident → sign out → guest → Sign in → resident → Report a repair step 2: no crash and no jump to Home |
| 02 | 02-login-subtitle.png | Login subtitle on main: "Council services for a cleaner, fairer Bristol" (capital C) |
| 03 | 03-guest-report-a-repair.png | Guest on Report a repair, with "Sign in" |
| 04 | 04-home-after-guest-sign-in.png | After signing in from there as the resident: Home, no crash |
| 05 | 05-housing-repair-after-sign-in.png | Housing → Report a repair then opens normally |
| 06 | 06-landscape-home-before-pr18.png | Before: PR #18's scrolling rail leaves a teal block below the rail |
| 07 | 07-landscape-home-after-with-pr18-rail.png | After: this fix with PR #18's rail applied on top – the area below the rail is white |
| 08 | 08-landscape-home-this-branch.png | This branch alone in landscape: unchanged |

The guest → Report a repair → Sign in → Home → Housing steps were tried by hand 5 times,
and the longer resident → guest → resident → repair step 2 path twice, with no crash.

## Test totals

- Unit tests: 385 passed, 0 failed.
- Device tests, one full run on a freshly wiped emulator: 58 cases – 45 passed, 11 skipped, 2 failed.
  The 2 failures (`ParkingAndStreetsUiTest.changingTheAddress_movesThePinThatIsSaved` and
  `ProfileConsistencyUiTest.profileChangesReachHomeParkingPermitAndCaz_andClearNeverRestoresOldVehicle`)
  are outside the changed code and both passed when re-run once on their own.
  The two new tests (`GuestSignInNavigationUiTest`, `GraphEntryFallbackTest`) passed.
