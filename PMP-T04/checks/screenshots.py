import re
import subprocess
import time
import pathlib
import xml.etree.ElementTree as ET

root = pathlib.Path("PMP-T04")

def adb(*args):
    return subprocess.check_output(["adb", *args])

def shell(*args):
    return adb("shell", *args)

def nodes():
    shell("uiautomator", "dump", "/sdcard/window.xml")
    return list(ET.fromstring(adb("exec-out", "cat", "/sdcard/window.xml")).iter("node"))

def tap(label, exact=True):
    for _ in range(5):
        for node in nodes():
            text = node.get("text", "")
            if (text == label if exact else label in text):
                x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.get("bounds")))
                shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
                time.sleep(.6)
                return
        dims=re.findall(r"\d+",shell("wm","size").decode().splitlines()[-1])
        w,h=map(int,dims[-2:])
        shell("input","swipe",str(w//2),str(int(h*.8)),str(w//2),str(int(h*.3)),"350")
    raise RuntimeError("Not found: "+label)

def enter(label, value):
    tap(label)
    shell("input","text",value)
    shell("input","keyevent","4")
    time.sleep(.3)

def save(project, name):
    path=root/project/"screenshots"/(name+".png")
    path.parent.mkdir(exist_ok=True)
    path.write_bytes(adb("exec-out","screencap","-p"))

def start(project,pkg,activity):
    adb("install","-r",str(root/project/"app/build/outputs/apk/debug/app-debug.apk"))
    shell("am","start","-n",pkg+"/"+activity)
    time.sleep(2)

start("MobilniBankovnictvi","cz.vspj.banka",".LoginActivity")
save("MobilniBankovnictvi","image01")
enter("Uživatelské jméno","student")
enter("Heslo","1234")
tap("Přihlásit se")
save("MobilniBankovnictvi","image02")
tap("Nová platba")
save("MobilniBankovnictvi","image03")
enter("Číslo účtu","123456789")
enter("Částka v Kč","250")
tap("Pokračovat")
save("MobilniBankovnictvi","image04")
tap("Potvrdit demo platbu")
save("MobilniBankovnictvi","image05")
tap("Zpět na přehled")
tap("Historie")
save("MobilniBankovnictvi","image06")
tap("Zpět")
tap("QR kód (demo)")
save("MobilniBankovnictvi","image07")
start("ZlatyRez","cz.vspj.zlatyrez",".MainActivity")
save("ZlatyRez","image01")
enter("Výška postavy (cm)","180")
enter("Výška pupíku (cm)","111")
enter("Věk","21")
tap("Vypočítat a uložit měření")
save("ZlatyRez","image02")
tap("Historie měření")
save("ZlatyRez","image03")
adb("install","-r","BMI_Kalkulacka/app/build/outputs/apk/debug/app-debug.apk")
shell("am","start","-n","cz.vspj.bmi/.MainActivity")
time.sleep(2)
pathlib.Path("BMI_Kalkulacka/screenshots").mkdir(exist_ok=True)
pathlib.Path("BMI_Kalkulacka/screenshots/image01.png").write_bytes(adb("exec-out","screencap","-p"))
enter("Výška (cm)","180")
enter("Hmotnost (kg)","75")
tap("Spočítat BMI")
pathlib.Path("BMI_Kalkulacka/screenshots/image02.png").write_bytes(adb("exec-out","screencap","-p"))
