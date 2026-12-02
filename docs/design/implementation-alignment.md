# Submitted design and implementation alignment - 2 December 2026

The supplied Design Report Template is the structural reference for the revised report. The original template is preserved unchanged locally. Its required headings and their order are retained; its example content is replaced. The template permits restyling. The report uses its section geometry, a current contents page, the actual launcher asset and references.

The brief recommends up to ten pages but explicitly makes this non-strict. The 21-page revision gives 24 screen wireframes, readable requirement tables and supported original/refined composites. New diagrams are explicitly dated after implementation; no pre-development research, interviews or approvals are invented.

| Report scope | Implementation checked | Verification |
|---|---|---|
| FR01-03 Parking search, filters, map/list, details and directions | `ui/parking/ParkingNavigation.kt`, `ParkingViewModel.kt`, `ParkingListScreen.kt`, `ParkingMap.kt`, `ParkingDetailsScreen.kt` | Search combines terms and filters; JVM search/location tests; device search and external hand-off cases |
| FR04-05 Street camera/gallery, explicit GPS, saved report/status | `ui/streetissues`, `StreetReportRepository`, `StreetReportEntity/Dao` | Camera save, location-provider regression, bounded readable private imports, database reopen, staff status tests |
| FR06-07 Repair wizard, up to three optional photos, confirmation/progress | `ui/housing`, `RepairRepository`, `PhotoUriList`, `AppDatabase` | Three-photo UI/serialization/validation tests, failed-write retry, v1/v2-to-v3 migration and database reopen |
| FR08 Prototype CAZ / official checker | `ui/cleanairzone`, `domain/cleanairzone` | Validation and sample/unknown-result tests; no official charge or live vehicle lookup asserted |
| FR09,11-12 Home/Profile/authentication/navigation | `ui/home`, `ui/profile`, `ui/auth`, `RouteAccess` | Integration, persistence, password/lockout and role-guard tests |
| FR10,13 Staff Reports/Repairs/Parking/Analytics/Account | `ui/dashboard`, `ui/admin` | Shared status/filter/count and repair-admin device tests; parking override persistence tests |
| QR01-02 Sample permit/rent reminders | `ui/parking/permit`, `ui/housing/RentReminder.kt` | Pure scheduling tests; explicit consent/denial and actual reboot evidence indexed in the verification record |
| QR03 Local persistence and privacy | Room v3, DataStore, private photo storage, backup rules | Migration/reopen tests and source/lint checks; no independent encryption or cloud-backup exercise claimed |
| Layout, lifecycle, icons and theme | Shared components, theme tokens, adaptive bridge foreground/background/monochrome | Phone and simulated tablet/landscape/150%-text checks; all report pages rendered and inspected |

## Decisions to close gaps

- **Implemented parking search.** The old finder field was read-only. It now searches resolved sample names/addresses/area/type, combines with existing filters and distance sorting, and supports clear/empty states. This makes an existing designed interaction functional.
- **Integrated Mohammad's newer repair implementation.** The `docs/final-cleanup` history is merged into the assessment branch. Its three-photo design and migration supersede the earlier single-photo enhancement. Existing bounded imports, error/loading previews, private storage and failed-save recovery are retained. The real bridge launcher and notification assets are used in the report.
- **Removed unsupported concepts from submitted composites.** Arabic/Polish language switching and translated Settings are excluded. English Profile is documented. The original full concept board remains historical source material, not a promise that every old concept ships.
- **Kept local demonstration boundaries.** No payment collection, live rent/tenancy account, real permit entitlement, Council report upload, live parking occupancy or official CAZ decision is presented as implemented. A Pay rent action explains the demo boundary. The Street address label does not geocode; explicit GPS changes coordinates.
- **Retained supported original designs.** Camera, Street details, My reports and repair Room concepts remain visible, with current refinements explained. New mock-ups are drawn design illustrations, not final-build screenshots disguised as pre-development work.

Current executable verification is recorded in [template-alignment evidence](../evidence/template-alignment/README.md). Historical evidence remains dated. This alignment is not a mark guarantee, human contribution agreement or submission receipt.
