# Final polish – Mohammad (10 December 2026)

Medium Phone emulator, API 36, 1080×2400.

| # | Screenshot | Shows |
|---|---|---|
| 01 | 01-repair-step2-after-guest-sign-in.png | Resident → sign out → guest → Sign in → resident → Report a repair step 2: no crash and no jump to Home |
| 02 | 02-login-subtitle.png | Login subtitle after merging main: "Council services for a cleaner, fairer Bristol" (capital C again) |
| 03 | 03-guest-report-a-repair.png | Guest on Report a repair, with "Sign in" |
| 04 | 04-home-after-guest-sign-in.png | After signing in from there as the resident: Home, no crash |
| 05 | 05-housing-repair-after-sign-in.png | Housing → Report a repair then opens normally |
| 06 | 06-landscape-home-merged.png | Landscape Home on this branch after merging main (PR #18's scrolling rail): the area below the rail is white, not teal |

The guest → Report a repair → Sign in → Home → Housing steps were tried by hand 5 times,
and the longer resident → guest → resident → repair step 2 path twice, with no crash.
After merging main (PR #18) the guest → Report a repair → Sign in → Home → Housing steps
were run 6 more times: no crash in any run; 5 reached Home and then Housing → Report a repair
normally, and 1 stayed on Login because the scripted typing was missed (not an app problem).

## Test totals (updated with main after PR #18)

- Unit tests: 392 passed, 0 failed.
- Device tests, one full run on a freshly wiped, cold-booted emulator: 62 cases – 51 passed,
  11 skipped, 0 failed. Nothing needed a re-run.
  The two new tests (`GuestSignInNavigationUiTest`, `GraphEntryFallbackTest`) passed.
