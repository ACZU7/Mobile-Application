# First-time user review

Tested on 6 December 2026, branch `docs/final-cleanup`, debug build, Android 16 emulator, starting from a clean install. No code was read or changed.

**Update, same day:** the issues marked **Fixed** were fixed and retested on branch `fix/first-time-user-mohammad`. New screenshots are in `docs/evidence/first-time-user/fixes/`. The Parking and Streets issues (2–9, 22, 24, 25, 31, 36, 44 and 45) were then fixed on the same branch, with screenshots in `docs/evidence/organisation/`. All of the top 5 below are now fixed.

All screenshots are in `docs/evidence/first-time-user/`. The table gives each file's name without `.png`.

## 1. Summary: could each person finish?

| Person | Result | Why |
| --- | --- | --- |
| Aisha, tenant | **Yes** | Reported the leak with a photo, found it in My repairs, checked the rent and turned on the reminder. |
| Tom, driver | **With trouble** | Found a car park, opened directions and checked IF12 HGV. But the parking search box does not work. |
| Margaret, poor eyesight | **No** | Reported the street light with trouble. She **could not save her own permit**: the app only shows one built-in sample. The reminder works, but only for that sample. |
| Daniel, officer | **Yes** | Found and changed both items. The resident saw "In progress" and "Appointment booked". |

There were no crashes. The app froze once (issue 20).

**What already works well:** the repair steps, clear error messages on most forms, refusing camera, location or notifications, the 5-password lock, and text size and dark mode on most screens.

## 2. Every issue

**High** = broken or blocks a task. **Medium** = confusing. **Low** = polish.

| No. | Screen | What happened | Screenshot | Severity | Suggested fix |
| --- | --- | --- | --- | --- | --- |
| 1 | Home, My repairs | After Aisha signed out, a guest still saw "Good afternoon, Aisha", her repair and her photo. | `56-tom-guest-home`, `57-guest-sees-aisha-repair` | High | **Fixed** (`fixes/35-guest-after-aisha`). Suggestion was: Keep each person's data under their account and hide it after sign-out. |
| 2 | Permit zones | There is no way to add or save a permit. It only shows a made-up one for another car (SA25 MPL). | `109-margaret-permit-details`, `110-margaret-permit-end` | High | **Fixed** (`organisation/21-permit-saved`). Suggestion was: Add a short "Add my permit" form: zone, plate, expiry date. |
| 3 | Report a street issue | Changing the address to Gloucester Road left the map pin on Nelson Street. | `96-margaret-location-changed` | High | **Fixed** (`organisation/22-street-report-moved-pin`). Suggestion was: Let people move the pin or use their location. |
| 4 | Staff map | Because of issue 3, staff see the report in the wrong place. 3 reports show as 2 pins. | `140-daniel-map` | High | **Fixed** (`organisation/28-staff-map`). Suggestion was: Save each report's own location and separate overlapping pins. |
| 5 | Report a street issue | With no issue type chosen, Submit seems to do nothing. The error is at the top, off screen. | `98-margaret-submit-no-type`, `99-margaret-hidden-error` | High | **Fixed** (`ParkingAndStreetsUiTest`). Suggestion was: Scroll to the first error, or show a message next to Submit. |
| 6 | Parking, Permit zones | Both search boxes look real, but you cannot type in them. | `71-parking-search-clifton`, `111-margaret-permit-search` | High | **Fixed** (`organisation/19-permit-zones`). Parking search already worked; the box on Permit zones was removed. Suggestion was: Make search work, or replace it with a plain label. |
| 7 | Report a street issue | Back throws away the photo and answers with no warning. | `151-street-photo`, `152-streets-draft-after-back` | Medium | **Fixed** (`organisation/23-discard-report`). Suggestion was: Keep the draft, or ask "Discard this report?" |
| 8 | Street report saved | Says "has not been submitted" and "Submitted" on the same screen. "Saved locally" is technical. | `101-margaret-report-submitted` | Medium | **Fixed** (`organisation/24-street-report-received`). Suggestion was: Use one message, like the repair screen: "Your report has been saved". |
| 9 | Edit location | "Sample location label" and "Use sample location" sound like your own address will be ignored. | `95-margaret-edit-location` | Medium | **Fixed** (`organisation/22-street-report-moved-pin`). Suggestion was: Use "Address" and "Save". |
| 10 | Bottom menu | With the largest font, names are cut to "Park…", "Stre…", "Hou…", "Pro…". | `90-margaret-home`, `92-margaret-report` | Medium | **Fixed** (`fixes/36-dark-large-home`). Suggestion was: Limit the size of menu labels so they fit. |
| 11 | Home after sign-in | The keyboard opens by itself and covers the services. | `19-resident-home`, `90-margaret-home` | Medium | **Fixed** (`fixes/13-resident-home`). Suggestion was: Clear focus after sign-in. |
| 12 | Rent account, Clean Air Zone | Opened from Home, but Back goes to Housing or Parking. | `09-after-back-from-rent`, `82-caz-back` | Medium | **Fixed** (`fixes/24-back-to-home`). Suggestion was: Make Back return to the screen you came from. |
| 13 | Profile (guest) | A guest has no "Sign in" button. They must tap "Sign out" to sign in. | `06-guest-profile` | Medium | **Fixed** (`fixes/06-guest-profile`). Suggestion was: Show "Sign in" to guests. |
| 14 | Home, Housing (guest) | Guests see "Your latest repair", 3 repairs and a rent balance that are not theirs. | `02-guest-home`, `08-guest-rent` | Medium | **Fixed** (`fixes/01-guest-home`). Suggestion was: Ask guests to sign in for personal pages. |
| 15 | Rent reminder | Tapping the notification opens Home, not the rent page. | `47-rent-notification`, `153-notification-retest` | Medium | **Fixed** (`fixes/26-reminder-opens-rent`). Suggestion was: Open Rent account from the notification. |
| 16 | Repair progress | Says "Appointment booked" but gives no date or time. | `145-resident-repair-after` | Medium | Let staff set a date and show it. |
| 17 | Report a repair | A leak gets no "Is this an emergency?" advice. | `22-repair-problem` | Medium | **Fixed** (`fixes/14-emergency-notice`). Suggestion was: Show an emergency message for leaks and electrical faults. |
| 18 | Staff screens | "Saved on this device" stays and also appears on Parking and Analytics, where nothing was saved. | `136-daniel-parking`, `137-daniel-analytics` | Medium | Use a short message that disappears. |
| 19 | Landscape, largest font | The repair form first shows no rooms, only Next. The street form shows one line while typing. | `123-land-repair`, `126-land-typed` | Medium | Let Next scroll with the page in landscape and hide the menu while typing. |
| 20 | Whole app | "Isn't responding" appeared once, when opening Streets just after restarting the app and turning the internet on. The emulator was very busy; it did not happen again in 7 restarts. | None | Medium | Test on a real phone. Start-up took about 4 seconds here. |
| 21 | Parking | Distances do not match the map. "0.8 mi" North Gardens is pinned far north of the centre. | `59-tom-multistorey` | Medium | Work out the sample distance from the pin. |
| 22 | Parking details | A multi-storey is listed only as "Car Park". The filter window uses different types from the buttons. | `60-tom-carpark-details`, `65-parking-filters` | Medium | **Fixed** (`organisation/18-find-parking`). Suggestion was: Use the same type names everywhere. |
| 23 | Parking list | The grey handle looks draggable but does not move. With the largest font you see one car park at a time. | `113-margaret-parking` | Medium | Make the list expand, or remove the handle. |
| 24 | Permit zones | Says "You are inside Zone CM" without using your location. | `148-offline-permit` | Medium | **Fixed** (`organisation/19-permit-zones`). Suggestion was: Say "College Road is in Zone CM". |
| 25 | Permit zones, largest font | The notice covers much of the map and the "Zone CM" label. | `108-margaret-permits` | Medium | **Fixed** (`organisation/19-permit-zones`). Suggestion was: Move the notice below the map. |
| 26 | Clean Air Zone | After pressing the keyboard tick, the keyboard covers part of the result. | `80-caz-van` | Medium | **Fixed** (`fixes/28-caz-result`). Suggestion was: Close the keyboard when the result appears. |
| 27 | Home | A new street report does not show on Home, only repairs. The mockup shows a street report card. | `107-home-after-report` | Medium | **Fixed** (`fixes/22-home-with-repair`). Suggestion was: Add the "Your street report" card. |
| 28 | Profile | "Clear my data" keeps repairs, street reports and photos. | `154-clear-my-data` | Medium | **Fixed** (`fixes/32-profile-saved`). Suggestion was: Rename it "Clear my details", or clear everything. |
| 29 | Profile | No settings or language choice, unlike the mockup. With the app set to Arabic, the layout flips but the words stay English. | `06-guest-profile`, `156-arabic-home` | Medium | Add the language screen and translations, or note it as out of scope. |
| 30 | Photos step | "Photos help the repair team" but "are not sent anywhere". | `26-repair-photos` | Medium | **Fixed** (`fixes/17-photos-empty`). Suggestion was: Remove one of the two messages. |
| 31 | Many screens | "Sample", "fictional" and "prototype" repeat so often they hide the useful text. | `60-tom-carpark-details`, `92-margaret-report` | Medium | **Fixed** (`organisation/18-find-parking`). Suggestion was: Use one clear demo notice per screen. |
| 32 | Home, dark mode | The header is a large bright blue block. | `90-margaret-home` | Low | **Fixed** (`fixes/38-dark-home`). Suggestion was: Use a dark teal header in dark mode. |
| 33 | Sign in | No warning before the lock and no countdown. The "blocked for 30 seconds" message stays after the time is up. | `17-wrong-password-5`, `18-after-lockout` | Low | **Fixed** (`fixes/10-lock-countdown`). Suggestion was: Show a countdown and clear it at zero. |
| 34 | Sign in | No "Forgot password" or "Create account". | `01-first-launch` | Low | Add a short line saying only demo accounts work. |
| 35 | Camera refused | Says to use Settings but has no button, unlike the rent reminder. | `28-camera-refused` | Low | Add "Open settings". |
| 36 | Dates | Three styles: "6 Dec 2026", "2026-12-06", "Mar 31, 2027". | `39-my-repairs`, `144-resident-my-reports`, `148-offline-permit` | Low | **Fixed** (`organisation/27-staff-reports`): street reports, staff reports and permits now match too. Suggestion was: Use "6 Dec 2026" everywhere. |
| 37 | Find my location | Took over 10 seconds, then showed "5290.1 mi" when outside Bristol. | `73-location-bristol` | Low | Show "You seem to be outside Bristol". |
| 38 | Profile | Asks for an email when already signed in with one. Saving an empty form says "Profile saved". | `49-resident-profile`, `51-edit-profile-empty-save` | Low | **Fixed** (`fixes/31-profile-email-filled`). Suggestion was: Fill in the email and don't save an empty form. |
| 39 | Repair saved | No "Done" or back arrow. Title says "received" but the text says "saved". | `37-repair-submitted` | Low | **Fixed** (`fixes/19-repair-received`). Suggestion was: Add "Done" and use one word. |
| 40 | Report a repair | With the keyboard open, the title and Next disappear. The short-text error is slightly cut off. | `24-repair-typing`, `25-repair-short-description` | Low | **Fixed** (`fixes/16-repair-error`). Suggestion was: Resize the page above the keyboard and scroll to errors. |
| 41 | Photos step | "Tap Next to continue without them" stays after adding a photo. The text touches the photo box. | `33-repair-photo-taken` | Low | **Fixed** (`fixes/18-photo-added`). Suggestion was: Hide the hint and add a gap. |
| 42 | Clean Air Zone | The example plate AB12 CDE is not found when you try it. | `79-caz-unknown` | Low | **Fixed** (`fixes/28-caz-result`). Suggestion was: Use a sample plate that works. |
| 43 | Rent account | "Debug: show test reminder now" is visible. | `44-rent-reminder-on` | Low | **Fixed**: no change needed. It is only in debug builds; the release APK was checked. Suggestion was: Hide it for the demo (check if the release build already does). |
| 44 | Streets | The tab opens straight on a form, while Housing opens a menu. Tapping the tab again does not return to its start. | `04-guest-streets`, `104-streets-tab-again` | Low | **Fixed** (`organisation/16-resident-streets-menu`). Suggestion was: Make the tabs behave the same way. |
| 45 | Streets wording | "Issue type" on the form, "issue category" in the error. | `99-margaret-hidden-error` | Low | **Fixed** (`ParkingAndStreetsUiTest`). Suggestion was: Use "issue type" in both. |
| 46 | Maps with no internet | The map goes blurry with no "You're offline" message. | `147-offline-parking-panned` | Low | Show a small offline message. |
| 47 | Scrolling Home or Sign in | Text slides under the clock and battery icons. | `91b-margaret-home-scrolled`, `88-margaret-login-typing` | Low | **Fixed** (`fixes/37-dark-large-home-scrolled`). Suggestion was: Keep content below the status bar. |
| 48 | Mockup differences | Missing: sign-in landscape picture, Home photo, car park photos, camera flash, photos in My reports, some rent menu rows. Menu icons differ. | `01-first-launch`, `03-guest-parking`, `150-street-camera`, `46-rent-bottom` | Low | Match the mockups, or note the agreed changes. |

## 3. Top 5 to fix first

1. **Hide a person's data after sign-out** (issue 1). It is a privacy problem, and fixing guest access (13, 14) fits with it. *Shared.*
2. **Let people save their own permit** (issue 2). The only task nobody could finish. *Omar.*
3. **Make the street report location real** (issues 3, 4 and 9). Staff are sent to the wrong street. *Omar.*
4. **Fix the street form's hidden error and lost draft** (issues 5 and 7). Submit looks broken, and Back loses work. *Omar.*
5. **Make the search boxes work, or remove them** (issue 6). Tom would try this first. *Omar.*

**Quick wins for Mohammad:** Back from Rent and Clean Air Zone (12), the rent notification (15), and the keyboard covering the Clean Air Zone result (26).

## What I could not fully test

- **Distances in Bristol:** the emulator's location stayed in California.
- **Maps that were never loaded:** with the internet off, I only saw maps already saved on the phone.
- **A real phone:** speed and the camera may be different.
- **Phone settings:** font size, dark mode, rotation and some permissions were changed with adb, not through the Settings app.
