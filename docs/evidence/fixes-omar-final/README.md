# Final polish on Parking, Streets and Admin (10 December 2026)

Agreed with Omar. Medium Phone emulator, API 36, 1080×2400 unless stated.

| # | Screenshot | Shows |
|---|---|---|
| 01 | 01-guest-permit-sign-in.png | Fix 1: guest on Parking → Permit zones (after Find parking), with "Sign in" |
| 02 | 02-home-after-parking-sign-in.png | Fix 1: after signing in there as the resident: Home, no crash |
| 03 | 03-parking-permit-after-sign-in.png | Fix 1: Parking then works – Permit zones shows the resident's permit |
| 04 | 04-streets-my-reports-after-sign-in.png | Fix 1: guest Streets → My reports → Sign in → Home, then Streets → My reports opens the resident's list (empty on the wiped emulator) instead of the sign-in card |
| 05 | 05-street-location-refused-settings.png | Fix 3: location refused for good – "Open app settings" sits right under the message, without scrolling |
| 06 | 06-find-parking-720x1280.png | Fix 4: Find parking at 720×1280 – the search box shows "Search" in full (wide screens keep "Search car parks") |
| 07 | 07-map-tap-bond-street.png | Fix 5: a map tap near Bond Street gives a street label and the report can go on |

Checked by hand:

- Fix 1: guest → Parking (Find parking, then Permit zones) → Sign in as resident, 3 times; and guest →
  Streets (Report a street issue, then My reports) → Sign in as resident, 3 times. No crash, Home shows,
  and the tab then works every time.
- Fix 3: "Open app settings" opens the app's App info page.
- Fix 5: about 40 map taps, including along Bond Street and Cheltenham Road; the emulator's geocoder
  gave a street for every one, so the area/postcode fallback could not be triggered by hand. Its order
  is covered by `PlaceLabelTest`.

## Test totals

- Unit tests: 399 passed, 0 failed.
- `assembleRelease`: builds. Lint: 0 errors, 107 warnings.
- Device tests, one full run on a wiped, cold-booted emulator: 64 cases – 53 passed, 11 skipped, 0 failed.
  Nothing needed a re-run. `backOnAHalfFilledReport_asksBeforeDiscardingIt` and the new
  `guestSignsInFromParking…` / `guestSignsInFromStreets…` tests passed.
