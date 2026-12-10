# UI spec – Bristol City Companion

> **Current status (9 December 2026):** the screens below are the original approved targets. Later changes are recorded in the design document. Notably, screen 3 now uses real Bristol City Council car parks without staff editing, screen 4 now draws the council's real permit-zone boundaries instead of the fictional "Zone CM", screen 8 shows DVLA vehicle details instead of a sample result, and screen 11's staff area has Reports, Repairs, Analytics and Account tabs. The refinement notes at the end of this file give the details.

> The mockups say "Bristol Connect"; the team agreed on 26 Nov 2026 to call the app **Bristol City Companion** everywhere.

The original visual reference is `docs/design/ui-mockups.png`. The template-aligned design report and the implementation refinements below supersede unsupported concepts in that historical board. Preserve the shared layout hierarchy, colours, spacing and controls. Do not implement language switching, payments or official Council decisions merely because an old concept depicts them. Colours below were sampled from the original board.

## Colour tokens

| Token | Hex | Used for |
| --- | --- | --- |
| `primary` (teal) | `#2A565F` | Sign in button, selected filter chip, selected nav item, toggles, "Update" button, links, icons on tiles |
| `accent` (coral) | `#D86347` | Main call-to-action buttons (Submit report, Next, Pay rent), active stepper step, map pins, "Report an issue" icon |
| `success` (green) | `#357544` | Success tick circles ("No charge", "You're up to date") |
| `surface` | `#FFFFFF` | Screen background and cards |
| `surfaceTint` | `#F5FBF8` | Highlighted cards (rent balance, selected room tile, result cards) |
| `chipNeutral` | `#F2F3F5` | Unselected filter chips |
| `plateYellow` | `#EBC038` | UK number-plate input |
| `plateBlue` | `#233471` | "GB" strip on the left of the number-plate input |
| Status – Submitted | bg `#DAE8FB`, text dark blue | Status chip |
| Status – In progress | bg `#F6E0B6`, text dark amber | Status chip |
| Status – Fixed / Completed | bg `#DAEFE1`, text dark green | Status chip |
| Status – New | bg `#F3D2C6`, text dark coral | Status chip (staff) |
| Text primary | near-black `#1C1C1C` | Titles, body |
| Text secondary | grey `#6B6B6B` | Subtitles, dates, references (e.g. REF-231456) |

Put these in `ui/theme/Color.kt` and map them into the Material 3 colour scheme (`primary`, `secondary` = accent, etc.). Never hard-code colours in screens.

## Typography and shape

- Font: a clean sans-serif (system default / Roboto is fine).
- Screen title in top bar: 18sp, SemiBold. Big hero text (e.g. "£0.00", "Good morning, Sam"): 28–32sp, Bold.
- Section headings ("Nearest car parks", "Which room is the problem in?"): 16–18sp, SemiBold.
- Body 14sp; captions, references and dates 12sp in text secondary.
- Corner radius: cards and tiles 12dp; buttons 12dp; chips fully rounded; text fields 10dp.
- Screen padding 16dp; 12dp between cards; 8dp inside small groups.
- Cards: white with a very light border or 1dp elevation, never heavy shadows.

## Shared components (build once in `ui/shared`, reuse everywhere)

- **TopBar**: white, back arrow on the left, left-aligned title. No colour fill.
- **BottomNavBar**: 5 items – Home, Parking, Streets, Housing, Profile – icon above label. Selected = teal icon and label; others grey.
- **PrimaryButton**: full width, 48dp tall, coral fill, white text.
- **SecondaryButton**: full width, white with teal outline and teal text (e.g. "Continue as guest").
- **StatusChip**: small rounded chip using the status colours above.
- **ServiceTile**: square card with a centred icon and a 2-line label underneath (Home grid).
- **SelectableTile**: icon + label tile; selected = teal 1.5dp border and `surfaceTint` background (room picker).
- **Stepper**: numbered circles joined by a line; active = coral filled circle; upcoming = grey outline; labels under each.
- **ListRowCard**: thumbnail or icon on the left, title + secondary line, chevron on the right.
- **OutlinedField**: outlined text field with a leading icon and placeholder.

## Screens

8 December real-data refinement (updated after replacing the failing Overpass provider): keep the Parking screen layout and tokens, but use real Council names and pins in the resident finder, with refresh/service state and source attribution. Show unknown tariff/availability explicitly; mapped capacity is total capacity, not free spaces. Distance requires user location. Area filters are approximate. Staff parking remains a separate sample editor. Street details adds an address search field and shared secondary button below current location; explain provider lookup and approximate postcode positions, and ask the user to check the pin. These refinements supersede sample-only wording for those two resident surfaces.

1. **Login** – Bristol bridge illustration and "Bristol City Companion" title in teal, subtitle "Council services for a cleaner, fairer Bristol"; email and password fields; teal "Sign in"; "or"; outlined "Continue as guest"; landscape illustration at the bottom.
2. **Home** – header image of Bristol with "Good morning, {name}" and "How can we help you today?"; search field; 3×2 grid of ServiceTiles (Find parking, Permit zones, Report an issue, Clean Air Zone, Report a repair, Rent account); "Your latest repair – In progress" card; bottom nav.
3. **Car park finder** - working case-insensitive search over sample names, addresses, area and type; search combines with type/area/EV filters and can be cleared; map with sample pins and nearest-car-park cards showing name, distance, sample spaces/price and details action.
4. **Permit zone checker** – map with the zone shaded coral and the user's dot; result card "You are inside Zone CM, Permit required 9am–5pm Mon–Fri"; "Your resident's permit" card with expiry; "Remind me before it expires" toggle.
5. **Report a street issue – camera** – full-screen camera, close and flash buttons, category chips (Pothole, Street light, Fly-tipping, Graffiti; selected = coral), shutter, gallery and flip buttons.
6. **Report a street issue – details** – photo thumbnail + "Add another photo" tile, location map with address and edit pencil, Issue type dropdown, Description with character counter (0/500), coral "Submit report".
7. **My reports** – filter chips (All, Submitted, In progress, Fixed); top card with photo, title, reference and a 3-stage progress timeline (Submitted → In progress → Fixed, coral dots); list rows with StatusChip and date.
8. **Clean Air Zone checker** – illustration and "Check if your vehicle can drive in Bristol's Clean Air Zone"; yellow UK number-plate input; result card with green tick ("No charge – your vehicle meets the standard"); "Vehicle details" table (Make, Model, Fuel type, Euro standard).
9. **Report a repair** – Stepper with 4 steps: Room, Problem, Photos, Appointment. Step 1 title "Which room is the problem in?" with subtitle; 2×2 grid of SelectableTiles (Kitchen, Bathroom, Bedroom, Living room); coral "Next" at the bottom. Later steps follow the same layout. Step 3 supports up to three optional private CameraX/gallery photos, removal, loading/error previews and permission fallback. Schema v3 migrates prior single-photo repairs without losing them.
10. **Rent account** - sample balance, next payment and payment history; opt-in reminder. Any Pay rent action explains the demonstration boundary and collects no payment. Do not depict live tenancy or payment integration.
11. **Staff area** - separate Reports, Repairs, Analytics and Account tabs. Reports includes status/category filters, count, report cards, status update and Reports/Map selector. Repairs includes status/room filters and up to three attachments. Analytics counts local records; Account signs out. Resident tabs never appear in this area.
12. **Profile / edit** - English profile with name/email/postcode/saved vehicle, Save/Cancel, clear-profile confirmation and sign out. The old Arabic Settings concept is excluded from the submitted scope.

The Street details form also provides **Use my current location**. It updates the map coordinates explicitly; editing the address label does not geocode or move the pin. Map tiles use visible OpenStreetMap attribution. Permit boundaries now come from the Council API. Stored personal permit details and rent figures remain clearly labelled samples; current parking availability remains unavailable.

## Rules for building screens

- Compare the original visual reference and the current template-aligned report; apply the supported refinements above when they differ.
- Use only theme colours, typography and the shared components above.
- All text in `strings.xml`. Icons from Material Symbols, with content descriptions.
- Must also work in dark mode, landscape, on a tablet without breaking the layout. English is the supported language; no translated-language or RTL test claim is made.
- Sample data shown in the UI must be clearly labelled as demonstration data where the implementation plan requires it.

The CAZ registration screen now supports a separate real DVLA vehicle-details lookup through a configured backend. Keep the plate field, shared buttons and detail-card hierarchy from screen 8. Real results show make, colour, fuel, Euro status, year, tax and MOT where provided; missing data stays unknown. Show loading/not-configured/not-found/unavailable states and keep the official CAZ checker available. Do not run demonstration charge rules against real vehicle details. A private DVLA key is configured for local debug testing as of 9 December 2026; no hosted backend is configured.

Profile personalisation refinement: saving a postcode makes Parking resolve its approximate centre through Postcodes.io and order council car parks by straight-line distance. Show the saved postcode and approximation notice. Changes and clearing must remove the old postcode origin; explicit device location overrides an outstanding lookup. CAZ automatically fills and looks up the saved registration when opened or when the saved registration changes. Profile helper text explains these two uses and their providers. Missing DVLA configuration remains explicit. Staff parking editing and its navigation route are removed; resident parking comes from the Council API only.

Permit-zone live-data refinement (8 December): preserve screen 4 map/result/permit/reminder hierarchy and coral boundary colour. Draw real Council polygons including holes and disconnected parts; show source attribution, refresh and explicit loading/cache/error states. Use the saved postcode centre automatically or explicit current location, and show an approximate location-to-boundary match rather than a claim of eligibility or universal hours. Allow zone selection by map or code chips and open the Council rules link. The public API provides boundaries, code, name, status and URL, not personal permits or reliable per-bay operating hours. Keep the reminder section visibly labelled Sample resident permit and reminder.

Interaction correction: tapping a permit-zone code or polygon immediately opens a scrollable dialog with its real Council name, code, status, checked-location relationship, attribution and official-rules action. The selected-zone card also opens this dialog. Do not reuse the old sample zone text for a live selection. Parking map P markers open the matching parking details destination, using the same selected-car-park state as list navigation.

Profile consistency refinement (9 December): Profile is the shared source for the resident vehicle shown in CAZ and the local permit card/form. Saving a vehicle in the permit form also updates Profile. Clearing the vehicle shows Not set rather than restoring a legacy sample plate. Permit zone, reference and expiry remain separate local records; a saved profile alone does not create a permit. Saved postcode changes apply to both nearby parking and permit-zone lookup. Profile and permit forms close only after a successful save and show a retryable error on failure. Preserve the existing layouts, theme tokens and shared controls.


Final review refinements (9 December): Home keeps two columns grouped by service, with Clean Air Zone under Parking and a Search services field that filters those tiles. Landscape uses a scrollable navigation rail; portrait keeps five compact tab labels. Short map screens scroll vertically to their results instead of forcing two narrow columns. Large text increases the map region; buttons have a minimum rather than fixed height.

The resident permit heading is Your resident's permit because it describes the saved local record; the adjacent notice explicitly states that neither the permit nor its reminder is connected to a council account. The form selects real loaded council zone codes, has Cancel, and confirms a successful save. Unsupported parking filters are disabled with an explanation. Nearby results are automatically ordered by straight-line distance, with an active area chip; no manual ordering control is provided.

Signing out asks for confirmation and retains saved profile details. Guest screens hide them, and signing back in restores them. Clear my details remains the explicit deletion action. Street reports have account ownership: guest and legacy reports stay available to staff without becoming a resident's personal reports. A new street report has no assumed address or pin; users choose an address, device location or map point. Guest sign-in opens above the current screen so Back returns to it.

Attachments wrap into rows and open full size. Repair icons use teal; appointment booked and work in progress use distinct labelled status colours. Both submission confirmations have Back, success, reference, details and scrolling actions. Camera permission refusal uses the normal system theme with a settings action; flash is offered only when the selected physical camera supports it. Loading map tiles have visible progress/error feedback, while data-source notices and required attribution remain distinct.

Narrow parking rows place tariff information under the name rather than squeezing it beside the name. Large-text rows omit the redundant P icon, retain a full-width heading and let the permit shortcut scroll with the results. The registration placeholder uses normal text styling, while the bridge introduction stacks on narrow or large-text screens. Navigation rail selection uses the same teal tokens as portrait navigation.

Integration refinement (10 December): keep a separate saved profile for each signed-in account. Street report ownership remains independent and uses the authenticated account, never the editable profile email. Map taps and Use my location reverse-geocode a street address for the report and staff views. If no street name can be found, ask for an address or another map point before saving. The location-refusal state offers Open settings and keeps that action available on return.
