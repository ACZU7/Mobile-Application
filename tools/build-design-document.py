"""Build the revised assessment design, with original concepts and dated refinements.

Uses the project's existing private document dependencies; no student approval is inferred.
"""
from pathlib import Path
import sys
import json
import argparse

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
parser = argparse.ArgumentParser()
parser.add_argument('--public', action='store_true')
parser.add_argument('--template', type=Path, default=ROOT / '.tooling/template-alignment/template.docx')
parser.add_argument('--page-map', type=Path)
args = parser.parse_args()
PUBLIC = args.public
TEMPLATE = args.template
PAGE_MAP = json.loads(args.page_map.read_text()) if args.page_map else {}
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


SCREENS = []

def wireframes(name, cards, coloured=False):
    if not coloured: SCREENS.extend(cards)
    def paint(p):
        for i, (title, fields, action, route) in enumerate(cards):
            x, y = 5 + (i % 3) * 176, 5 + (i // 3) * 272
            p.draw_rect((x, y, x+165, y+255), color=(.3, .33, .34), width=1)
            p.insert_textbox((x+7, y+7, x+158, y+34), title, fontsize=10, fontname='hebo', color=(.16,.34,.37) if coloured else (0,0,0))
            top = y+40
            available = 153
            h = min(37, available / len(fields))
            for j, field in enumerate(fields):
                                    # Distinguish map/image regions, selection grids and form/list rows.
                rect=(x+7, top+j*h, x+158, top+(j+1)*h-4)
                fill=(.96,.985,.975) if coloured else (.96,.97,.97)
                box(p, rect, field, 8, fill=fill)
                if 'map' in field.lower():
                    yy=rect[1]+h*.65
                    p.draw_line((x+11,yy),(x+150,yy-7),color=(.78,.8,.8),width=2)
                    p.draw_circle((x+125,yy-5),3,fill=(.85,.39,.28) if coloured else (.4,.4,.4),color=None)
                if 'tiles' in field.lower() or 'chips' in field.lower():
                    for k in range(3):p.draw_rect((x+12+k*46,rect[3]-8,x+52+k*46,rect[3]-3),color=(.55,.6,.6),width=.5)
            box(p, (x+7, y+200, x+158, y+225), action, 8.5, (.85,.39,.28) if coloured else (.89,.91,.92), (1,1,1) if coloured else (.2,.2,.2))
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
        ('W13 Repair: photo', ['Up to three optional photos', 'Camera or system gallery', 'Preview / loading / error', 'Remove; draft retained'], 'Next / Back', 'Permission refusal does not block'),
        ('W14 Appointment', ['Morning / afternoon / any', 'Required selection error', 'Local-only pilot notice', 'Saving / failure keeps draft'], 'Submit repair request', 'W15; form removed from Back stack'),
        ('W15 Repair saved/status', ['Saved reference and photo', 'Room / problem / appointment', 'Submitted > Booked > In progress', '> Completed; demo status'], 'View progress / Another repair', 'FR07; reads shared Room data'),
        ('W16 Rent account', ['Sample balance / status', 'Next payment / history', 'Sample payment history', 'Reminder consent / blocked'], 'View history / reminder', 'No payment collection; QR02'),
        ('W17 CAZ checker', ['Yellow number plate field', 'Saved-vehicle shortcut', 'Invalid / unknown / sample result', 'Prototype decision notice'], 'Check / Official checker', 'FR08; browser fallback URL'),
        ('W18 Failure recovery', ['Required fields remain visible', 'Failed write: no false success', 'Photo unreadable: replace/remove', 'No network: local forms work'], 'Correct / retry / continue', 'No live data or offline-map promise'),
    ]),
    wireframes('wf-staff', [
        ('W19 Staff Reports', ['Status / category filters', 'Filtered count / report cards', 'Status selector + Update', 'Reports / Map view selector'], 'Save status', 'Resident list reads shared store'),
        ('W20 Staff Map', ['Same report filters', 'Markers for stored coordinates', 'Attribution remains visible', 'No matching reports state'], 'Select report / change view', 'Inside Reports tab; FR10'),
        ('W21 Staff Repairs', ['Status / room filters', 'Photo / reference / description', 'Next status selector', 'Saving / retry / error feedback'], 'Update', 'Resident My repairs sees change'),
        ('W22 Staff Parking', ['Existing sample car parks', 'Edit spaces / hourly price', 'Category / EV controls', 'Invalid-value feedback'], 'Save / Cancel', 'Resident finder sees saved override'),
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

# Keep supported original concepts as design history, rather than replacing all
# pre-existing design work with illustrations made after the implementation.
original_board=Image.new('RGB',(1000,1000),'white')
for slot,index in enumerate([5,6,7,9]):
    panel=Image.open(ASSETS/f'composite-{index}.png').convert('RGB')
    panel.thumbnail((490,490))
    original_board.paste(panel,(slot%2*500+(500-panel.width)//2,slot//2*500))
original_board.save(ASSETS/'supported-originals.png')

# Render the actual Android vector, rather than an unimplemented icon concept.
import xml.etree.ElementTree as ET
from PIL import ImageDraw
android = '{http://schemas.android.com/apk/res/android}'
v = ET.parse(ROOT/'app/src/main/res/drawable/ic_launcher_foreground.xml').getroot()
svg = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108"><rect width="108" height="108" fill="#2A565F"/>']
for item in v:
    if item.tag != 'path': continue
    attrs = {'d': item.get(android+'pathData'), 'fill': 'none'}
    for source,target in [('fillColor','fill'),('strokeColor','stroke'),('strokeWidth','stroke-width'),('strokeLineCap','stroke-linecap'),('strokeLineJoin','stroke-linejoin')]:
        value=item.get(android+source)
        if value:
            if source.endswith('Color') and len(value)==9:value='#'+value[3:]
            attrs[target]=value
    svg.append('<path '+' '.join(f'{k}="{val}"' for k,val in attrs.items())+'/>')
svg.append('</svg>')
vector=fitz.open(stream=''.join(svg).encode(),filetype='svg')
vector_pdf=fitz.open('pdf',vector.convert_to_pdf())
vector_pdf[0].get_pixmap(matrix=fitz.Matrix(3,3)).save(ASSETS/'launcher-actual.png')
icon_source=Image.open(ASSETS/'launcher-actual.png').convert('RGB')
strip=Image.new('RGB',(1200,280),'white')
for i,shape in enumerate(['Circle','Rounded square','Squircle','Small scale']):
    size=190 if i<3 else 105
    icon=icon_source.resize((size,size))
    mask=Image.new('L',(size,size),0);draw=ImageDraw.Draw(mask)
    if i==0:draw.ellipse((0,0,size-1,size-1),fill=255)
    else:draw.rounded_rectangle((0,0,size-1,size-1),radius=size*(.24 if i==1 else .32),fill=255)
    x=i*290+(290-size)//2;strip.paste(icon,(x,25+(190-size)//2),mask)
    ImageDraw.Draw(strip).text((i*290+50,235),shape,fill='#2A565F')
ICON=ASSETS/'actual-icon-masks.png';strip.save(ICON)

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

doc = Document(TEMPLATE)
for element in list(doc.element.body):
    if element.tag != qn('w:sectPr'):doc.element.body.remove(element)
sec=doc.sections[0]
normal=doc.styles['Normal']
normal.font.name='Calibri';normal.font.size=Pt(10)
normal.paragraph_format.space_after=Pt(4)
normal.paragraph_format.line_spacing=1.0
for key,size in [('Title',25),('Heading 1',19),('Heading 2',12)]:
    style=doc.styles[key];style.font.name='Calibri';style.font.size=Pt(size);style.font.color.rgb=RGBColor.from_string(TEAL)
    style.paragraph_format.space_after=Pt(8)
    style.paragraph_format.keep_with_next=True
sec.different_first_page_header_footer=False
for part in (sec.header,sec.footer,sec.first_page_header,sec.first_page_footer,sec.even_page_header,sec.even_page_footer):
    for element in list(part._element):part._element.remove(element)
sec.header.add_paragraph()
sec.header.paragraphs[0].text='BRISTOL CITY COMPANION  /  MOBILE APPLICATION DESIGN'
sec.header.paragraphs[0].style='Caption'
footer=sec.footer.paragraphs[0] if sec.footer.paragraphs else sec.footer.add_paragraph()
footer.clear()
footer.add_run('UFCF7H-15-3  |  Revised 2 December 2026  |  ')
field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE');footer._p.append(field)
for run in footer.runs:run.font.size=Pt(8)


def para(text,style=None):
    return doc.add_paragraph(cite(text),style)


def heading(text):doc.add_heading(text,2)
def page(title,level=2):
    if len(doc.paragraphs)>1:doc.add_page_break()
    doc.add_heading(title,level)


def table(headers,rows,widths=None,size=9.5):
    t=doc.add_table(rows=1, cols=len(headers));t.style='Table Grid'
    t.autofit=False
    if widths:
        widths=[w*6.35/sum(widths) for w in widths]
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
                p.paragraph_format.space_after=Pt(2);p.paragraph_format.space_before=Pt(2)
                for run in p.runs:
                    run.font.size=Pt(size)
                    if ri==0:run.bold=True;run.font.color.rgb=RGBColor(255,255,255)
    para('')
    return t


def picture(path,width=5.7):doc.add_picture(str(path),width=Inches(width))
def caption(text):para(text,'Caption')


page('Mobile App Design Document (UFCF7H-15-3)',0)
para('Bristol City Companion','Title')
para('Parking, street reporting and housing: a native Android pilot','Subtitle')
picture(ASSETS/'launcher-actual.png',2.7)
para('Omar Abdelatty and Mohammad AlAbwah','Subtitle')
if not PUBLIC:
    para(f'Student numbers: Omar {student_number}; Mohammad awaiting confirmation.')
para('2026/27 coursework - revised 2 December 2026')
para('This report follows the supplied Design Report Template. Its examples and instructional text have been replaced with the pilot design. Styling has been refreshed as permitted by the template.')
para('All illustrated actions are implemented local pilot features. Council uploads, payments, official entitlement/CAZ decisions and language switching are outside this submitted design.')
page('Contents',0)
for title in ['Requirements','Context / High Concept','Target Users','User Stories','Initial Research','Functional / Non-functional Requirements','UI Requirements','Wireframes','Technical Diagrams','User Flow / Navigation','App lifecycle','Scale / Orientation','Composites','Mock-ups','App Icon','Colour Schemes','UI Asset Scale','References']:
    number=PAGE_MAP.get(title,'')
    para(f'{title}'+(f'  {number}' if number else ''),'Heading 3' if title in ['Requirements','Wireframes','Composites','References'] else None)
para('The existing camera, street details, My reports and room-picker concepts are retained. New diagrams are dated post-implementation refinements; no earlier design dates are invented.')
page('Requirements',1)
heading('Context / High Concept')
para('Provide one recognisable mobile entry point for three Bristol City Council service areas. A driver can filter sample parking and request directions; a resident can document a street issue with a photo and location; a tenant can record a repair and view sample rent information. Staff demonstration screens close the loop by updating the same local records.')
table(['Council service area','Selected mobile pilot','Reason for selection'],[
('Parking [1]','Finder, details, directions, fictional permit zone and expiry reminder','Location, quick filtering and a timely reminder support an on-the-move task.'),
('Streets and travel [2]','Street photo/location report, local tracking and CAZ prototype checker','Camera and explicit location capture reduce retyping; status remains visible.'),
('Housing [3]','Repair wizard, local progress, rent example/history and reminder','A guided form breaks a complex request into manageable decisions.'),
], [1.3,2.8,2.8])
heading('Pilot boundary and value')
para('The app demonstrates feasibility, not a replacement for the Council website. Reports, repairs, permit details, parking availability and rent figures are local or fictional. It does not send Council reports, take payments, authenticate a real tenancy or determine an official CAZ charge. Staff and residents share data only on the same device. Real actions remain with the official service.')
para('Expected benefits are fewer repeated steps and a clearer return journey. These are design hypotheses, not measured reductions in Council costs or calls. A live trial would require service-owner approval, resident research, backend integration and operational support.')
page('Target Users')
para('The following personas are design assumptions derived from the chosen service tasks. They are not research participants. No interviews, user quotes or satisfaction results are invented.')
table(['Persona','Need / context','Design response'],[
('Aisha, 29; shift-working tenant','Record a kitchen leak outside office hours; return to its progress later.','Four-step repair wizard; optional photo; visible reference; local progress and rent reminder.'),
('Tom, 41; commuter','Compare parking types and navigate to a selected location without repeatedly searching.','Type/EV filters, map/list linkage, distance ordering on request, explicit external Maps confirmation.'),
('Margaret, 68; large-text user','Report a street problem without relying on small icons, colour alone or permissions.','Plain labels, scalable text, status words, large controls and a route without camera/location access.'),
('Daniel, 35; staff demonstration role','Filter incoming records, inspect their location, update progress and review counts.','Separate staff tabs; common filtered record set; save-before-publish status updates.'),
], [1.65,2.55,2.7])
heading('User Stories')
doc.add_heading('A tenant reports a repair',3)
para('Aisha opens Home and chooses Report a repair. She selects Kitchen, chooses a leak and describes it, optionally attaches up to three photos, then chooses an appointment preference. Required fields are checked at the relevant step. Saving produces a reference only after the data operation completes; a failed write retains the draft. She can open progress later. Staff changes to that local record appear in My repairs.')
doc.add_heading('A resident reports a street issue',3)
para('Margaret selects a category and describes the problem. She may capture an image, choose an existing image or continue without one. Use my current location updates the pin and stored coordinates after permission. Refusal leaves the current pin usable; she can amend its address label. Local confirmation never implies delivery to Bristol City Council.')
page('Initial Research')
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

page('Functional / Non-functional Requirements')
para('MoSCoW priorities define the assessed pilot. Acceptance statements make each requirement observable; the trace IDs correspond to repository requirements and tests. Omar owns Parking/Streets; Mohammad owns Home/Profile/Housing/CAZ/authentication. Final AI-assisted enhancements are acknowledged separately in the mini report.')
table(['ID / priority','Capability and purpose','Observable acceptance'],[
('FR01 / Must','Browse parking as a list and map, including illustrative Park & Ride entries.','Selecting a pin/card opens the matching sample location; sample notices remain visible.'),
('FR02 / Must','Search sample names/addresses, filter by type/EV and request distance ordering.','Search combines with filters; clear restores results; permission refusal retains usable browsing; empty results explain no matches.'),
('FR03 / Must','Inspect details and launch external directions.','Selected coordinates are passed after confirmation; no-handler failure is explained without crashing.'),
('FR04 / Must','Create a street issue with category, description, optional photos and a checked location.','Reject missing category or invalid 10-500 character description; allow up to three photos; save chosen coordinates and local reference.'),
('FR05 / Must','Return to My reports and inspect a status timeline.','Saved record and photo references survive reopen; filters match status; staff update is reflected locally.'),
('FR06 / Must','Complete Room, Problem, Photos and Appointment repair steps.','Validate required selections and 10+ character description; up to three optional attachments survives save/reopen; a failed save preserves draft/photo.'),
('FR07 / Must','Review repair confirmation, list and progress.','Reference identifies the saved request; status steps include appointment booked; local demonstration status is explicit.'),
('FR08 / Must','Check a registration against prototype CAZ rules.','Invalid inputs show guidance; unknown vehicles are not invented; sample outcomes retain a disclaimer and official-checker action.'),
], [1.05,2.75,3.1],9.4)
heading('Explicit exclusions')
para('No real payment, live occupancy feed, permit entitlement decision, Council identity integration, emergency reporting or cross-device staff synchronisation is supplied. No promise is made that a public API is available or unavailable: integration has not been commissioned. Sample records must remain identifiable in the UI.')

page('Functional / Non-functional Requirements (continued)',3)
table(['ID / priority','Capability','Acceptance / scope'],[
('FR09 / Must','Resident navigation','Home, Parking, Streets, Housing and Profile remain reachable; nested selection and Back agree with the navigation diagram.'),
('FR10 / Must','Staff report and parking management','Filter reports, inspect map/counts, change status and edit sample parking values. Failed saves do not publish a false update.'),
('FR11 / Must','Local sign-in / guest / role separation','Valid demo role enters its own area; failed attempts lock temporarily; residents/guests cannot open staff routes. Guest actions remain local demo actions, not a Council account.'),
('FR12 / Should','Home and editable Profile','Search finds service tiles; greeting/profile and saved vehicle persist; Save/Cancel behave distinctly; latest card shows a repair.'),
('FR13 / Should','Staff repair management','Filter by status/room and save a status change observed in resident repair views; inspect the attached image where present.'),
('QR01 / Should','Permit reminder','Save one sample permit; request notification consent; schedule 14 days before expiry at 09:00, subject to OS scheduling.'),
('QR02 / Should','Sample rent and reminder','Show balance/history; opt-in reminder targets three days before payment at 09:00; payment collection is excluded.'),
('QR03 / Must','Local persistence','Committed reports/repairs/settings/profile survive reopen; transient ViewModel drafts are not promised after process death.'),
], [1.05,1.8,4.05],9.1)
table(['Quality target','Evaluation and present limit'],[
('Usability','Aim for a clearly labelled next action and minimal navigation. Do not claim every complete multi-step task takes five taps.'),
('Performance','Local storage and image copying run asynchronously; screens expose saving/loading states. No numerical timing, battery or memory guarantee is claimed.'),
('Accessibility / scale','Target 48dp controls, labelled meaningful icons and non-colour status. Check 150% text, dark mode and landscape; TalkBack and native-language review remain trial work [10].'),
('Reliability / privacy','Handle empty, invalid, storage-failure and permission-denied states. Exclude local personal files/databases/preferences from backup; avoid unneeded permissions.'),
], [1.4,5.5],9.2)

page('Architecture and local storage',3)
para('A single native Kotlin/Compose application uses feature-based MVVM. Screens render state; ViewModels process events; repositories own shared local records. Pure validators, distance calculations and reminder-time rules can be tested without a device. This follows Android separation-of-concerns guidance [11].')
picture(ARCH)
caption('Figure 1. State flows towards screens; user events and writes move towards repositories. External Maps/checker hand-offs are explicit user actions.')
table(['Store','Key data / schema','Reason'],[
('Room repair_requests','reference primary key; room; issueType; description; appointmentPreference; createdEpochDay; status; photoUris text list; isSample.','Structured shared records; up to three repair images. Migration 2-to-3 preserves legacy single-photo records.'),
('Room street_reports','reference primary key; category; description; locationLabel; latitude/longitude; serialised photos; date; status.','Persist map coordinates and up to three private image references together.'),
('DataStore / files','Profile and saved vehicle; role/session/lockout; one permit and reminders; parking overrides; private photo files.','Preferences are small settings. Database rows reference copied images, not temporary picker access.'),
], [1.2,3.3,2.4],9.3)
heading('Concurrency and lifecycle boundary')
para('A repository mutex serialises reference creation and writes. Street status changes are published only after storage succeeds; Room observations deliver repair changes to resident and staff screens. ViewModels retain drafts across configuration changes. Committed data is persistent, but an unsaved in-memory draft may be lost when Android kills the process. A production service would require server-side identity, ownership and conflict resolution.')

page('APIs, libraries and permissions',3)
table(['Choice','Why / alternative considered','Licence / operational consideration'],[
('Compose, Material 3, Navigation','Shared components and declarative UI rather than duplicate per-screen widgets.','AndroidX open-source components; retain applicable Apache 2.0 notices in distribution.'),
('Room / DataStore','Structured shared records versus small preferences; no extra remote backend for this pilot.','AndroidX; local storage is not a substitute for server authorisation.'),
('CameraX / system picker / Coil','In-app capture, scoped image selection and asynchronous previews.','AndroidX CameraX and Coil dependencies; notices must follow resolved dependencies.'),
('WorkManager','Persistent, battery-aware deferrable reminders rather than a continuously running service.','AndroidX; not an exact-time alarm [9].'),
('osmdroid / OSM tiles','Embedded maps without a pilot API key; external directions use an intent.','osmdroid Apache 2.0; map data ODbL and visible attribution [12]. Public tiles have usage limits and no SLA [13].'),
], [1.6,2.75,2.55],9.4)
heading('Permissions and data protection')
para('Ask for camera access after Add photo; offer gallery or no photo when refused. Ask for location only from the explicit location action. Ask for notification permission when enabling reminders. Private image imports are bounded to 20 MB and checked for readable image content. Photos and stored records are excluded from backup and transfer. Files are private to the app but are not claimed to be independently encrypted.')
para('OSM credits remain visible; normal viewport caching is distinct from prohibited bulk/offline downloads. Before any wider deployment, select a supported map library/provider and check service capacity and licences. No approval of a commercial release is implied [12,13].')

page('UI Requirements')
para('The shared controls below implement the visual hierarchy. English is the supported language. There is no language selector or separate translated Settings screen in this design.')
table(['UI element','Use in the app','Behaviour / constraints'],[
('Top bar and resident tabs','Home, Parking, Streets, Housing, Profile','Task titles and Back; selected tab follows nested routes.'),
('Service tiles and search','Home and parking finder','Home search filters service tiles; parking search matches sample names/addresses and combines with filters.'),
('Map, pins and attributed preview','Parking, permit and street/staff views','Real tiles at runtime, sample records where labelled; Street GPS action changes coordinates. No draggable/geocoding promise.'),
('Selection tiles / stepper','Repair Room, Problem, Photos, Appointment','Validate required fields at each step; photos remain optional.'),
('Image row / camera / picker','Street and repair forms','Add/remove up to three photos; permission-denied fallback; bounded imports and readable previews.'),
('Status chips / timeline','Resident reports, repairs and staff','Words accompany colour; staff write completes before publishing local status.'),
('Plate input / result card','Clean Air Zone prototype','Validate format; sample or unknown outcome; open official checker explicitly.'),
('Staff filters / editor / counts','Reports, Repairs, Parking, Analytics, Account','Separate role-guarded area. Map is inside Reports; edits update local resident views.'),
], [1.4,2.0,2.95],9.2)
para('Tap targets are based on 48dp controls; content uses theme colours and string resources. Loading, invalid input, empty results and failed storage are supported states. Large text, landscape and dark-mode evidence is retained separately from this design.')
for i,(title,intro) in enumerate([
    ('Wireframes: entry, parking and profile','W01-W06 define the entry and return journeys. Persistent resident tabs are distinct from staff navigation; permit-zone boundaries and parking values remain fictional.'),
    ('Wireframes: street reporting and repair entry','W07 is reused for street and repair attachments; street category chips are hidden for Housing. Error states are part of the journey, rather than separate dead ends.'),
    ('Wireframes: repair completion, rent and CAZ','Photo attachment is optional. Submission and progress use a stored reference; CAZ results remain sample decisions and rent actions do not collect payment.'),
    ('Wireframes: the separate staff area','Staff tabs are Reports, Repairs, Parking, Analytics and Account. Map is a view inside Reports. Resident/guest destinations are excluded from the staff shell.'),
]):

    if i==0:
        page('Wireframes',1);heading('Technical Diagrams');doc.add_heading(title,3)
    else:page(title,3)
    para(intro);picture(WF[i]);caption(f'Figure {i+2}. Refined wireframes, 2 December 2026. Schematic proportions; labelled controls and destinations are the specification, not pixel-perfect renders.')

page('User Flow / Navigation')
picture(NAV)
caption('Figure 6. Current resident/guest and staff journeys. Local shared storage is not a server connection.')
table(['State','Exit / recovery route'],[
('Bad credentials / temporary lockout','Remain on Login with feedback; guest entry is available. Never infer a real Council identity.'),
('Required input missing','Remain at the relevant field/wizard step. Corrections preserve other values.'),
('Photo unavailable / permission refused','Replace/remove attachment, use gallery or continue without it.'),
('Location unavailable','Keep the current pin and an editable address label; retry location explicitly. Address editing does not geocode.'),
('Write failed / no external handler','Retain the draft or show a clear hand-off failure. Do not claim a report was sent or saved.'),
], [2,4.9],9.6)

page('App lifecycle')
table(['Event','Behaviour'],[
('Rotation / large text / dark mode','Recompose from ViewModel state; wrap/scroll content and retain saved records.'),
('Background / process stop','Camera is lifecycle-bound; WorkManager holds scheduled jobs; unsaved drafts have no process-death guarantee.'),
('Restart / no network','Room and preferences reopen. Local tasks work without fresh tiles; no offline-map download or upload-queue claim.'),
('Invalid input / storage failure','Keep corrective feedback close to inputs; retain draft/photo on failed save; show no false success.'),
], [1.8,5.1],9.4)
heading('Scale / Orientation')
picture(RESP)
caption('Responsive layout study. The same information hierarchy is retained; long forms scroll and map attribution remains visible.')
para('Phones use a single readable column. Parking/permit layouts use side-by-side panels at compact heights; other forms remain width-bounded and scrollable. Text is in sp, spacing in dp. Theme colours support dark mode. Tablet dimensions, actual landscape rotation and 150% text were tested on the same emulator; this is not independent physical-device or translated-language coverage.')
page('Composites',1)
heading('Mock-ups')
para('These digital design refinements use the implemented layouts, current wording and shared theme. They are drawn illustrations, not final-build screenshots. Runtime maps use attributed tiles; the map areas here are diagrammatic. Only supported pilot actions are shown.')
picture(CURRENT)
caption('Current Home, Street report and compact-height staff report compositions. The Home status card is the latest repair; staff navigation is separate.')
page('Mock-ups (retained original concepts)',3)
picture(ASSETS/'supported-originals.png',5.8)
caption('Existing design board: Camera (W07), Street details (W08), My reports (W10) and Repair room (W11). These supported layouts predate this report revision. Photos, addresses and dates are illustrative design content, not live reports.')
para('Implementation refinements: Street details additionally offers explicit current-location capture; reports use local references and a demonstration notice. Repair adds optional camera/gallery photos at step 3. Shared spacing, selection colours and primary action placement remain consistent.')
page('Mock-ups (housing, CAZ and profile)',3)
picture(wireframes('composites-housing',[SCREENS[i] for i in [10,12,14,15,16,5]],coloured=True))
caption('Repair room/photos/progress, sample rent, prototype CAZ and English Profile. There is no payment collection, language switching or live Council-account connection.')
page('App Icon')
picture(ICON,6.2)
caption('The actual bridge launcher vector rendered with representative masks. Foreground and monochrome layers come from the project resources.')
heading('Colour Schemes')
table(['Token','Hex','Use'],[
('Primary','2A565F','Selection, sign-in, links and shared civic identity'),
('Action accent','D86347','Main task action, active steps and map pins'),
('Success','357544','Success labels/ticks'),
('Surface / tint','FFFFFF / F5FBF8','Content surfaces and selected/information cards'),
('Plate','EBC038 / 233471','Yellow registration field and blue strip'),
('Status','Dedicated submitted/in-progress/completed tones','Always accompanied by a word or timeline label'),
], [1.35,1.6,3.4],9.4)
heading('UI Asset Scale')
para('The bridge, launcher icon and Material icons are vectors. The adaptive launcher uses a foreground, background and monochrome layer; Android applies its mask [14]. User photos are decoded into bounded previews by Coil. Layout dp and typography sp scale independently of image pixels; long labels wrap and forms scroll. Runtime maps need fresh tiles where not cached; this is not an offline-map download feature.')
para('Main screen titles use approximately 18sp semibold; body 14sp and secondary labels 12sp. Shared spacing is 16dp outside, 12dp between cards and 8dp within groups; cards/buttons use 12dp corners and main controls use 48dp height. The colour reference is a development aid, not a claim of an independently completed contrast or TalkBack audit.')
page('References',1)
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
para('The supplied Design Report Template is preserved unchanged. This report retains its basic structure and uses its permission to refresh styling. Every illustrated action was checked against the integrated source. The earlier composite board is an internal visual reference; unsupported concepts are not included as submitted mock-ups. New diagrams are dated post-implementation refinements. Verification is recorded in docs/evidence/template-alignment/README.md.')
para('OpenAI Codex assisted with this revision, source verification, diagram generation and checking consistency with the implementation. The students remain responsible for reviewing the document, understanding the code and confirming attribution. No interviews, signatures, peer approval or pre-development dates have been fabricated. The separate mini report records individual contributions and its required sign-off.')

doc.core_properties.title='Bristol City Companion - Mobile App Design'
doc.core_properties.subject='UFCF7H-15-3 coursework design revision'
doc.core_properties.author='Omar Abdelatty and Mohammad AlAbwah'
doc.save(OUT)
print(OUT)
