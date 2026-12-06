from pathlib import Path
import shutil, zipfile
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from pptx import Presentation
from pptx.util import Inches as PI

out=Path("output-pmp")
out.mkdir(exist_ok=True)
work=out/"T04"
work.mkdir(exist_ok=True)
projects=[("01",Path("BMI_Kalkulacka"),"Kalkulačka BMI"),("02",Path("Smenarna"),"Jednoduchá směnárna"),("03",Path("PMP-T04/MobilniBankovnictvi"),"Mobilní bankovnictví"),("04",Path("PMP-T04/ZlatyRez"),"Zlatý řez")]
desc={"01":"Výpočet BMI a zobrazení kategorií.","02":"Konverze měn CZK/EUR, tři varianty aplikace včetně kurzu a grafu.","03":"Demo účet, platba ve třech krocích, Room, historie, filtrace, PDF a QR.","04":"Výpočet poměru výšky postavy a pupíku, vyhodnocení podle tolerancí, evidence a sdílení CSV."}
def archive(src,dest):
    with zipfile.ZipFile(dest,"w",zipfile.ZIP_DEFLATED) as z:
        for f in sorted(src.rglob("*")):
            if f.is_file(): z.write(f,f.relative_to(src.parent))
def ignored(dir,names):
    return [n for n in names if n in {"build",".gradle",".idea","local.properties",".git"}]
def doc_for(path, no, name, images, sources):
    d=Document(); d.add_heading(name,0);d.add_paragraph("PMP, tým T04 — úkol "+no);d.add_paragraph(desc[no])
    d.add_heading("Ukázky obrazovek",1)
    if not images: d.add_paragraph("Screenshoty nebyly pořízeny; je nutné doplnit z běžící aplikace.")
    for im in images:
        d.add_paragraph(im.name)
        d.add_picture(str(im),width=Inches(2.2))
    d.add_heading("Ukázky zdrojových kódů",1)
    for f in sources:
        d.add_heading(f.name,2)
        p=d.add_paragraph()
        r=p.add_run("\n".join(f.read_text(encoding="utf-8").splitlines()[:30]))
        r.font.name="Consolas";r.font.size=Pt(8);r.font.color.rgb=RGBColor(23,61,100)
    d.save(path)
prs=Presentation()
slide=prs.slides.add_slide(prs.slide_layouts[0]);slide.shapes.title.text="PMP – semestrální projekt";slide.placeholders[1].text="T04\nAntonín Doležal, Lukáš Neubauer, Vojtěch Nováček"
for no,src,name in projects:
    dest=work/("ukol-"+no)
    shutil.copytree(src,dest/"AndroidProjekt",ignore=ignored,dirs_exist_ok=True)
    shots=dest/"screenshots";shots.mkdir(exist_ok=True)
    originals=sorted((src/"screenshots").glob("*.png"))
    images=[]
    for i,f in enumerate(originals,1):
        target=shots/("image%02d.png"%i);shutil.copy2(f,target);images.append(target)
    code=sorted(src.glob("**/src/main/java/**/*.java"))
    doc_for(dest/("dokumentace-"+no+".docx"),no,name,images,code)
    slide=prs.slides.add_slide(prs.slide_layouts[5]);slide.shapes.title.text=name
    box=slide.shapes.add_textbox(PI(.6),PI(1.25),PI(4.5),PI(4));box.text_frame.text=desc[no]
    for i,im in enumerate(images[:2]):slide.shapes.add_picture(str(im),PI(5.2+i*2),PI(1.3),height=PI(4.7))
    if no in {"03","04"}:
        individual=out/("T04_ukol-#"+no)
        shutil.copytree(dest,individual,dirs_exist_ok=True)
        archive(individual,out/(individual.name+".zip"))
    full=out/("T04_ukol-#"+no+" - projekt")
    shutil.copytree(src,full,ignore=ignored,dirs_exist_ok=True)
    apk_dir=full/"APK";apk_dir.mkdir(exist_ok=True)
    for apk in src.glob("**/build/outputs/apk/debug/*.apk"):shutil.copy2(apk,apk_dir/(apk.parent.parent.parent.parent.name+"-"+apk.name))
    archive(full,out/(full.name+".zip"))
prs.save(work/"prezentace-T04.pptx")
archive(work,out/"projekt-PMP -T04.zip")
