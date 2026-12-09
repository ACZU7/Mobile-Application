// Run after npm install --prefix .tooling docx. This generates an unsigned review document.
const fs = require('fs');
const path = require('path');
const { Document, Packer, Paragraph, TextRun, HeadingLevel, PageBreak, Footer, PageNumber } = require('../.tooling/node_modules/docx');
const out = path.join(__dirname, '../docs/submission/Contribution_Mini_Report.docx');
const { studentNumber } = JSON.parse(fs.readFileSync(path.join(__dirname, '../.tooling/submission-details.json'), 'utf8').replace(/^\uFEFF/, ''));
if (!/^\d+$/.test(studentNumber)) throw new Error('Provide your studentNumber in the local .tooling/submission-details.json file.');
const heading = text => new Paragraph({ text, heading: HeadingLevel.HEADING_1, spacing: { before: 180, after: 100 } });
const para = text => new Paragraph({ children: [new TextRun(text)], spacing: { after: 120 } });
const page = () => new Paragraph({ children: [new PageBreak()] });
const children = [
  new Paragraph({ text: 'Bristol City Companion contribution mini report', heading: HeadingLevel.TITLE }),
  para('UFCF7H-15-3 Mobile Applications | 2026/27 | Updated 2 December 2026'),
  para('Review copy — requires both members’ agreement and signatures. This record identifies the implemented work and development environment for individual assessment.'),
  para(`Omar Abdelatty: ${studentNumber}. Mohammad AlAbwah: student number to confirm. Group ID: to confirm.`),
  heading('Individual contributions'),
  para('Omar Abdelatty — Parking finder, sample-data model and repository, type/area/EV filters, details, confirm-before-opening directions and no-handler fallback; on-request location permission and distance ordering; sample permit/zone screen, DataStore and WorkManager expiry reminder; Street Issue validation, optional CameraX/gallery photos, local confirmation/reference/status and Room persistence; real OpenStreetMap maps; local Admin/Staff dashboard with report status/category filters, map, counts, persisted status changes and editable parking samples. Added tests, device evidence and integration fixes.'),
  para('Omar evidence: ui/parking, ui/streetissues, ui/maps, ui/dashboard/ReportsScreen.kt and its supporting DashboardViewModel; data/model/CarPark.kt and StreetReport.kt; ParkingRepository, StreetReportRepository, StreetReportEntity/Dao and AppDatabase migration; ParkingAdminTest, StreetStorageTest, DashboardUiTest, ExternalFlowUiTest and StreetPersistenceTest. Detailed commits and screenshots are indexed in contributions.md and docs/evidence/.'),
  para('Mohammad AlAbwah - Home dashboard with greeting/search/service routing and latest repair; persistent editable Profile; Login and resident/guest/admin sessions, password verification and lockout; separate admin navigation and route guards; Housing repair wizard, validation, confirmation/progress and Room persistence; sample rent account/history/reminders; CAZ validation, sample rules and official-checker hand-off; repair administration and repair analytics; the later docs/final-cleanup branch adds three optional repair photos, schema-v3 migration, the bridge launcher and notification icons. The current merged source contains these features; earlier placeholder descriptions are superseded.'),
  para('Mohammad evidence: ui/home, ui/profile, ui/auth, ui/admin, ui/housing, ui/cleanairzone, domain/auth, domain/cleanairzone; AuthRepository, ProfileRepository, RepairRepository and RentRepository. Original authorship is recorded in Git history, including the Home/Profile, authentication and admin/Housing pull requests. Both members must confirm the final attribution.'),
  para('Final improvements requested by Omar on 2 December 2026: integration of the three-photo branch by Mohammad while preserving private-import validation, loading/error previews and failure recovery; working parking search; street-report device coordinates with permission-denied fallback; regression tests, report/photo backup exclusions, current contribution/environment documentation and packaging. These integration changes included AI assistance and are recorded separately from the original implementation by Mohammad.'),
  para('Shared work — requirements, design, navigation, integration, testing and demonstration. Integration and automated verification included AI assistance. Peer review and the contribution agreement are recorded separately.'),
  page(),
  heading('Development and execution environment'),
  para('Native Android project; Kotlin language; Jetpack Compose and Material 3; feature-based MVVM; Navigation Compose. Minimum SDK 26, compile SDK 36 and target SDK 36. Android Gradle Plugin 9.4.1; Gradle wrapper 9.6.0; Compose compiler plugin 2.2.10; Compose BOM 2024.09.00; Navigation Compose 2.9.5.'),
  para('Room 2.8.4, DataStore 1.1.7, WorkManager 2.10.3, CameraX 1.4.2, Coil 2.7.0 and osmdroid 6.1.20. The current AGP version provides built-in Kotlin support; the version catalogue’s Kotlin entry identifies the Compose compiler plugin version. Exact resolved dependencies are reproducible through the checked-in Gradle files.'),
  para('Primary final emulator: Medium_Phone_API_37.0, Android API 37, x86_64. Normal display 1080 × 2400 at 420 dpi; simulated tablet and landscape/RTL configurations are documented with the evidence. This does not establish testing on an independent physical device. The local JDK comes from Android Studio’s bundled jbr; exact IDE/JDK build is recorded in the final verification log.'),
  para('Open the project root in Android Studio, install SDK 36, select a JDK compatible with the checked-in Gradle/AGP versions, synchronise Gradle and run the app configuration. The application ID is com.example.mobileapplication. Internet is needed for fresh map tiles; local reporting and sample lists work without live Council services.'),
  heading('Verification and limitations'),
  para('Build/unit/lint command: gradlew.bat testDebugUnitTest assembleDebug assembleRelease lintDebug. Device command: gradlew.bat connectedDebugAndroidTest. Latest integrated unit checks: 335 JVM tests passed with no failures or errors; debug/release builds and lint passed. The current verification record is docs/evidence/template-alignment/README.md. New regression tests cover retaining a repair photo through a failed write and retry, Room reopen, readable private image copies and Street coordinate persistence. It records actual results and distinguishes earlier screenshots from fresh checks. Permission/reboot cases require their documented setup and are skipped by the default suite; skipped checks are not reported as passes.'),
  para('Council parking locations and permit boundaries use public read-only feeds. Postcodes.io supplies approximate postcode centres; DVLA vehicle details require a separately configured private backend. Reports, repairs, rent and personal permit records remain local. The app does not submit real reports, accept payment, access a Council account or make an official CAZ decision. Local demo sign-in separates resident, guest and admin routes; it is not a connection to Council identity systems. Repair photos are optional and stored privately, with up to three attachments per repair. Reminder scheduling survived an actual emulator reboot and cancellation was verified. Natural future delivery, TalkBack and physical camera flash remain unverified.'),
  para('Design changes: OpenStreetMap tiles replace illustrated maps. Street reports support current-location coordinates, Bristol address lookup and explicit manual pin placement. Address lookup updates the pin; the final coordinates are checked before local submission. Home, Profile and local sign-in are implemented. Staff use separate Reports, Repairs, Analytics and Account tabs; Map is within Reports. Report lists share Room; preferences use DataStore. These changes preserve the pilot concept.'),
  page(),
  heading('Sources and assistance'),
  para('The revised design includes source-checked Council/comparable-app research, the supplied template structure, dated wireframe refinements and supported original/refined composites. Document editing included AI assistance. Third-party libraries are declared in gradle/libs.versions.toml and app/build.gradle.kts. Map attribution remains visible. Material icons and the project’s bridge vector are reused; Council parking/permit feeds are read-only; Council account integration is not provided.'),
  para('AI assistance: OpenAI Codex assisted Omar with implementation, debugging, automated tests, emulator verification, integration and documentation. Individual authorship is retained in Git history and the contribution record. Final contribution agreement is recorded by the student signatures.'),
  heading('Video and sign off'),
  para('Group demonstration video: to be recorded by both members; total runtime must be less than eight minutes. Video filename or accessible OneDrive link: __________________________________________.'),
  para('We agree that the reviewed contribution descriptions fairly represent our respective work and that we understand the code and results submitted. Signing this record does not imply that the unsigned review copy has already been approved.'),
  para(`Omar Abdelatty | Student number ${studentNumber}`),
  para('Signature: __________________________________  Date: __________________'),
  para('Mohammad AlAbwah | Student number: __________________'),
  para('Signature: __________________________________  Date: __________________'),
  para('Group ID: __________________  Final reviewed commit: __________________'),
  para(`Submission filename: MACoursework_GroupID_${studentNumber}.zip. Replace GroupID with the confirmed group identifier; each member uploads individually.`)
];
const doc = new Document({
  creator: 'Bristol City Companion project', title: 'Bristol City Companion contribution mini report',
  styles: { default: { document: { run: { font: 'Calibri', size: 21 }, paragraph: { spacing: { line: 260 } } } } },
  sections: [{ properties: { page: { size: { width: 11906, height: 16838 }, margin: { top: 1000, bottom: 1000, left: 1100, right: 1100 } } },
    footers: { default: new Footer({ children: [new Paragraph({ children: [new TextRun('Bristol City Companion | Review copy | '), new TextRun({ children: [PageNumber.CURRENT] })] })] }) }, children }]
});
Packer.toBuffer(doc).then(buffer => { fs.mkdirSync(path.dirname(out), { recursive: true }); fs.writeFileSync(out, buffer); console.log(out); });
