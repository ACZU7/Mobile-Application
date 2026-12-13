# Final review – Bristol City Companion

Tested on 9 December 2026 on the `main` branch (commit `4b4eea7`, debug build). The emulator was `Medium_Phone_API_36.1` (1080×2400, Android 16). I tested as guest, resident (`resident@example.com`) and staff (`admin@example.com`). I did not change any code.

All screenshots are in `docs/evidence/final-review/`. The numbers in the table match the file names. For example, `06` means `06-find-parking.png`.

## 1. Summary

| Severity | Count | Meaning |
| --- | --- | --- |
| High | 4 | Broken, or it blocks a task |
| Medium | 27 | Confusing, or it looks wrong |
| Low | 43 | Small text or polish problem |
| **Total** | **74** | |

The most important problems:

1. **Signing out deletes the resident's profile.** The name, postcode and saved vehicle are gone after signing back in, and the permit's vehicle becomes "Not set" (#3).
2. **Street reports are not linked to an account.** A report sent as a guest shows up as the resident's "Latest street report" and in their My reports (#4).
3. **On a small screen (720×1280), Find parking and Permit zones are broken.** They switch to a side-by-side layout and the text runs one letter per line (#1, #2).
4. **The permit reminder is set for a date that has already passed** ("Reminder set for 1 Dec 2026") and fires straight away (#5).
5. **The permit-zone card shows a broken character:** "Central Parking Zone (CPZ) ? In force" (#6).
6. **The staff report count says "1 reports"** (#7).

What worked well: sign-in errors and the 5-try lockout; all form validation; the discard question; camera, gallery and up to 3 photos; refusing camera, location and notification permissions (each gives a clear message); offline mode (saved car parks and zones are shown); staff status changes reaching the resident; the official CAZ checker link; and dark mode on most screens.

## 2. All problems

| # | Screen | What is wrong | Screenshot | Severity | Suggested fix |
| --- | --- | --- | --- | --- | --- |
| 1 | Find parking (small screen 720×1280) | The layout breaks. The map and list sit side by side, "Car parks" is shown one letter per line, the search box is squashed into a tall thin bar and no car parks can be seen. | 140 | High | Use the side-by-side layout only when the screen is wide enough (check width, not only height). |
| 2 | Permit zones (small screen) | The same broken side-by-side layout. The copyright box shows one or two words per line and the main text is squeezed into a narrow column. | 143 | High | Same fix as #1. |
| 3 | Profile / sign out | Signing out and back in as the same resident wipes the name, postcode and saved vehicle. Home goes back to "Welcome", and the permit card shows the vehicle as "Not set". There is no warning. | 54, 118, 119 | High | Keep each account's profile when it signs out, or warn clearly before deleting it. |
| 4 | Streets / Home (guest → resident) | Street reports are not linked to an account. A report sent as a guest (Graffiti, Gloucester Road) appears as the resident's "Latest street report" and in the resident's My reports. | 35, 50, 71 | High | Save the account with each report and show only that account's reports. |
| 5 | Permit zones – reminder | With an expiry 6 days away, turning on the reminder says "Reminder set for 1 Dec 2026 at 9am", which has already passed. The notification fires straight away. | 66, 67 | Medium | Do what Rent account does: if the reminder date has passed, explain this (or remind now) instead of showing a past date. |
| 6 | Permit zones – selected zone card | A broken character between the name and the status: "Central Parking Zone (CPZ) ? In force". | 20, 57 | Medium | Change `?` to `·` in `permit_live_selected`. |
| 7 | Staff – Reports | Wrong plural: "1 reports". | 107 | Medium | Make `staff_count` a plural resource ("1 report", "2 reports"). |
| 8 | Permit zones | There are two Back arrows: one in the top bar and a second round one on the map. | 20 | Medium | Remove the Back button on the map. |
| 9 | Permit zones | The "Bristol permit zones" box looks like a search field (magnifier, rounded box), but you cannot type in it. | 21 | Medium | Make it a plain title or label, or make search work. |
| 10 | Permit zones | The copyright notice on the map has a red border and a red "!" icon, so it looks like an error. | 20, 57 | Medium | Use the plain grey notice style used on Find parking. |
| 11 | Find parking – filters | "Park & Ride" and "EV charging" always return "No car parks match", because the Council data has no such records. | 17 | Medium | Hide these two filters until the data supports them. |
| 12 | Report a street issue – location | An address that can't be found ("qqqzzz nowhere") is still accepted and sent. Tapping the map moves the pin, but the address text stays wrong. | 82, 83 | Medium | Block sending until the address is found or a pin is placed, and update the address text when the pin moves. |
| 13 | Report a street issue – Use my location | It shows raw numbers ("Current location: 51.45450, -2.58790") instead of an address, and it took about 20 seconds with only "Finding your location...". | 81 | Medium | Look up the street name for the location; add a time limit with a clear message. |
| 14 | Report a street issue (guest) | A guest can send a report and is told "Keep this reference to track your report", but My reports then says "Sign in to see your reports". | 35, 37 | Medium | Ask guests to sign in before reporting, or let guests see the reports they sent. |
| 15 | Report a street issue | The address starts filled in with the sample "Nelson Street, Bristol BS1 2JY", so a user can easily send a report for the wrong place. | 28 | Medium | Start with an empty address, or with the user's location. |
| 16 | Clean Air Zone | Before you tap anything, the screen says "Look up real DVLA vehicle details. Your registration is sent to the vehicle lookup service…". The lookup is not set up, and you only find out after tapping Check vehicle. | 38, 41 | Medium | When the lookup is not set up, say so at the start and make the official checker the main button. |
| 17 | Report a repair – step 2 | The emergency box says to call the emergency line but gives no number or link ("Find the phone number on the council's website."). | 91 | Medium | Add a tappable phone number, or a link to the council page. |
| 18 | Staff – Reports – Map | Tapping a pin does nothing, and all pins are the same colour, so you can't tell which pin is which report. | 110, 111 | Medium | Open or highlight the matching report when a pin is tapped; colour pins by status. |
| 19 | Staff – all tabs | The "Saved on this device." message stays on screen after switching to Map, and is still shown on the Analytics tab. | 110, 115 | Medium | Hide the message after a few seconds or when the tab or view changes. |
| 20 | Staff – Analytics | A plain list of text. Statuses and issue types are mixed under one heading, while the repairs part has "By status" and "By room". The filters at the top only change the reports numbers. | 115 | Medium | Add "By status" and "By type" headings and simple cards or bars; make clear what the filters affect. |
| 21 | Find parking (largest font) | The search box and copyright notice cover almost the whole map, and no car park is visible without scrolling. | 126 | Medium | Make the notice smaller or collapsible at large font sizes; let the list sheet grow. |
| 22 | Landscape (all tabs) | The top bar and bottom bar take most of the height. Find parking shows one car park, Permit zones cuts off the zone chips, and Home shows only the header. | 134, 135, 136, 137 | Medium | Use a side navigation rail in landscape, and let the content scroll under a smaller header. |
| 23 | Small screen – bottom bar | The tab labels are cut off: "Parki…", "Housi…". | 139, 142 | Medium | Use a smaller label size or allow labels to shrink on narrow screens. |
| 24 | Small screen – Report a repair | The room tiles are hidden between the header and the fixed Next button, and the stepper shows "Appointm / ent". | 142 | Medium | Let the whole step scroll; shorten the label to "Visit" or let it wrap at a space. |
| 25 | Find parking – list | Only about two car parks fit in the list. The header, the "Refresh parking" button and a second copy of the notice take the space, and the keyboard covers the results when searching. | 12, 15 | Medium | Let the list sheet be dragged up; remove the second notice. |
| 26 | Sign in from guest | When a guest taps "Sign in" (for example on Permit zones) and then presses Back, the app closes and the guest session is lost. | 26 | Medium | Back should return to the screen the guest came from. |
| 27 | Rent account | "Pay rent" is the biggest coral button on the screen but only shows "Payments aren't available in this prototype". | 101 | Medium | Make it a secondary button, or explain before tapping that payments are not available. |
| 28 | Parking details | "Address" shows "District Car Parks", which is not an address. | 08 | Medium | Hide the address row when the data has no real address, or show the area instead. |
| 29 | Add my permit | "Zone" is free text: any 1–4 letters are accepted, even though the app knows the real zone codes. | 59, 60 | Medium | Let the user pick from the real zone codes. |
| 30 | My reports | The filters are a 2×2 grid of square boxes with left-aligned text. The design and the Parking screen use a row of rounded chips. The list also has no photo thumbnails or arrows, so the cards don't look tappable. | 71 | Medium | Use the same rounded chip row as Find parking; add thumbnails and a chevron (ui-spec screen 7). |
| 31 | Clean Air Zone (dark mode) | The bridge picture keeps a light grey box behind it on the dark background. | 131 | Medium | Use a transparent picture, or a dark-mode version. |
| 32 | Login | The landscape picture at the bottom of the login screen (ui-spec screen 1) is missing; the bottom half is empty. | 01 | Low | Add the illustration, or update the spec. |
| 33 | Login | The password "Resident-Demo-2026" breaks onto a second line on its own. | 01 | Low | Put each account on two lines (email, then password). |
| 34 | Login lockout | The Sign in button still looks active while sign-in is blocked, and there is no warning before the last try. | 48 | Low | Disable the button during the countdown; say "1 try left" before locking. |
| 35 | Home | Tiles are in 2 columns grouped by section, while the design has a 3×2 grid. "Clean Air Zone" sits under "Streets". | 02 | Low | Update the spec, or move CAZ under Parking. |
| 36 | Home – search | The placeholder says "Search services or report an issue", but search only filters the tiles. | 02, 03 | Low | Change to "Search services". |
| 37 | Find parking | The same copyright and "No live availability" notice is shown twice (on the map and in the list). | 06 | Low | Show it once. |
| 38 | Find parking | The search placeholder wraps onto two lines ("Search car parks or / addresses"). | 06 | Low | Shorten to "Search car parks". |
| 39 | Find parking | Map tiles took over 6 seconds to appear (blank grid first). | 06 | Low | Show a loading indicator over the map. |
| 40 | Find parking | The "Find my location" button is half hidden under the list sheet. | 06 | Low | Move it above the sheet's top edge. |
| 41 | Find parking – filters | The filter dialog stacks each chip on its own line. There is no sort option, and when an area filter is on, nothing on the main screen shows it. | 13, 14 | Low | Wrap the chips in rows; show the active area as a chip; add sort (name / distance) or remove "sort" from the docs. |
| 42 | Find parking – map | One pin is orange with no explanation (it is the selected car park). | 07 | Low | Add a small legend, or show the selected name on the map. |
| 43 | Find parking – postcode | The nearest car parks show "0.0 mi", and the map doesn't zoom to the saved postcode. | 56 | Low | Show "Less than 0.1 mi"; zoom the map to the postcode. |
| 44 | Parking details | The copyright notice sits above the car park name. | 08 | Low | Move it to the bottom of the screen. |
| 45 | Directions | Google Maps opens with raw coordinates ("51.412140,-2.546375") instead of the car park's name, and not in directions mode. | 11 | Low | Add the name to the Maps link. |
| 46 | Permit zones | "Mapped zone at this location: CPZ" uses only the code. | 57 | Low | Show "Central Parking Zone (CPZ)". |
| 47 | Permit zones | The notice says "The permit below…", but it is placed below the permit card. | 25, 58 | Low | Move it above the card, or change "below" to "above". |
| 48 | Permit zones | The heading is "Your resident's permit". The spec asks for the section to be labelled "Sample resident permit and reminder". | 58 | Low | Use the sample heading, or update the spec. |
| 49 | Permit zones | The selected zone chip is light purple, a default colour not in the app's palette. | 20 | Low | Use the teal selected-chip colour. |
| 50 | Add / Change my permit | There is no Cancel button, and no "Permit saved" message after saving. | 60, 63 | Low | Add Cancel and a short confirmation, as Profile has. |
| 51 | Zone details dialog | The same disclaimer appears twice (hours text, then "Boundaries do not determine…"), and the button says "Close zone details". | 22 | Low | Keep one disclaimer; label the button "Close". |
| 52 | Report a street issue | The issue-type buttons are rectangles without icons, while the camera screen uses icon tiles and the design uses rounded chips. | 28 | Low | Use the same style in both places. |
| 53 | Report a street issue | After the address is changed and the pin moves, no message asks the user to check the pin (the spec asks for this). | 33 | Low | Show "Map pin updated. Check the position before submitting." (the string already exists). |
| 54 | Report a street issue | The "0/500" counter sits under the error on the left, and it doesn't turn red until you submit (it showed 524/500). | 31, 85 | Low | Right-align the counter and turn it red as soon as it passes 500. |
| 55 | Report status | Back from "Report status" returns to the "Report received" screen. | 36 | Low | Remove the confirmation screen from the back stack after leaving it. |
| 56 | Report status | No photo or map, and a "My reports" button that does the same as Back. | 73 | Low | Show the photos and location; remove the extra button. |
| 57 | Camera | The row of category buttons stops short of the right edge, and there is no flash button (the emulator camera may simply have no flash). | 78 | Low | Spread the buttons across the full width. |
| 58 | Camera refused | The screen turns dark with pale salmon buttons (different from the rest of the app), and there is no "Open settings" button, unlike the other permission messages. | 75 | Low | Use the normal theme; add "Open settings". |
| 59 | Street report / repair photos | The third photo is cut off at the screen edge and its remove button is hidden, although there is plenty of space below. | 79, 95 | Low | Wrap photos onto a second row, or make the tiles smaller. |
| 60 | Report a street issue – location refused | After two refusals Android stops asking, and the app only says "Location is not allowed. Enter the address instead." with no link to Settings. | 80 | Low | Add "Open settings", as on the notification messages. |
| 61 | Report a repair | The room and problem icons are black. The design and the rest of the app use teal icons. | 87, 89 | Low | Use the teal icon colour. |
| 62 | Report a repair – photos | Screen readers hear "Photo 1 of the issue" (street wording) on the repair photo step. The confirmation screen correctly says "of the repair problem". | 93, 95 | Low | Use the housing wording on the photo step. |
| 63 | Repair confirmation | No Back arrow in the top bar, and the layout differs from the street "Report received" screen. | 97 | Low | Use the same layout for both confirmations. |
| 64 | My repairs | Long titles wrap next to the status chip ("Heating or hot / water"). "Appointment booked" and "Repair in progress" use the same amber colour. | 98 | Low | Put the chip on its own line; give each status its own colour. |
| 65 | Repair progress / staff repair | Photos can't be tapped to see them bigger. | 99, 113 | Low | Open a full-screen view on tap. |
| 66 | Rent account | A "Debug: show test reminder now" button is visible. It exists only in the debug build, but markers may install the debug build. | 100 | Low | Hide it behind a developer setting, or tell markers to use the release build. |
| 67 | Rent account | The "Report a repair" link at the bottom uses the warning-triangle icon (the street issue icon) instead of the wrench. | 103 | Low | Use the wrench icon. |
| 68 | Sign out | Signing out happens at once, with no "Are you sure?" question (and it deletes the profile, see #3). | 105 | Low | Add a short confirmation. |
| 69 | Staff – Account | "Account" appears as the title and again as the card label, and the screen has nothing else. The admin notice (`admin_account_notice`) is not shown. | 116 | Low | Remove the second "Account"; show the notice. |
| 70 | Staff – Reports | "Saved on this device." appears at the top of the list, far from the card that changed, and pushes the list down. | 109 | Low | Show it as a snackbar or inside the card. |
| 71 | Profile – Edit | When the postcode is wrong, the helpful text about Postcodes.io disappears and only the error is shown. | 53 | Low | Show both the error and the help text. |
| 72 | Largest font | The stepper splits "Appoint / ment"; the demo notice text touches its border; the "Pay rent" text is cramped. | 125, 127, 128 | Low | Allow labels to wrap at spaces; add padding. |
| 73 | Offline | Parking says "Offline or service unavailable…" (twice on the screen) while Permit zones says "Service unavailable…". | 120, 121 | Low | Use the same wording, shown once. |
| 74 | Clean Air Zone | The format hint and the DVLA notice run together with no space; the error sits right under the button; the grey "IA26 EVD" placeholder looks like a real entry. | 38, 41 | Low | Add spacing; use a lighter placeholder or the words "Enter registration". |

## 3. Text problems

| # | Where | Exact text now | Suggested text |
| --- | --- | --- | --- |
| T1 | Permit zones card (`permit_strings.xml` line 69) | "Central Parking Zone (CPZ) ? In force" | "Central Parking Zone (CPZ) · In force" |
| T2 | Staff Reports count (`dashboard_strings.xml` line 9) | "1 reports" | "1 report" (use a plural resource) |
| T3 | My repairs, staff repairs, rent history | "14 Sept 2026", "1 Sept 2026" (other months use 3 letters: "9 Dec 2026", "15 Oct 2026") | "14 Sep 2026" – use one fixed date pattern |
| T4 | Loading messages | "Finding your location...", "Looking up vehicle...", "Fetching Bristol parking locations...", "Loading Council permit zones...", "Finding your saved postcode...", "Looking up address..." | Use the "…" character as the other messages do ("Signing in…", "Saving…") |
| T5 | Login | "Prototype sample accounts for testing. They are not real council accounts." | "Test accounts. They are not real council accounts." |
| T6 | Login / Account | "Admin: admin@example.com / Admin-Demo-2026", "Signed in as admin@example.com (Admin)", "Admins only" | Pick one name. The spec and docs say "Staff", so use "Staff" everywhere. |
| T7 | Rent – Pay rent | "Payments aren't available in this prototype. No money has been taken." | "Payments aren't available in this app. No money has been taken." |
| T8 | Rent notification | "Rent due soon (sample data)" / "…This is sample data from the prototype, not your real rent account." | "Rent due soon" / "…This is example data, not your real rent account." |
| T9 | "Demo" wording in general | "Demo app: nothing is sent to the council.", "This is a demo. The balance is not real.", "Demonstration only…", "Sample data…", "prototype" | Choose one word ("example") and use it everywhere; avoid "prototype" in the finished app. |
| T10 | Clean Air Zone | "Real vehicle lookup is not connected yet. Use the official checker below." | "Vehicle lookup isn't available in this app. Use the official checker below." |
| T11 | Clean Air Zone (when lookup is not set up) | "Look up real DVLA vehicle details. Your registration is sent to the vehicle lookup service when you tap Check vehicle." | Hide it, or: "Vehicle details lookup is not available. Use the official checker." |
| T12 | Permit zones status | "Council permit-zone boundaries loaded." | Remove it, or "Permit zones updated." |
| T13 | Zone details | "Operating hours, fees and eligibility are not included in this boundary feed." | "Opening hours, fees and who can apply are not in this map data." |
| T14 | Find parking | "This Council feed does not currently provide Park and Ride records or EV charging information. These filters may return no results." | Hide the filters; otherwise "Park & Ride and EV charging information isn't available yet." |
| T15 | Street report location | "Current location: 51.45450, -2.58790" | "Current location: Baldwin Street, Bristol" (street name), or "Your current location" |
| T16 | Parking menu | "Car parks, spaces and prices" | "Car parks, opening hours and directions" |
| T17 | Home search | "Search services or report an issue" | "Search services" |
| T18 | Zone details button | "Close zone details" | "Close" |
| T19 | Permit zones notice | "The boundaries above are real Council data. The permit below and its expiry reminder are demonstrations…" (it sits below the permit) | "…The permit above and its expiry reminder are examples…" |
| T20 | Parking details (Council data) | "24hrs 7 day a week" | "24 hours, 7 days a week" |
| T21 | Parking details | "Address: District Car Parks" | Hide the row, or show the area |
| T22 | Street "Report received" (guest) | "Keep this reference to track your report." | For guests: "Sign in to track your reports." |
| T23 | Confirmation screens | Street: "Keep this reference to track your report." Housing: "Keep this reference to track your repair:" | Use the same punctuation (full stop) in both |
| T24 | Profile snackbar | "Profile saved on this phone" (no full stop). Staff: "Saved on this device." | "Profile saved on this phone." Also use one word, "phone" or "device", everywhere. |
| T25 | Location buttons | "Use my location" (Streets) and "Find my location" (Parking, Permit zones) | One label for the same action, e.g. "Use my location" |
| T26 | Dialog buttons | "Understood" (parking, permit details) vs "OK" (rent) | "OK" everywhere |
| T27 | Capital letters | "nothing is sent to the council", "the council's emergency repairs line" vs "not your Council permit account", "real Council data", "There is no live Council access" | Lower case "council" unless it is the full name "Bristol City Council" |
| T28 | Rent account | "Debug: show test reminder now" | Not shown to users (debug build only) |
| T29 | Permit zones | "Mapped zone at this location: CPZ" | "Your postcode is in: Central Parking Zone (CPZ)" |
| T30 | Repair stepper (large font / small screen) | "Appointm / ent", "Appoint / ment" | "Visit" (shorter label) |
| T31 | Offline messages | "Offline or service unavailable. Showing saved Council locations; details may be outdated." vs "Service unavailable. Showing saved Council boundaries; they may be outdated." | Same wording: "You're offline or the service is down. Showing saved data, which may be out of date." |

## 4. What I could not test, and why

- **Real DVLA vehicle lookup.** No backend is set up (as expected). I only checked the "not connected" message and the official checker link.
- **Reminders arriving at the right time.** The rent reminder was set for 29 Dec 2026, and I did not change the clock to wait for it. I did check the immediate permit notification (#5) and the debug test notification.
- **Flash button.** The emulator camera has no flash, so I could not tell whether the missing button is a bug.
- **Full Council web pages and Google Maps directions.** Chrome and Maps opened the right page or place, but loaded very slowly on the emulator (Chrome once showed "not responding"). This is the emulator, not the app. Chrome briefly showed "Connection is not secure" for a zone page, but the Council's link is https, so I don't count it as a problem.
- **Tablet layout and TalkBack.** I did not use a tablet emulator or turn on TalkBack. I only read the screen-reader labels from the screen dumps.
- **Login and staff screens in dark mode, landscape and small screen.** I checked those display settings on the resident screens only.
- **Storage failure messages** (for example "Your profile couldn't be saved"). I can't cause a storage failure from adb.
- **Release build.** I tested the debug build as asked. The Debug button (#66) is not in the release build.
- **Emulator noise.** At start-up the emulator showed "System UI isn't responding". This is not the app.

The emulator is still running. I set font size, dark mode, rotation and screen size back to normal. The app is signed in as the resident, and the internet is on.

## Follow-up changes

The original findings above are retained as the review record. The following changes address all 74 findings and 31 text entries. Design clarifications are recorded in `docs/design/ui-spec.md`.

| Review IDs | Resolution |
|---|---|
| 1-4 | Full-width compact map layouts; retained profiles with guest privacy; account-owned street reports and Room migration. |
| 5-12 | Future-only reminders; corrected separator and plurals; one Back action; honest zone controls/attribution; unsupported filters disabled; verified addresses and explicit map placement. |
| 13-20 | Eight-second location timeout; accurate guest tracking notice; no assumed address; lookup availability shown before checking; official emergency contacts; interactive status-coloured staff pins; temporary save snackbar; clearly scoped analytics groups. |
| 21-29 | Large-text map space; landscape rail and compact portrait labels; scrollable repair actions; readable parking results; guest sign-in Back; unavailable-payment explanation; hidden pseudo-addresses; real council-zone selection. |
| 30-38 | Rounded report filters, attachments and chevrons; transparent CAZ illustration; login landscape; separate account/password lines; lockout button and final-attempt warning; documented grouped Home layout; shorter search labels; one provider notice. |
| 39-47 | Map loading feedback; location button kept above results; wrapping filters with active area; selected-pin legend; meaningful short distances and postcode framing; car-park title before notice; named navigation; full zone names and accurate permit-notice placement. |
| 48-56 | Documented local-permit heading and disclaimer; teal zone selection; Cancel and save confirmation; one zone disclaimer; category icons; location confirmation; live error counter; confirmation removed from status back stack; status map/photos and contextual reports action. |
| 57-65 | Full-width camera categories with hardware-conditional flash; normally themed permission fallback and Settings; wrapping attachments; location Settings; teal repair icons; repair-specific photo descriptions; matching confirmation hierarchy; distinct status chips; full-size attachments. |
| 66-74 | Debug reminder hidden by default; wrench repair icon; sign-out confirmation; staff account notice without duplicate heading; save snackbar; retained field guidance; large-text stepper/button spacing; consistent offline wording; separated CAZ guidance/error and neutral placeholder. |
| T1-T8 | Zone separator, report plurals, Sep date format, Unicode ellipses, test-account wording, Staff naming, app payment message and example-data reminder wording. |
| T9-T16 | Consistent example wording; initial DVLA availability; updated-zone message; plain map-data explanation; disabled unsupported filters; readable location label; accurate parking menu. |
| T17-T24 | Search services; Close; permit above; normalised opening hours; no pseudo-address; honest guest tracking; consistent reference punctuation and profile-save message. |
| T25-T31 | Use my location; OK; lowercase council outside the proper name; hidden debug action; named approximate zone match; Visit; consistent offline message. |

Verification on the review branch: 354 JVM tests pass; both vehicle-server tests pass; debug/release builds pass; lint reports no errors (103 warnings). All 60 discovered emulator cases were checked across three batches and focused reruns: 49 passed and 11 required-fixture cases were skipped. Six additional layout configurations cover 720x1280, 1280x720, 2400x1080, 1600x2560, large text and dark landscape. The Android emulator system crash and launcher error were recovered before these successful batches.

A further 8 opt-in checks passed for live parking, external navigation/gallery and granted/denied permission flows, including returning from camera Settings.

Evidence: [build summary](evidence/review-regressions/build-summary.json), [device results](evidence/review-regressions/device-results.json), [small portrait parking](evidence/review-regressions/small-portrait-parking.png), [small landscape permit](evidence/review-regressions/small-landscape-permit.png), [large-text repair form](evidence/review-regressions/large-font-repair-room.png), [dark landscape CAZ](evidence/review-regressions/dark-small-landscape-caz.png) and [staff map selection](evidence/review-regressions/staff-map-selection.png).

The tablet check uses a resized emulator viewport. Physical-device and spoken TalkBack checks, and waiting until a future reminder actually arrives, are not claimed. Reminder dates, positive delays, permission handling and persistence have automated checks. Older reports that had no account association remain in staff records; ownership is not guessed during migration.

## 5. Fixed by Mohammad

Fixed on branch `fix/mohammad-review` (9 December 2026). Screenshots are in [evidence/fixes-mohammad](evidence/fixes-mohammad/), named after the item number.

| # | Fix |
| --- | --- |
| 3 | Each account keeps its own profile. Signing out and back in, or switching resident → staff → resident, keeps the name, postcode and vehicle. A guest sees an empty profile and cannot change it. "Clear my details" clears only the current account. A profile saved by an older version, with no account attached, is removed once when the app updates. |
| 16 | When the vehicle lookup isn't set up, an info box says so at the top. The official checker becomes the main button, and the DVLA promise is hidden (T11). |
| 17 | The emergency box has two tappable numbers, 0117 922 2200 (8.30am to 6pm) and 0117 922 2050 (6pm to 8.30am), which open the dialler. It also links to the council's "Report a repair" page. |
| 22, 23 | In landscape the tabs move to a side rail and the headers are smaller. On narrow screens the tab labels shrink to fit. |
| 24 | On short screens the whole repair step scrolls, Next included. The last step is now called "Visit" (T30). |
| 26 | "Sign in" from a guest screen opens Login on top. Back returns to that screen as a guest. |
| 27 | "Pay rent" is a secondary button, with "Payments aren't available in this app." under it. |
| 31 | The dark-mode bridge picture has no grey box. |
| 32–34 | Login has a Bristol skyline picture at the bottom. The sample email and password are on separate lines. "1 try left" shows before the last attempt, and Sign in is off during the 30-second lock. |
| 35, 36 | The Clean Air Zone tile is under Parking on Home. The search placeholder is "Search services" (T17). When Clean Air Zone is opened from Home, the Parking tab is highlighted; opened from the Streets menu, Streets stays highlighted. |
| 59, 62 | Photos wrap onto a second row when they don't fit, on both the repair and the street report screens. Repair photos are read out as "Photo 1 of the repair problem". |
| 61 | Room and problem icons on Report a repair are teal. |
| 63 | The repair confirmation has a Back arrow and the street "Report received" layout. |
| 64 | In My repairs the status chip is on its own line. "Appointment booked" is purple, so it looks different from "Repair in progress". |
| 65 | Tapping a repair photo opens it full screen, on the resident's progress screen and the staff repair screen. |
| 66 / T28 | "Debug: show test reminder now" only appears when a developer setting is on. It is off by default, even in debug builds. |
| 67 | "Report a repair" on Rent account uses the wrench icon. |
| 68 | Sign out asks "Sign out?" first, on Profile and staff Account. |
| 69 | Staff Account has no second "Account" label and shows the staff notice. |
| 71 | The postcode error and the Postcodes.io help text show together. |
| 72 | At the largest font, step labels shrink a little instead of splitting a word. The demo notice has padding, and buttons grow taller when the text needs it. |
| 74 | Clean Air Zone has space above the error, a gap before the DVLA notice (shown only when the lookup is set up), and the plate placeholder "Enter registration". |
| T3 | One date pattern everywhere: "14 Sep 2026". |
| T5–T8, T10 | New wording, as suggested in section 3. |
| T6 | "Admin" is now "Staff" in the text. The code, the roles and the admin@example.com login are unchanged. |
| T4, T9, T23–T27 | Applied in Mohammad's string file. The places left in Omar's files are listed in [fixes-for-omar.md](fixes-for-omar.md). |

Also fixed while testing:

- Clean Air Zone no longer shows "not connected yet" twice.
- Signed-in device tests now start with an empty profile, so details saved earlier can't change their result.

Tests after the fixes:

- **Unit tests:** 385 passed.
- **Emulator:** 45 cases passed; the 11 opt-in cases were skipped as designed; none failed.
- **Builds:** the release build and lint pass (0 lint errors).

## PR 18 integration - 10 December 2026

Merged PR 19's main snapshot into `fix/review-regressions` using the agreed feature ownership rules; nothing was merged into main. Mohammad's per-account profiles and Omar's authenticated report ownership work together. The ownership filter remains on Home as well as My reports.

The permit-form cases now wait for the loaded council picker. Street location refusal retains Open settings. Map taps and Use my location reverse-geocode and store the street address shown to staff, with an explicit address-entry fallback. Current documentation describes automatic proximity ordering without promising a manual sort control. Omar's wording handover has been applied.

392 unit tests passed (0 skipped, 0 failed); release build passed; lint passed with 0 errors and 107 warnings. Exactly one full device run recorded 44 passed, 11 skipped and 5 failed. The five integration-test corrections and focused rerun results are recorded separately in [integration evidence](evidence/pr18-main-integration/README.md), so the full run is not presented as clean. Its profile account-switch, guest-report isolation and GPS street-name cases passed.

The separate PR 18 focused correction run passed 10 cases, with 0 skips and 0 failures, including all five originally failed cases and all three permit-form cases. Full-run totals remain 44 passed, 11 skipped and 5 failed; no second full run was performed.

## 6. Final state (10 December 2026)

Each of us fixed the findings on our own screens, and the other member tested each pull request on the emulator before it was merged.

| PR | By | What it fixed |
|---|---|---|
| 18 | Omar | Omar's findings on Parking, permits, Streets and the staff Reports and Analytics |
| 19 | Mohammad | Mohammad's findings on Home, Profile, Housing, the Clean Air Zone, sign-in and the staff area |
| 20 | Mohammad | The rest of Mohammad's findings and the Housing sign-in crash |
| 21 | Mohammad, on Omar's screens (agreed with Omar) | Safe screen lookup, the discard test, the settings button, a shorter search label on small screens and the street-name fallback |

All 74 findings and 31 text fixes are resolved on main.

Final checks on main after PR 21: 399 unit tests passed, 0 failed; `assembleRelease` builds; lint reports 0 errors and 107 warnings; one full `connectedDebugAndroidTest` run on a wiped emulator ran 64 cases: 53 passed, 11 skipped (they need live data, permissions or other apps) and 0 failed; the vehicle server's 2 tests pass (`node --test`).
