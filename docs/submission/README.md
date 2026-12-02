# Assessment handover

Source: the supplied `UFCF7H-15-3 Mobile Applications  2026-27 Mainsit COURSEWORK.docx`, sections 1.1, 1.2 and 9. Deadline stated there: **before 14:00 UK time on 7 January 2027**.

## Required individual submission

The brief requires one ZIP named `MACoursework_GroupID_StudentNumber.zip`, containing:

1. Stage 2 design document in Word or PDF; the same agreed design document for both members.
2. Stage 3 contribution mini report in Word or PDF, agreed and signed by both members, including development environment and emulator details.
3. Android Studio project, including code and resources.
4. Group video file(s), totalling less than eight minutes, or a video link in the mini report. Every member demonstrates and explains their own code.

The student number is held only in the local generated report/package. Group ID has not been supplied. The output ZIP is a review package until its filename, signatures and video are completed. Generated Word files and submission ZIPs are excluded from this public repository.

## Ownership

Omar: Admin/Staff features (Reports, Map, Analytics, Parking editing), Parking and Streets. Mohammad: Home dashboard, Profile, Login and roles, the admin section shell and its Repairs tab, Housing (repairs and rent) and Clean Air Zone. Shared work covers navigation integration, common components, testing and assessment deliverables.

**Current app (2 December 2026):** the full Home dashboard and Profile are on `main` (PR #8). The app opens on Login with guest, resident and admin demo accounts. An admin gets a separate admin section with its own bottom tabs (Reports, Repairs, Parking, Analytics, Account) (PR #10). Earlier statements that Home/Profile were removed or are placeholders, and that Admin is reached through Profile → Admin dashboard, describe 25 November and are superseded.

## Prepared material

- `Contribution_Mini_Report.docx`: contribution/environment record for both members to review and sign. **Must be regenerated before signing:** the 25 November draft says Home/Profile are not implemented, which is no longer true. This supersedes the earlier `Contribution_Mini_Report_Review.docx`. Home/Profile is assigned to Mohammad and Admin to Omar; no signature, authorship or peer approval is fabricated.
- `Design_Document_Review.docx`: review copy of the existing design draft (**needs updating** for the Home dashboard, Profile, Login and admin section added after 25 November), with named owners, corrected implementation choices, approved mockups and implementation changes distinguished from the original proposal. The original Desktop document is preserved.
- [Omar walkthrough](omar-walkthrough.md): timed code/UI explanation and rehearsal questions.
- [Final verification](../evidence/finalization/README.md): actual test results and screenshot evidence.
- `tools/package-submission.ps1`: creates the review ZIP from tracked project files and the documents, excluding local caches, credentials and build directories.

To regenerate the mini report, install `docx` with `npm install --prefix .tooling docx`, put your numeric `studentNumber` in the ignored `.tooling/submission-details.json`, and run `node tools/build-mini-report.cjs`. Close the generated report in Word before regenerating it. The design-copy helper accepts the source DOCX path and requires `python-docx` in `.tooling/python`.

After reviewing the documents, run `tools/package-submission.ps1 -GroupId YOUR_GROUP_ID -StudentNumber YOUR_STUDENT_NUMBER`. Do not publish generated assessment documents or archives to the public repository.

## Remaining student actions

- Confirm Group ID and Mohammad's student number; review the design and contribution text together.
- Both members sign the mini report and supply the final video or accessible link.
- Mohammad's Housing repair Photos step still says "coming soon"; it is either implemented or stated as a known limitation.
- All feature work is merged into `main` (latest: PR #10, 1 December 2026). Reviews are recorded in `contributions.md`.
- Update the design document and regenerate the mini report for the final app (see above).
- Check Blackboard for any later assessment announcements before uploading individually.

## Use of AI

Section 9 permits support from GenAI and requires understanding, checking and acknowledgement when its contribution is significant. The mini report includes a factual acknowledgement of coding, debugging, testing and documentation assistance. Both students must review it against their own use and explain all submitted code themselves.
