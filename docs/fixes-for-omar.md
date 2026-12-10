# Text fixes for Omar's screens

Applied on `fix/review-regressions` on 10 December 2026. Existing equivalent wording was retained where earlier fixes had already addressed the item; the tables below preserve the original handover.

From the final review's text items T4, T9 and T23–T27 ([final-review.md](final-review.md)). Mohammad applied them in his own string file (`app/src/main/res/values/strings.xml`). The places below are in Omar's string files, so they were left alone. Paths are under `app/src/main/res/values/`, and line numbers are from branch `fix/mohammad-review`.

The words chosen in Mohammad's screens, so both halves of the app match:

- "…" (one character), not "...".
- "Example" for anything made up. Not "demo", "sample", "demonstration" or "prototype".
- "Phone", not "device".
- "Use my location" for the location button.
- "OK" on dialog buttons.
- Lower-case "council" in the middle of a sentence, unless it is the full name "Bristol City Council".

## T4 – Loading messages: use "…"

| File | Line | Current text | Suggested text |
|---|---|---|---|
| parking_strings.xml | 92 | Fetching Bristol parking locations... | Fetching Bristol parking locations… |
| parking_strings.xml | 106 | Finding your saved postcode... | Finding your saved postcode… |
| permit_strings.xml | 70 | Loading Council permit zones... | Loading council permit zones… |
| permit_strings.xml | 74 | Finding your location... | Finding your location… |
| street_strings.xml | 82 | Looking up address... | Looking up address… |

## T9 – "Example", not demo / sample / demonstration / prototype

| File | Line | Current text | Suggested text |
|---|---|---|---|
| parking_strings.xml | 81 | Sample car parks on OpenStreetMap · not live data | Example car parks on OpenStreetMap · not live data |
| parking_strings.xml | 84 | Sample parking locations (%1$d) | Example parking locations (%1$d) |
| permit_strings.xml | 62 | Sample Zone %1$s drawn for demonstration only. This is not a real permit zone boundary. | Example Zone %1$s, drawn as an example only. This is not a real permit zone boundary. |
| permit_strings.xml | 81 | Sample resident permit and reminder | Example resident permit and reminder |
| permit_strings.xml | 82 | …The permit below and its expiry reminder are demonstrations stored on this phone, not your Council permit account. | …The permit below and its expiry reminder are examples stored on this phone, not your council permit account. (T19 also asks for "above" if the permit moves.) |
| street_strings.xml | 77 | Fictional sample location | Example location |
| street_strings.xml | 78 | Fictional demonstration data. Reports, statuses and photos are saved only on this device. | Example data. Reports, statuses and photos are saved only on this phone. |
| street_strings.xml | 79 | Prototype report only - this has not been submitted to Bristol City Council. | Example report only – this has not been sent to Bristol City Council. |

## T23 – Confirmation screens: same punctuation

No change needed. Street line 67 already ends with a full stop ("Keep this reference to track your report."). The repair screen now matches it: "Keep this reference to track your repair."

## T24 – "Phone", not "device"

| File | Line | Current text | Suggested text |
|---|---|---|---|
| dashboard_strings.xml | 12 | Saved on this device. | Saved on this phone. |
| parking_strings.xml | 52 | No maps app or web browser is available on this device, … | No maps app or web browser is available on this phone, … |
| parking_strings.xml | 108 | Nearest to your device location. Straight-line distances. | Nearest to your location. Straight-line distances. |
| permit_strings.xml | 21 | We'll send a notification on this device %1$d days before … | We'll send a notification on this phone %1$d days before … |
| permit_strings.xml | 22 | Reminder set for %1$s at 9am on this device. | Reminder set for %1$s at 9am on this phone. |
| street_strings.xml | 23 | Up to %1$d photos. They stay on this device and are not sent anywhere. | Up to %1$d photos. They stay on this phone and are not sent anywhere. |
| street_strings.xml | 41 | This device has no camera. … | This phone has no camera. … |
| street_strings.xml | 83 | Search uses your device geocoding service … | Search uses your phone's address lookup … |

## T25 – One label for the location button: "Use my location"

| File | Line | Current text | Suggested text |
|---|---|---|---|
| parking_strings.xml | 16 | Find my location | Use my location |
| parking_strings.xml | 19 | …tap Find my location again or allow location… | …tap Use my location again or allow location… |
| parking_strings.xml | 21 | …then tap Find my location again. | …then tap Use my location again. |
| parking_strings.xml | 97 | Use Find my location for distance | Tap Use my location for distance |
| parking_strings.xml | 107 | …Check it in Profile or use Find my location. | …Check it in Profile or tap Use my location. |
| parking_strings.xml | 109 | …or use Find my location. | …or tap Use my location. |
| permit_strings.xml | 75 | …Check your saved postcode or use Find my location. | …Check your saved postcode or tap Use my location. |
| permit_strings.xml | 76 | Save a postcode in Profile or use Find my location to check a zone. | Save a postcode in Profile or tap Use my location to check a zone. |

## T26 – Dialog buttons: "OK"

| File | Line | Current text | Suggested text |
|---|---|---|---|
| parking_strings.xml | 53 | Understood | OK |

`permit_date_ok` (permit_strings.xml line 50) already says "OK".

## T27 – Lower-case "council" in the middle of a sentence

A capital at the start of a sentence, or in "Bristol City Council", stays as it is.

| File | Line | Current text | Suggested text |
|---|---|---|---|
| parking_strings.xml | 90 | Council-listed total capacity: … | (start of sentence: keep) |
| parking_strings.xml | 93 | …Showing saved Council locations; … | …Showing saved council locations; … (T31 suggests new wording for the whole line) |
| parking_strings.xml | 98 | …? Council details may be outdated; … | (start of sentence: keep) |
| parking_strings.xml | 103 | This Council feed does not currently provide … | This council feed does not currently provide … (or the T14 wording) |
| permit_strings.xml | 60 | …Open the official Council page below for these details. | …Open the official council page below for these details. |
| permit_strings.xml | 66 | Map of real Council parking-zone boundaries. … | Map of real council parking-zone boundaries. … |
| permit_strings.xml | 70 | Loading Council permit zones... | Loading council permit zones… |
| permit_strings.xml | 71 | Council permit-zone boundaries loaded. | (start of sentence; T12 suggests "Permit zones updated.") |
| permit_strings.xml | 72 | …Showing saved Council boundaries; … | …Showing saved council boundaries; … |
| permit_strings.xml | 77 | …in the Council dataset. | …in the council's data. |
| permit_strings.xml | 82 | The boundaries above are real Council data. … your Council permit account. | The boundaries above are real council data. … your council permit account. |

## Navigation note (no change needed)

Clean Air Zone now highlights the Parking tab when it is opened from Home, because its tile is under Parking. This was done in the app-level navigation (`AppDestination.kt` and `BristolCityCompanionApp.kt`); no Parking or Streets screen file was changed. When Clean Air Zone is opened from the Streets menu (`StreetIssueNavigation.kt` line 59), Streets stays highlighted, as the user is still in that tab. If the Streets menu entry is ever removed, nothing else needs changing.
