# Technical decisions

| Area | Decision and rationale |
|---|---|
| Platform/UI | Native Kotlin, Jetpack Compose and Material 3; shared controls, theme tokens and string resources. |
| Architecture | Feature-based MVVM with repositories and observable state. |
| Persistence | Shared Room database for repairs/reports; DataStore for profile, session, permits and reminder settings. Schema migrations preserve earlier records and photo references. |
| Authentication | Local fictional resident/staff accounts with salted PBKDF2 hashes, lockout and route checks. Guest views exclude personal records. No Council identity service is connected. |
| Parking | Read-only Council Pinpoint layer 180; preserve unknown fields, cache successful responses and expose refresh/failure state. No staff editor for provider records. |
| Permit geography | Council layer 204 polygons, including holes/multipart geometry. Postcode-centre and device-point matching are approximate; official Council links provide rules. Personal permits remain local. |
| Postcodes | Postcodes.io resolves saved postcode centres for Parking/permit personalisation. Explicit device location takes precedence. |
| Maps/directions | osmdroid/OpenStreetMap with identifying user agent, device caching, limited concurrent requests and visible attribution; external Maps intents provide directions. No bulk tile download. |
| Streets location | Bristol address lookup and an adjustable map pin. The saved pin coordinates are explicit; address/geocoding failures retain usable manual placement. |
| Photos | CameraX/system picker with bounded private imports, unique files, loading/error previews and restricted deletion. Up to three photos per report/repair. |
| Notifications | WorkManager-backed opt-in permit/rent reminders with permission handling and cancellation. |
| DVLA | Separate Node backend holds the key; Android uses a separate pilot token. Selected vehicle fields are returned without registration logging. Local debug loopback HTTP is allowed; release access requires HTTPS. |
| CAZ | Vehicle details and prototype rules do not establish an official charge or exemption; the official checker remains available. |
| Scope | Reports/repairs, rent, personal permits and sign-in are local demonstrations. No live report submission, payment or tenancy-account access. |

Original design concepts and earlier decisions are retained in dated meeting notes and evidence; current verified integrations supersede the earlier sample-only parking/permit decisions. Feature responsibilities are listed in implementation-plan.md and contributions.md.
