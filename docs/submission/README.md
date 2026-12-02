# Assessment submission

The supplied coursework brief requires an individual ZIP named `MACoursework_GroupID_StudentNumber.zip`, containing the shared Stage 2 design, signed Stage 3 contribution mini report, Android Studio project including source/resources, and group video file(s) or a video link in the mini report. Total video runtime must be less than eight minutes; both students demonstrate and explain their own code.

## Current files

- `Bristol-City-Companion-Design-Document.pdf`: the template-aligned design with source-checked research, 24 wireframes, supported original/refined composites and current implementation boundaries. The previous PDF is preserved privately.
- `Contribution_Mini_Report.docx`: current contribution/environment record, unsigned until both students agree. Student identifiers remain in ignored local settings and generated documents; missing identifiers await confirmation.
- `omar-walkthrough.md`: current 7:40 group rehearsal guide, including individual code explanations and limitations.
- `../evidence/template-alignment/README.md`: actual final checks, commands and retained device evidence.

Home/Profile, local resident/guest/admin sign-in and separate staff navigation are implemented. Omar's original work covers Parking, Streets and staff report/parking management; Mohammad's includes Home, Profile, Housing, CAZ, authentication and repair administration. The newer three-photo/schema-v3 and bridge-icon changes from Mohammad are integrated. Parking search, Street coordinates, private-photo hardening and integration are separately acknowledged as Codex-assisted work requested by Omar, for both students to review and understand. Historical placeholder descriptions in earlier evidence are superseded by the current source and mini report.

## Package

Regenerate the unsigned mini report with `node tools/build-mini-report.cjs`. Its local student number is read from ignored `.tooling/submission-details.json`; never fabricate signatures or contribution agreement.

Create an incomplete review package with (use a new label to preserve earlier archives):

```powershell
.\tools\package-submission.ps1 -StudentNumber YOUR_STUDENT_NUMBER -Review -ReviewLabel template-aligned
```

After both students review/sign the mini report and finish the video:

```powershell
.\tools\package-submission.ps1 -GroupId YOUR_GROUP_ID -StudentNumber YOUR_STUDENT_NUMBER -VideoPath C:\path\group-video.mp4
```

The script includes the replacement PDF, mini report, and current project files including new uncommitted source. It excludes caches, build outputs, local SDK settings, IDE files and private tooling. Review packages are explicitly labelled and never treated as final submissions. Existing archives are preserved rather than overwritten. If using a video link instead, place it in the signed mini report, verify marker access, and package the four required deliverables manually.

Each student uploads individually. An APK alone does not replace the Android Studio project. Check the final ZIP by opening it before upload. The brief's stated deadline is before 14:00 UK time on 7 January 2027; check Blackboard for subsequent announcements.

## Remaining human inputs

Confirm Group ID and Mohammad's number; both review the final attribution and AI acknowledgement, understand the code and sign the report; record the spoken group video and check its runtime/access. The assessment branch and PR are updated separately; human peer approval, a merge to main and coursework submission remain distinct.

## Design source

`Bristol-City-Companion-Design-Document.docx` is the editable source for the revised PDF. The final ZIP uses the PDF. `tools/build-design-document.py` loads the supplied template and replaces its prompts with supported original concept assets and explicit refinement diagrams. Pass `--template PATH` if the retained private template is not available. It uses python-docx, PyMuPDF and Pillow from the local document tooling. Render the Word file to PDF and inspect every page after editing. Both members submit the same agreed design.

## Public GitHub design

The identified submission documents and ZIPs stay local. A public copy without student numbers is available at `../design/Bristol-City-Companion-Design-Document.pdf`. Generate its Word source with `python tools/build-design-document.py --public`, then render `.tooling/github-design/Bristol-City-Companion-Design-Document.docx` to that PDF. The private source uses the ignored local student-number settings.
