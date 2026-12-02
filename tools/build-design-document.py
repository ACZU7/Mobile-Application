"""Build the revised assessment design, with original concepts and dated refinements.

Uses the project's existing private document dependencies; no student approval is inferred.
"""
from pathlib import Path
import sys
import json

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / '.tooling/python'))
import pymupdf as fitz
from PIL import Image
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ASSETS = ROOT / '.tooling/design-revision/assets'
ASSETS.mkdir(parents=True, exist_ok=True)
PUBLIC = '--public' in sys.argv
OUT = ROOT / ('.tooling/github-design' if PUBLIC else 'docs/submission') / 'Bristol-City-Companion-Design-Document.docx'
OUT.parent.mkdir(parents=True, exist_ok=True)
if not PUBLIC:
    details = json.loads((ROOT / '.tooling/submission-details.json').read_text(encoding='utf-8-sig'))
    student_number = str(details['studentNumber'])
    if not student_number.isdigit():
        raise ValueError('Provide a numeric studentNumber in .tooling/submission-details.json')
TEAL = '2A565F'
CORAL = 'D86347'


def drawing(name, width, height, draw):
    pdf = fitz.open()
    page = pdf.new_page(width=width, height=height)
    draw(page)
    path = ASSETS / f'{name}.png'
    page.get_pixmap(matrix=fitz.Matrix(2, 2), alpha=False).save(path)
    return path


def box(p, rect, label, size=9, fill=(.96, .97, .97), color=(.2, .2, .2)):
    r = fitz.Rect(rect)
    p.draw_rect(r, color=(.65, .68, .69), fill=fill, width=.6)
    result = p.insert_textbox(r + (5, 5, -5, -3), label, fontsize=size,
                              fontname='helv', color=color, align=0)
    if result < 0:
        raise ValueError(f'Diagram text does not fit: {label}')


def wireframes(name, cards):
    def paint(p):
        for i, (title, fields, action, route) in enumerate(cards):
            x, y = 5 + (i % 3) * 176, 5 + (i // 3) * 272
            p.draw_rect((x, y, x+165, y+255), color=(.3, .33, .34), width=1)
            p.insert_textbox((x+7, y+7, x+158, y+34), title, fontsize=10, fontname='hebo')
            top = y+40
            available = 153
            h = min(37, available / len(fields))
            for j, field in enumerate(fields):
                box(p, (x+7, top+j*h, x+158, top+(j+1)*h-4), field, 8)
            box(p, (x+7, y+200, x+158, y+225), action, 8.5, (.89, .91, .92))
            result = p.insert_textbox((x+7, y+231, x+158, y+251), route, fontsize=7.5)
            if result < 0:
                raise ValueError(route)
    return drawing(name, 532, 545, paint)


WF = [
    wireframes('wf-entry-parking', [
        ('W01 Login', ['Bridge / app name', 'Email and password', 'Invalid / locked feedback', 'Local demo accounts notice'], 'Sign in / Continue as guest', 'Resident -> W02; Admin -> W19'),
        ('W02 Home', ['Greeting / saved profile', 'Search six service tiles', 'Parking / Streets / Housing', 'Latest repair card'], 'Choose a service', '5 resident tabs; FR09 / FR12'),
        ('W03 Parking finder', ['Search / type / EV filters', 'Map / sample pins', 'Nearest car park list', 'Location denied / empty list'], 'Find my location / select park', 'W04 details; FR01 / FR02'),
        ('W04 Parking details', ['Selected sample car park', 'Address / hours / price', 'Spaces / EV / sample notice', 'No Maps handler fallback'], 'Confirm -> Open Maps', 'Back -> W03; FR03'),
        ('W05 Permit zone', ['Map / fictional Zone CM', 'Sample address and boundary', 'Permit reference / expiry', 'Notification blocked message'], 'Reminder switch', 'Back -> Parking; QR01'),
        ('W06 Profile / edit', ['Name / email / postcode', 'Saved vehicle registration', 'Edit: fields / validation', 'Clear data confirmation'], 'Save / Cancel / Sign out', 'No staff entry; FR11 / FR12'),
    ]),
    wireframes('wf-streets-housing', [
        ('W07 Camera', ['Live preview / close', 'Street category chips only', 'Capture error / no camera', 'Gallery works if denied'], 'Shutter / gallery / continue', 'Return to calling form'),
        ('W08 Street details', ['Optional photos / remove', 'Map pin + address label', 'Use current location', 'Category / description / errors'], 'Submit report', 'Success W09; failure keeps draft'),
        ('W09 Street saved', ['Local-only confirmation', 'Reference / category', 'Date / saved location', 'Photo / status'], 'View status / Report another', 'FR04; no Council upload'),
        ('W10 My reports', ['All / status filters', 'Photo / reference / date', 'Submitted > In progress > Fixed', 'Empty-filter state'], 'Open report status', 'Staff updates same local record'),
        ('W11 Repair: room', ['1 Room - 2 Problem', '3 Photos - 4 Appointment', 'Room tiles / selection', 'Required-room error'], 'Next', 'W12; Back leaves wizard'),
        ('W12 Repair: problem', ['Selected room retained', 'Problem tiles', 'Description (10+ characters)', 'Inline validation feedback'], 'Next / Back', 'W13; FR06'),
    ]),
    wireframes('wf-housing-caz', [
        ('W13 Repair: photo', ['Optional single attachment', 'Camera or system gallery', 'Preview / loading / error', 'Remove; draft retained'], 'Next / Back', 'Permission refusal does not block'),
        ('W14 Appointment', ['Morning / afternoon / any', 'Required selection error', 'Local-only pilot notice', 'Saving / failure keeps draft'], 'Submit repair request', 'W15; form removed from Back stack'),
        ('W15 Repair saved/status', ['Saved reference and photo', 'Room / problem / appointment', 'Submitted > Booked > In progress', '> Completed; demo status'], 'View progress / Another repair', 'FR07; reads shared Room data'),
        ('W16 Rent account', ['Sample balance / status', 'Next payment / history', 'Tenancy links / demo feedback', 'Reminder consent / blocked'], 'Pay rent (demo) / reminder', 'No payment collection; QR02'),
        ('W17 CAZ checker', ['Yellow number plate field', 'Saved-vehicle shortcut', 'Invalid / unknown / sample result', 'Prototype decision notice'], 'Check / Official checker', 'FR08; browser fallback URL'),
        ('W18 Failure recovery', ['Required fields remain visible', 'Failed write: no false success', 'Photo unreadable: replace/remove', 'No network: local forms work'], 'Correct / retry / continue', 'No live data or offline-map promise'),
    ]),
    wireframes('wf-staff', [
        ('W19 Staff Reports', ['Status / category filters', 'Filtered count / report cards', 'Status selector + Update', 'Reports / Map view selector'], 'Save status', 'Resident list reads shared store'),
        ('W20 Staff Map', ['Same report filters', 'Markers for stored coordinates', 'Attribution remains visible', 'No matching reports state'], 'Select report / change view', 'Inside Reports tab; FR10'),
        ('W21 Staff Repairs', ['Status / room filters', 'Photo / reference / description', 'Next status selector', 'Saving / retry / error feedback'], 'Update', 'Resident My repairs sees change'),
        ('W22 Staff Parking', ['Existing sample car parks', 'Edit spaces / hourly price', 'Type / EV category controls', 'Invalid-value feedback'], 'Save / Cancel', 'Resident finder sees saved override'),
        ('W23 Staff Analytics', ['Street report counts', 'Repair status and room counts', 'Filtered / empty states', 'Local demonstration data only'], 'Change filters / tab', 'No external telemetry; FR10/13'),
        ('W24 Staff Account', ['Signed-in demo admin', 'Local account explanation', 'No resident navigation tabs', 'Sign out clears old back stack'], 'Sign out', 'Login -> resident/guest/Admin'),
    ]),
]


def navigation(p):
    box(p, (175, 5, 355, 48), 'Login / saved session\nRole guard before destination', 10)
    box(p, (5, 78, 325, 153), 'RESIDENT / GUEST\nHome | Parking | Streets | Housing | Profile\nLocal demo flows; no Council identity account', 10)
    box(p, (345, 78, 527, 153), 'ADMIN ONLY\nReports | Repairs | Parking\nAnalytics | Account', 10)
    for end in [(165, 78), (435, 78)]:
        p.draw_line((265, 48), end, color=(.3, .4, .4), width=1)
    box(p, (5, 175, 260, 246), 'Parking -> details -> confirm external Maps\nPermit -> consent -> reminder\nCAZ -> prototype result -> official checker', 9)
    box(p, (277, 175, 527, 246), 'Streets -> camera/gallery -> details -> save\nSaved -> status / My reports\nFailed write -> same draft, no confirmation', 9)
    box(p, (5, 264, 260, 342), 'Housing -> room -> problem -> photo\n-> appointment -> save -> confirmation\n-> progress / My repairs\nRent -> history / reminder / demo payment', 9)
    box(p, (277, 264, 527, 342), 'Staff saves status / parking changes\n       |\nShared Room / preferences\n       |\nResident views observe stored results', 9)
    box(p, (5, 365, 527, 425), 'BACK: inside a task -> preceding screen; resident tab root -> Home -> system exit.\nResident tab stacks are saved/restored. Admin tabs are single screens.\nSign out clears the old area; submitting a repair removes the form from Back history.', 9)


NAV = drawing('navigation', 532, 435, navigation)


def architecture(p):
    labels = [
        'Compose screens\nRead state; send events', 'Feature ViewModels\nValidate; expose StateFlow',
        'Repositories / rules\nShared records; pure calculations',
        'Room: reports + repairs | DataStore: settings + session\nPrivate attachment files | WorkManager reminder jobs',
    ]
    for i, label in enumerate(labels):
        box(p, (12, 8+i*65, 520, 58+i*65), label, 11)
        if i < len(labels)-1:
            p.draw_line((266, 58+i*65), (266, 73+i*65), color=(.25,.35,.38), width=1)
ARCH = drawing('architecture', 532, 265, architecture)


def responsive(p):
    teal=(42/255,86/255,95/255)
    coral=(216/255,99/255,71/255)
    for x,y,w,h,label in [(5,10,125,230,'Phone'),(150,10,370,112,'Landscape / tablet'),(150,137,370,103,'Large text / narrow content')]:
        box(p,(x,y,x+w,y+h),'',fill=(1,1,1))
        box(p,(x+5,y+5,x+w-5,y+29),label,9,teal,(1,1,1))
        if w<200:
            for j in range(3):box(p,(x+9,y+39+j*42,x+w-9,y+74+j*42),'Service card\nLabel and icon',8)
            box(p,(x+9,y+h-45,x+w-9,y+h-18),'Main action',8,coral,(1,1,1))
        else:
            box(p,(x+10,y+37,x+w*.44,y+h-12),'Map or illustration\nNever cover attribution',8)
            box(p,(x+w*.47,y+37,x+w-10,y+h-12),'Readable content column\nWrap labels; scroll forms\n48dp action targets',8)
RESP = drawing('responsive-concepts', 532, 248, responsive)


def current_composites(p):
    teal=(42/255,86/255,95/255); coral=(216/255,99/255,71/255)
    white=(1,1,1); tint=(.96,.985,.975)
    def label(rect,text,size=9,bold=False,color=(.12,.12,.12),align=0):
        if p.insert_textbox(fitz.Rect(rect)+(0,0,0,4),text,fontsize=size,fontname='hebo' if bold else 'helv',color=color,align=align)<0:
            raise ValueError(text)
    def card(rect,fill=white):p.draw_rect(rect,fill=fill,color=(.85,.88,.88),width=.6)
    def button(rect,text):
        p.draw_rect(rect,fill=coral,color=coral)
        label(fitz.Rect(rect)+(7,6,-4,-2),text,10,True,white)
    def nav(x,y,w,staff=False):
        card((x,y,x+w,y+29),tint)
        label((x+5,y+9,x+w-3,y+27),'Reports  Repairs  Parking  Analytics  Account' if staff else 'Home   Parking   Streets   Housing   Profile',8,color=teal)
    # Current Home, retaining the approved hierarchy but using the implemented latest repair.
    x=4; w=248
    card((x,4,x+w,408));p.draw_rect((x+1,5,x+w-1,105),fill=teal,color=teal)
    label((x+12,18,x+w-10,42),'Good morning, Sam',16,True,white)
    label((x+12,46,x+w-10,62),'How can we help you today?',10,color=white)
    card((x+12,71,x+w-12,94));label((x+20,79,x+w-15,94),'Search council services',9)
    names=['Find parking','Permit zones','Report an issue','Clean Air Zone','Report a repair','Rent account']
    symbols=['P','P','!','CAZ','R','H']
    for i,name in enumerate(names):
        cx=x+12+(i%3)*76;cy=120+(i//3)*80
        card((cx,cy,cx+70,cy+71),tint)
        p.draw_circle((cx+35,cy+21),10,color=teal,fill=teal)
        label((cx+20,cy+15,cx+50,cy+35),symbols[i],8,True,white,align=1)
        label((cx+5,cy+41,cx+67,cy+68),name,8.5,True)
    card((x+12,289,x+w-12,357),tint)
    label((x+22,300,x+w-20,320),'Your latest repair',11,True,teal)
    label((x+22,322,x+w-20,349),'Kitchen leak  /  In progress\nHR-2026-0004  -  Local demonstration',9)
    nav(x+1,378,w-2)
    # Current report form: explicit location action and label/coordinate distinction.
    x=279
    card((x,4,x+w,408));label((x+12,17,x+w-10,41),'<  Report a street issue',12,True)
    card((x+12,50,x+78,109),tint);label((x+20,67,x+75,103),'Photo\nattached',9)
    card((x+89,50,x+161,109),tint);label((x+97,67,x+156,103),'+ Add\nphoto',9,color=teal)
    card((x+12,122,x+w-12,210),(.93,.95,.93))
    for j in range(3):p.draw_line((x+16,135+j*22),(x+w-16,148+j*18),color=white,width=5)
    p.draw_circle((x+125,156),9,fill=coral,color=coral)
    label((x+19,187,x+w-15,207),'Map / stored location  -  OSM attribution',8)
    label((x+12,217,x+w-10,234),'Use my current location',10,True,teal)
    card((x+12,242,x+w-12,268));label((x+20,250,x+w-15,267),'Issue type: Pothole',9)
    card((x+12,276,x+w-12,324));label((x+20,284,x+w-15,322),'Description\nSurface damaged near the crossing.',9)
    label((x+12,331,x+w-10,345),'Prototype only - not sent to the Council',8)
    button((x+12,348,x+w-12,373),'Submit report')
    nav(x+1,378,w-2)
    # Staff compact-height composition; the separate area is the key design evolution.
    card((4,429,527,584),tint)
    label((16,439,510,460),'Bristol City Companion Staff  /  Reports',12,True,teal)
    label((16,466,510,484),'All statuses    All categories    Reports | Map    2 local reports',9)
    for j,(title,status) in enumerate([('Pothole on Nelson Street','In progress'),('Street light on Demo Road','Submitted')]):
        cx=16+j*253;card((cx,489,cx+241,545))
        label((cx+8,497,cx+233,512),title,9,True)
        label((cx+8,516,cx+233,537),f'{status}   -   Change status / Update',8.5,color=teal)
    nav(5,554,521,staff=True)
CURRENT = drawing('current-composites',532,590,current_composites)


mock = Image.open(ROOT/'docs/design/ui-mockups.png')
for i in range(12):
    c,r=i%6,i//6
    # Preserve each original concept panel and its caption, rather than regenerating it.
    mock.crop((round(c*mock.width/6),round(r*mock.height/2),round((c+1)*mock.width/6),round((r+1)*mock.height/2))).save(ASSETS/f'composite-{i+1}.png')

ICON = ROOT / 'docs/design/icon-studies.png'

CITATIONS = {
    '[1]': '(Bristol City Council, n.d.a)', '[2]': '(Bristol City Council, n.d.b)',
    '[3]': '(Bristol City Council, n.d.c)', '[1-3]': '(Bristol City Council, n.d.a-c)',
    '[4,5]': '(mySociety, n.d.a; n.d.b)', '[6]': '(Cardiff Council, n.d.)',
    '[7,8]': '(Hull City Council, n.d.; Engage Housing, n.d.)',
    '[4-8]': '(mySociety, n.d.a; Cardiff Council, n.d.; Hull City Council, n.d.)',
    '[9]': '(Android Developers, n.d.a)', '[10]': '(Android Developers, n.d.b)',
    '[11]': '(Android Developers, n.d.c)', '[12]': '(OpenStreetMap Foundation, n.d.a)',
    '[13]': '(OpenStreetMap Foundation, n.d.b)',
    '[12,13]': '(OpenStreetMap Foundation, n.d.a; n.d.b)',
    '[14]': '(Android Developers, n.d.d)',
}

def cite(text):
    for key, value in CITATIONS.items():
        text = str(text).replace(key, value)
    return text

doc = Document()
sec=doc.sections[0]
sec.page_width,sec.page_height=Inches(8.27),Inches(11.69)
sec.top_margin=sec.bottom_margin=Inches(.6)
sec.left_margin=sec.right_margin=Inches(.65)
sec.header_distance=sec.footer_distance=Inches(.25)
normal=doc.styles['Normal']
normal.font.name='Calibri';normal.font.size=Pt(10.5)
normal.paragraph_format.space_after=Pt(6)
normal.paragraph_format.line_spacing=1.08
for key,size in [('Title',25),('Heading 1',19),('Heading 2',12)]:
    style=doc.styles[key];style.font.name='Calibri';style.font.size=Pt(size);style.font.color.rgb=RGBColor.from_string(TEAL)
    style.paragraph_format.space_after=Pt(8)
    style.paragraph_format.keep_with_next=True
sec.header.paragraphs[0].text='BRISTOL CITY COMPANION  /  MOBILE APPLICATION DESIGN'
sec.header.paragraphs[0].style='Caption'
footer=sec.footer.paragraphs[0]
footer.add_run('UFCF7H-15-3  |  Revised 2 December 2026  |  ')
field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE');footer._p.append(field)
for run in footer.runs:run.font.size=Pt(8)


def para(text,style=None):
    return doc.add_paragraph(cite(text),style)


def heading(text):doc.add_heading(text,2)
def page(title):
    if len(doc.paragraphs)>1:doc.add_page_break()
    doc.add_heading(title,1)


def table(headers,rows,widths=None,size=9.5):
    t=doc.add_table(rows=1, cols=len(headers));t.style='Table Grid'
    t.autofit=False
    if widths:
        for column,width in zip(t.columns,widths):column.width=Inches(width)
    for c,v in zip(t.rows[0].cells,headers):c.text=v
    repeat=OxmlElement('w:tblHeader');t.rows[0]._tr.get_or_add_trPr().append(repeat)
    for row in rows:
        cells=t.add_row().cells
        for c,v in zip(cells,row):c.text=cite(v)
    for ri,row in enumerate(t.rows):
        cant=OxmlElement('w:cantSplit');row._tr.get_or_add_trPr().append(cant)
        for ci,c in enumerate(row.cells):
            if widths:c.width=Inches(widths[ci])
            shade=OxmlElement('w:shd');shade.set(qn('w:fill'),TEAL if ri==0 else ('F5FBF8' if ri%2 else 'FFFFFF'));c._tc.get_or_add_tcPr().append(shade)
            for p in c.paragraphs:
                p.paragraph_format.space_after=Pt(4);p.paragraph_format.space_before=Pt(3)
                for run in p.runs:
                    run.font.size=Pt(size)
                    if ri==0:run.bold=True;run.font.color.rgb=RGBColor(255,255,255)
    para('')
    return t


def picture(path,width=6.9):doc.add_picture(str(path),width=Inches(width))
def caption(text):para(text,'Caption')


page('Bristol City Companion')
para('A native Android pilot for parking, street reporting and housing', 'Subtitle')
para('Omar Abdelatty and Mohammad AlAbwah. UFCF7H-15-3 Mobile Applications, 2026/27.' if PUBLIC else f'Omar Abdelatty ({student_number}) and Mohammad AlAbwah (student number awaiting confirmation). UFCF7H-15-3 Mobile Applications, 2026/27.')
heading('The proposal')
para('Provide one recognisable mobile entry point for three Bristol City Council service areas. A driver can filter sample parking and request directions; a resident can document a street issue with a photo and location; a tenant can record a repair and view sample rent information. Staff demonstration screens close the loop by updating the same local records.')
table(['Council service area','Selected mobile pilot','Reason for selection'],[
('Parking [1]','Finder, details, directions, fictional permit zone and expiry reminder','Location, quick filtering and a timely reminder support an on-the-move task.'),
('Streets and travel [2]','Street photo/location report, local tracking and CAZ prototype checker','Camera and explicit location capture reduce retyping; status remains visible.'),
('Housing [3]','Repair wizard, local progress, rent example/history and reminder','A guided form breaks a complex request into manageable decisions.'),
], [1.3,2.8,2.8])
heading('Pilot boundary and value')
para('The app demonstrates feasibility, not a replacement for the Council website. Reports, repairs, permit details, parking availability and rent figures are local or fictional. It does not send Council reports, take payments, authenticate a real tenancy or determine an official CAZ charge. Staff and residents share data only on the same device. Real actions remain with the official service.')
para('Expected benefits are fewer repeated steps and a clearer return journey. These are design hypotheses, not measured reductions in Council costs or calls. A live trial would require service-owner approval, resident research, backend integration and operational support.')
heading('How to read this revision')
para('Requirements and original visual concepts are retained in purpose, with inaccuracies corrected. The additional wireframes and responsive concepts are explicitly refinements prepared on 2 December after implementation; they are not presented as evidence created before coding. Original composites keep their earlier Bristol Connect name. Current implementation differences are listed in the evolution section.')

page('Requirements: research and design rationale')
para('Desk research was refreshed on 2 December 2026 using Council service pages, publisher descriptions and Android guidance. The comparison evaluates documented capability; it is not an installed-app usability study or a representative survey. Sources are listed in the references.')
table(['Comparator / evidence','Good practice observed','Decision for this pilot'],[
('FixMyStreet, mySociety; publisher and Google Play [4,5]','Street reporting uses postcode or GPS. The listing describes offline drafts followed by submission when online.','Use explicit location and a clear report journey. Our local save is not an offline upload queue; do not claim equivalent Council delivery.'),
('Cardiff Gov; Cardiff Council [6]','A multi-service council app groups tasks, uses map-based reporting with up to three images, and includes reminders.','A single service dashboard is credible. Reuse consistent labels/status patterns; a Bristol pilot must adapt its service scope rather than claim a unique invention.'),
('Hull myHousing; Council and Play listing [7,8]','Housing repairs, rent-account access, payments and reminders are documented.','Keep repair steps and rent information together. Our rent/payment examples are demonstrations and do not match a live account.'),
], [1.5,2.65,2.75],9.5)
heading('Why these mobile interactions')
para('An app can keep a signed-in local context, access a camera, request a location fix and schedule background work. Mobile websites can also support several of these capabilities: the case for this pilot is a coherent task flow and stored local state, not that the web is incapable. WorkManager is appropriate for deferrable persistent reminders, not an exact-time alarm [9].')
table(['Evidence / need','Chosen response','Trade-off / evaluation'],[
('Council pages separate parking, streets/travel and housing [1-3]','Home offers six labelled service tiles and persistent resident tabs.','Focused pilot scope improves consistency but omits many Council services.'),
('Reporting takes place away from a desk','Optional private photo and on-request coordinates.','GPS may be approximate; the user checks the pin. Address editing changes only the label.'),
('Infrequent users may forget a return journey','References, saved progress and opt-in reminders.','Benefits remain hypotheses until resident testing; no guaranteed reminder delivery time.'),
('Publisher apps already solve related jobs [4-8]','Combine a Bristol-specific selection and local staff/resident views.','This is integration and adaptation, not a claim of market novelty.'),
], [1.7,2.6,2.6],9.3)

page('Requirements: people and tasks')
para('The following personas are design assumptions derived from the chosen service tasks. They are not research participants. No interviews, user quotes or satisfaction results are invented.')
table(['Persona','Need / context','Design response'],[
('Aisha, 29; shift-working tenant','Record a kitchen leak outside office hours; return to its progress later.','Four-step repair wizard; optional photo; visible reference; local progress and rent reminder.'),
('Tom, 41; commuter','Compare parking types and navigate to a selected location without repeatedly searching.','Type/EV filters, map/list linkage, distance ordering on request, explicit external Maps confirmation.'),
('Margaret, 68; large-text user','Report a street problem without relying on small icons, colour alone or permissions.','Plain labels, scalable text, status words, large controls and a route without camera/location access.'),
('Daniel, 35; staff demonstration role','Filter incoming records, inspect their location, update progress and review counts.','Separate staff tabs; common filtered record set; save-before-publish status updates.'),
], [1.65,2.55,2.7])
heading('Representative journey: a repair')
para('Aisha opens Home and chooses Report a repair. She selects Kitchen, chooses a leak and describes it, optionally attaches one photo, then chooses an appointment preference. Required fields are checked at the relevant step. Saving produces a reference only after the data operation completes; a failed write retains the draft. She can open progress later. Staff changes to that local record appear in My repairs.')
heading('Representative journey: a street issue')
para('Margaret selects a category and describes the problem. She may capture an image, choose an existing image or continue without one. Use my current location updates the pin and stored coordinates after permission. Refusal leaves the current pin usable; she can amend its address label. Local confirmation never implies delivery to Bristol City Council.')
heading('Resident validation plan')
para('A future moderated trial should include tenants, drivers, a large-text user and staff representatives. Observe completion without coaching, incorrect turns, permission decisions and interpretation of sample-data notices. Compare the same tasks on the Council website; counterbalance task order. Obtain consent and use fictional records. Success targets are a proposal until that study is run.')

page('Requirements: resident functionality')
para('MoSCoW priorities define the assessed pilot. Acceptance statements make each requirement observable; the trace IDs correspond to repository requirements and tests. Omar owns Parking/Streets; Mohammad owns Home/Profile/Housing/CAZ/authentication. Final AI-assisted enhancements are acknowledged separately in the mini report.')
table(['ID / priority','Capability and purpose','Observable acceptance'],[
('FR01 / Must','Browse parking as a list and map, including illustrative Park & Ride entries.','Selecting a pin/card opens the matching sample location; sample notices remain visible.'),
('FR02 / Must','Filter by type/EV and request distance ordering.','Filter changes update the list; permission refusal retains usable browsing; empty filters explain no matches.'),
('FR03 / Must','Inspect details and launch external directions.','Selected coordinates are passed after confirmation; no-handler failure is explained without crashing.'),
('FR04 / Must','Create a street issue with category, description, optional photos and a checked location.','Reject missing category or invalid 10-500 character description; allow up to three photos; save chosen coordinates and local reference.'),
('FR05 / Must','Return to My reports and inspect a status timeline.','Saved record and photo references survive reopen; filters match status; staff update is reflected locally.'),
('FR06 / Must','Complete Room, Problem, Photos and Appointment repair steps.','Validate required selections and 10+ character description; one optional attachment survives save/reopen; a failed save preserves draft/photo.'),
('FR07 / Must','Review repair confirmation, list and progress.','Reference identifies the saved request; status steps include appointment booked; local demonstration status is explicit.'),
('FR08 / Must','Check a registration against prototype CAZ rules.','Invalid inputs show guidance; unknown vehicles are not invented; sample outcomes retain a disclaimer and official-checker action.'),
], [1.05,2.75,3.1],9.4)
heading('Explicit exclusions')
para('No real payment, live occupancy feed, permit entitlement decision, Council identity integration, emergency reporting or cross-device staff synchronisation is supplied. No promise is made that a public API is available or unavailable: integration has not been commissioned. Sample records must remain identifiable in the UI.')

page('Requirements: shared, staff and quality')
table(['ID / priority','Capability','Acceptance / scope'],[
('FR09 / Must','Resident navigation','Home, Parking, Streets, Housing and Profile remain reachable; nested selection and Back agree with the navigation diagram.'),
('FR10 / Must','Staff report and parking management','Filter reports, inspect map/counts, change status and edit sample parking values. Failed saves do not publish a false update.'),
('FR11 / Must','Local sign-in / guest / role separation','Valid demo role enters its own area; failed attempts lock temporarily; residents/guests cannot open staff routes. Guest actions remain local demo actions, not a Council account.'),
('FR12 / Should','Home and editable Profile','Search finds service tiles; greeting/profile and saved vehicle persist; Save/Cancel behave distinctly; latest card shows a repair.'),
('FR13 / Should','Staff repair management','Filter by status/room and save a status change observed in resident repair views; inspect the attached image where present.'),
('QR01 / Should','Permit reminder','Save one sample permit; request notification consent; schedule 14 days before expiry at 09:00, subject to OS scheduling.'),
('QR02 / Should','Sample rent and reminder','Show balance/history; opt-in reminder targets three days before payment at 09:00; Pay rent is demonstration feedback.'),
('QR03 / Must','Local persistence','Committed reports/repairs/settings/profile survive reopen; transient ViewModel drafts are not promised after process death.'),
], [1.05,1.8,4.05],9.1)
table(['Quality target','Evaluation and present limit'],[
('Usability','Aim for a clearly labelled next action and minimal navigation. Do not claim every complete multi-step task takes five taps.'),
('Performance','Target local-screen interaction within 1 second (95th percentile, excluding map download); assess with a timed task run. No timing, battery or memory benchmark has yet established that target.'),
('Accessibility / scale','Target 48dp controls, labelled meaningful icons and non-colour status. Check 150% text, dark mode and landscape; TalkBack and native-language review remain trial work [10].'),
('Reliability / privacy','Handle empty, invalid, storage-failure and permission-denied states. Exclude local personal files/databases/preferences from backup; avoid unneeded permissions.'),
], [1.4,5.5],9.2)

page('Technical design: architecture and data')
para('A single native Kotlin/Compose application uses feature-based MVVM. Screens render state; ViewModels process events; repositories own shared local records. Pure validators, distance calculations and reminder-time rules can be tested without a device. This follows Android separation-of-concerns guidance [11].')
picture(ARCH)
caption('Figure 1. State flows towards screens; user events and writes move towards repositories. External Maps/checker hand-offs are explicit user actions.')
table(['Store','Key data / schema','Reason'],[
('Room repair_requests','reference primary key; room; issueType; description; appointmentPreference; createdEpochDay; status; nullable imageUri; isSample.','Structured shared records; one optional repair image uses the existing column.'),
('Room street_reports','reference primary key; category; description; locationLabel; latitude/longitude; serialised photos; date; status.','Persist map coordinates and up to three private image references together.'),
('DataStore / files','Profile and saved vehicle; role/session/lockout; one permit and reminders; parking overrides; private photo files.','Preferences are small settings. Database rows reference copied images, not temporary picker access.'),
], [1.2,3.3,2.4],9.3)
heading('Concurrency and lifecycle boundary')
para('A repository mutex serialises reference creation and writes. Street status changes are published only after storage succeeds; Room observations deliver repair changes to resident and staff screens. ViewModels retain drafts across configuration changes. Committed data is persistent, but an unsaved in-memory draft may be lost when Android kills the process. A production service would require server-side identity, ownership and conflict resolution.')

page('Technical design: libraries, permissions and lifecycle')
table(['Choice','Why / alternative considered','Licence / operational consideration'],[
('Compose, Material 3, Navigation','Shared components and declarative UI rather than duplicate per-screen widgets.','AndroidX open-source components; retain applicable Apache 2.0 notices in distribution.'),
('Room / DataStore','Structured shared records versus small preferences; no extra remote backend for this pilot.','AndroidX; local storage is not a substitute for server authorisation.'),
('CameraX / system picker / Coil','In-app capture, scoped image selection and asynchronous previews.','AndroidX CameraX and Coil dependencies; notices must follow resolved dependencies.'),
('WorkManager','Persistent, battery-aware deferrable reminders rather than a continuously running service.','AndroidX; not an exact-time alarm [9].'),
('osmdroid / OSM tiles','Embedded maps without a pilot API key; external directions use an intent.','osmdroid Apache 2.0; map data ODbL and visible attribution [12]. Public tiles have usage limits and no SLA [13].'),
], [1.6,2.75,2.55],9.4)
heading('Permissions and data protection')
para('Ask for camera access after Add photo; offer gallery or no photo when refused. Ask for location only from the explicit location action. Ask for notification permission when enabling reminders. Private image imports are bounded to 20 MB and checked for readable image content. Photos and stored records are excluded from backup and transfer. Files are private to the app but are not claimed to be independently encrypted.')
heading('What happens when the environment changes')
table(['Event','Behaviour'],[
('Rotation / large text / dark mode','Recompose from ViewModel state; wrap/scroll content and retain saved records.'),
('Background / process stop','Camera is lifecycle-bound; WorkManager holds scheduled jobs; unsaved drafts have no process-death guarantee.'),
('Restart / no network','Room and preferences reopen. Local tasks work without fresh tiles; no offline-map download or upload-queue claim.'),
('Invalid input / storage failure','Keep corrective feedback close to inputs; retain draft/photo on failed save; show no false success.'),
], [1.8,5.1],9.4)
para('OSM credits remain visible; normal viewport caching is distinct from prohibited bulk/offline downloads. Before any wider deployment, select a supported map library/provider and check service capacity and licences. No approval of a commercial release is implied [12,13].')

for i,(title,intro) in enumerate([
    ('Wireframes: entry, parking and profile','W01-W06 define the entry and return journeys. Persistent resident tabs are distinct from staff navigation; permit-zone boundaries and parking values remain fictional.'),
    ('Wireframes: street reporting and repair entry','W07 is reused for street and repair attachments; street category chips are hidden for Housing. Error states are part of the journey, rather than separate dead ends.'),
    ('Wireframes: repair completion, rent and CAZ','Photo attachment is optional. Submission and progress use a stored reference; CAZ results remain sample decisions and rent actions do not collect payment.'),
    ('Wireframes: the separate staff area','Staff tabs are Reports, Repairs, Parking, Analytics and Account. Map is a view inside Reports. Resident/guest destinations are excluded from the staff shell.'),
]):
    page(title);para(intro);picture(WF[i]);caption(f'Figure {i+2}. Refined wireframes, 2 December 2026. Schematic proportions; labelled controls and destinations are the specification, not pixel-perfect renders.')
    para('Layout rules: 16dp outer padding, 12dp card gaps, 8dp internal groups, readable maximum-width content and at least 48dp main action targets. The low-fidelity wireframes communicate hierarchy and states; the original composites define the visual direction.')

page('Wireframes: navigation and recovery')
picture(NAV)
caption('Figure 6. Current resident/guest and staff journeys. Local shared storage is not a server connection.')
table(['State','Exit / recovery route'],[
('Bad credentials / temporary lockout','Remain on Login with feedback; guest entry is available. Never infer a real Council identity.'),
('Required input missing','Remain at the relevant field/wizard step. Corrections preserve other values.'),
('Photo unavailable / permission refused','Replace/remove attachment, use gallery or continue without it.'),
('Location unavailable','Keep the current pin and an editable address label; retry location explicitly. Address editing does not geocode.'),
('Write failed / no external handler','Retain the draft or show a clear hand-off failure. Do not claim a report was sent or saved.'),
], [2,4.9],9.6)

COMPOSITE_CAPTIONS = [
    'Login: bridge identity and guest action. Current app uses local demo accounts.',
    'Home: service hierarchy. Current latest card is a repair, not the street report shown here.',
    'Parking: filters, map pins and nearest list. All occupancy and costs are illustrative.',
    'Permit: fictional Zone CM and reminder. This is not a geographic entitlement check.',
    'Camera: one clear shutter action; gallery and exit remain reachable.',
    'Street details: photo, location and description. Current app adds explicit coordinate capture.',
    'My reports: filter, reference and textual status; staff updates remain device-local.',
    'CAZ: distinctive plate field and results. Current app marks decisions as prototype outcomes.',
    'Repair: four-step progression. Current Photos step now supports one optional attachment.',
    'Rent: balance hierarchy and actions. Payment is a demonstration, not a transaction.',
    'Staff: original single-dashboard concept. Current staff area separates tabs and includes repairs.',
    'Arabic Settings: original localisation direction only. Arabic translation/language switching is not implemented.',
]
page('Composites: current journey refinements')
para('This post-implementation refinement applies the original teal/coral system to current wording and navigation. It is a design illustration, not a screenshot or evidence of earlier design work. The abstract map stands for the attributed runtime map, not a new geographic boundary.')
picture(CURRENT)
caption('Figure 7. Refined Home and Street details, with a compact-height staff composition. Labels remain readable, one main action is emphasised, and staff navigation is distinct.')
for group in range(3):
    page(f'Composites: original visual concepts {group*4+1}-{group*4+4}')
    para('These are the original approved concept images, drafted with an AI image tool and used as visual references. They are not screenshots of the final build. The earlier Bristol Connect name and illustrative text remain visible; captions identify current differences.')
    t=doc.add_table(rows=2,cols=2);t.autofit=False
    for j in range(4):
        i=group*4+j;c=t.cell(j//2,j%2);c.width=Inches(3.4)
        c.paragraphs[0].add_run().add_picture(str(ASSETS/f'composite-{i+1}.png'),height=Inches(3.35))
        p=c.add_paragraph(f'C{i+1:02}. {COMPOSITE_CAPTIONS[i]}');p.paragraph_format.space_after=Pt(5)
        for run in p.runs:run.font.size=Pt(9)
    caption(f'Figure {8+group}. Original concept panels, presented at a larger readable scale. No claim is made that these revised captions predate implementation.')

page('Composites: shared style and responsive intent')
table(['Token','Value','Meaning'],[
('Primary','Teal #2A565F','Selection, links and sign-in; consistent civic identity.'),
('Action accent','Coral #D86347','Main task action, active step and map marker.'),
('Success','Green #357544','Success acknowledgement alongside a label or tick.'),
('Surface / tint','White / #F5FBF8','Quiet content surfaces and selected/informational cards.'),
('Status / typography','Dedicated chip colours; system sans-serif','Status always includes words. 18sp titles, 14sp body, 12sp secondary text; sp follows system font scaling.'),
], [1.25,1.8,3.85],9.5)
picture(RESP)
caption('Figure 11. Responsive layout refinements, not screenshots. Preserve hierarchy and readable line lengths rather than stretching a phone form edge to edge.')
picture(ICON,4.5)
caption('Figure 12. Original bridge icon studies: masks, themed treatment and small sizes.')
heading('Components, assets and accessibility')
para('Shared top bars, buttons, tiles, steppers and status chips keep tasks consistent. Main controls are 48dp tall; cards/buttons use 12dp corners. Content is bounded to 600dp where appropriate. Compact-height maps and information can sit side by side; forms scroll and cards grow with text.')
para('Bridge and launcher artwork uses vectors; adaptive layers support launcher masks and themed icons [14]. Photos use bounded asynchronous previews. English is implemented; RTL mirroring does not provide Arabic translation. TalkBack and contrast audits remain separate checks [10].')

page('Design evolution and evaluation')
table(['Original direction','Current decision / reason','Consequence'],[
('Bristol Connect brand','Bristol City Companion is the agreed implementation name.','Retain original concepts as provenance; use current name in submitted text and app.'),
('Illustrated / Google embedded maps','OpenStreetMap tiles via osmdroid; external Maps for directions.','No API key in the pilot; attribution and public-tile conditions still apply.'),
('Staff reached from Profile','Role-guarded separate staff area; Map remains inside Reports.','Resident and staff tasks do not share navigation tabs.'),
('Planned photo step / fixed Street pin','One repair attachment; up to three Street images; explicit Street coordinate capture.','Local private files; denied permission has a usable fallback; no automatic address geocoding.'),
('Single Home status concept','Current Home uses the latest repair; Profile persists local details.','Match documented requirements to the actual repository rather than claim a latest street card.'),
('Arabic Settings concept','English UI with RTL layout capability; language switching deferred.','Concept is aspirational. No translated usability or localisation completion is claimed.'),
], [1.7,2.8,2.4],9.3)
heading('What the evaluation establishes')
para('The current evidence records 289 JVM tests passing, successful debug/release builds and lint with warnings. Device checks cover navigation, local resident/staff updates, photo capture/import/removal, Room reopen/migration, known-coordinate storage and denied permissions. New screens were exercised at tablet dimensions in landscape, 150% text and dark mode on the same API 37 emulator. Counts, fixtures and raw outputs are indexed in docs/evidence/assessment-improvements/README.md.')
para('These checks support a working pilot, not a market-ready claim. No independent physical-device trial, measured battery/memory benchmark, resident usability study, official CAZ validation or live Council integration is asserted. Natural future notification delivery and TalkBack need their own retained evidence. Source and backups were inspected; no cloud restore test is claimed.')
heading('Next client decision')
para('A controlled live trial should first agree service ownership, retention and identity boundaries; select a supported map provider; run resident/staff task testing; then add a backend with server-side authorisation and synchronisation. Keep payments and official eligibility decisions behind approved Council integrations. Address results from that trial before any wider distribution.')

page('References and provenance')
para('Web sources checked 2 December 2026. Publisher/store descriptions are attributed capability claims, not independent performance findings. The document paraphrases sources; the app does not reuse their source code or branding.')
REFERENCES=[
('1','Bristol City Council (n.d.a), Parking','https://www.bristol.gov.uk/residents/parking'),
('2','Bristol City Council (n.d.b), Streets and travel','https://www.bristol.gov.uk/residents/streets-travel'),
('3','Bristol City Council (n.d.c), Housing','https://www.bristol.gov.uk/residents/housing'),
('4','mySociety (n.d.a), Get the FixMyStreet app','https://www.mysociety.org/wehelpyou/fixmystreet-the-app/'),
('5','mySociety (n.d.b), FixMyStreet, Google Play publisher listing','https://play.google.com/store/apps/details?id=org.mysociety.FixMyStreet'),
('6','Cardiff Council (n.d.), Cardiff Gov app','https://www.cardiff.gov.uk/app'),
('7','Hull City Council (n.d.), myHousing app','https://www.hull.gov.uk/council-housing/housing-app'),
('8','Engage Housing (n.d.), myHousing Hull, Google Play publisher listing','https://play.google.com/store/apps/details?id=app.engagehousing.hullcc'),
('9','Android Developers (n.d.a), Task scheduling / WorkManager','https://developer.android.com/develop/background-work/background-tasks/persistent'),
('10','Android Developers (n.d.b), Accessibility in Jetpack Compose','https://developer.android.com/develop/ui/compose/accessibility'),
('11','Android Developers (n.d.c), Guide to app architecture','https://developer.android.com/topic/architecture'),
('12','OpenStreetMap Foundation (n.d.a), Copyright and licence','https://www.openstreetmap.org/copyright'),
('13','OpenStreetMap Foundation (n.d.b), Tile usage policy','https://operations.osmfoundation.org/policies/tiles/'),
('14','Android Developers (n.d.d), Adaptive icons','https://developer.android.com/develop/ui/compose/system/icon_design_adaptive'),
]
for number,title,url in sorted(REFERENCES,key=lambda r:r[1].lower()):
    p=para(f'{title}. Available at: {url} (Accessed: 2 December 2026).')
    for run in p.runs:run.font.size=Pt(9)
heading('Project evidence and assistance')
para('The original supplied design PDF is preserved privately before revision. The original composite board is docs/design/ui-mockups.png; new diagrams are generated by tools/build-design-document.py. Current source, requirements, test classes and retained results provide implementation evidence; they are not proof of independent user research.')
para('OpenAI Codex assisted with this revision, source verification, diagram generation and checking consistency with the implementation. The students remain responsible for reviewing the document, understanding the code and confirming attribution. No interviews, signatures, peer approval or pre-development dates have been fabricated. The separate mini report records individual contributions and its required sign-off.')

doc.core_properties.title='Bristol City Companion - Mobile App Design'
doc.core_properties.subject='UFCF7H-15-3 coursework design revision'
doc.core_properties.author='Omar Abdelatty and Mohammad AlAbwah'
doc.save(OUT)
print(OUT)
