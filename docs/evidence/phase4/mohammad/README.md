# Phase 4 checks – Mohammad's features, 22 November 2026

Screenshots captured on 22 November 2026 on the branch `test/phase4-mohammad` (based on `main` after PR #6), on the Medium Phone API 36.1 emulator. A coding agent operated the emulator through `adb`; Mohammad reviewed the screenshots. The app at that date still had the placeholder Home screen (`T01-01-home.png`); the Home dashboard, Profile, Login and admin section were added later (see `docs/evidence/pr8-integration/` and `docs/test-plan.md`).

| Test | Screenshots |
|---|---|
| T01 – every tab opens, Back behaves | [Home](T01-01-home.png), [Parking](T01-02-parking.png), [Streets](T01-03-streets.png), [Housing](T01-04-housing.png), [CAZ checker](T01-05-caz-checker.png), [Back from Home leaves the app](T01-06-back-from-home-exits.png), [relaunch](T01-07-relaunch-home.png) |
| T06 – valid housing repair, with validation | [room required](T06-01-room-required-error.png), [kitchen selected](T06-02-room-kitchen.png), [problem required](T06-03-problem-required-errors.png), [problem filled](T06-04-problem-filled.png), [photos step](T06-05-photos-coming-soon.png), [appointment step](T06-06-appointment-step.png), [appointment required](T06-07-appointment-required-error.png), [appointment selected](T06-08-appointment-selected.png), [confirmation](T06-09-confirmation.png) |
| T07 – repair progress and My repairs | [progress](T07-01-progress.png), [My repairs](T07-02-my-repairs-list.png) |
| QR03 – repair saved | [submitted](QR03-01-repair-submitted.png) |
| T10 – rent reminder permission denied | [before](T10-01-rent-account-before.png), [permission prompt](T10-02-permission-prompt.png), [denied explanation](T10-03-denied-explanation.png), [still usable after Not now](T10-04-after-not-now-still-usable.png), [Pay rent message](T10-05-pay-rent.png) |

Known gap shown here: the repair Photos step says "Add photos – coming soon" (`T06-05`).
