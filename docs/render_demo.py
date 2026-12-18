"""Render the French DJE Airport demo from captured local UI previews.
Requires Pillow and ffmpeg on PATH, or FFMPEG_EXE pointing to ffmpeg.
"""
import os, shutil, subprocess, math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DOC = ROOT / 'docs'
ffmpeg = os.environ.get('FFMPEG_EXE') or shutil.which('ffmpeg')
if not ffmpeg:
    raise SystemExit('Set FFMPEG_EXE to the ffmpeg executable')
fontdir = Path('C:/Windows/Fonts')
def font(size, bold=False):
    return ImageFont.truetype(str(fontdir / ('segoeuib.ttf' if bold else 'segoeui.ttf')), size)
W,H,FPS = 1280,720,24
scenes = [
 ('home-preview.png','01 / ACCUEIL','DJE Airport','Une interface pour préparer son passage à Djerba–Zarzis.'),
 ('flights-preview.png','02 / VOLS','Tableau des vols','Les voyageurs consultent les départs et arrivées et filtrent les horaires.'),
 ('booking-preview.png','03 / RÉSERVATION','Parcours invité','Le parcours de réservation est présenté en mode démonstration. Aucun paiement réel.'),
 ('staff-preview.png','04 / PERSONNEL','Centre des opérations','Le tableau de bord rassemble les indicateurs et les mouvements des vols.'),
 (None,'05 / ARCHITECTURE','Du navigateur à la base','Angular envoie des requêtes REST à Spring Boot. Le backend utilise JPA pour accéder à PostgreSQL.'),
]
def wrap(draw, text, f, width):
    lines=[]; line=''
    for word in text.split():
        candidate=(line+' '+word).strip()
        if draw.textlength(candidate,font=f)>width and line:
            lines.append(line); line=word
        else: line=candidate
    if line: lines.append(line)
    return lines
def frame(scene, index, t):
    name,tag,title,desc=scene
    im=Image.new('RGB',(W,H),'#10263c'); d=ImageDraw.Draw(im)
    for x in range(0,W,48):
        d.line((x,0,x,H), fill='#152d43')
    for y in range(0,H,48):
        d.line((0,y,W,y), fill='#152d43')
    d.rounded_rectangle((48,34,92,78),radius=12,fill='#1c4656')
    d.polygon([(57,65),(83,43),(76,58),(65,64)],fill='#58c9c0')
    d.text((105,38),'DJE Airport',font=font(24,True),fill='#ffffff')
    d.text((105,67),'DJERBA–ZARZIS',font=font(11,True),fill='#d8ad68')
    d.text((48,145),tag,font=font(15,True),fill='#d8ad68')
    y=188
    for line in wrap(d,title,font(42,True),420):
        d.text((48,y),line,font=font(42,True),fill='#ffffff'); y+=52
    y+=22
    for line in wrap(d,desc,font(23),410):
        d.text((48,y),line,font=font(23),fill='#c8d9e1'); y+=34
    if name:
        pic=Image.open(DOC/name).convert('RGB')
        pic.thumbnail((690,570),Image.Resampling.LANCZOS)
        x=560+(690-pic.width)//2; yy=95+(570-pic.height)//2
        d.rounded_rectangle((x-6,yy-6,x+pic.width+6,yy+pic.height+6),radius=12,fill='#3b5365')
        im.paste(pic,(x,yy))
    else:
        for j,(label,sub) in enumerate([('Angular','Interface utilisateur'),('Spring Boot','API REST · services · JPA'),('PostgreSQL','Stockage relationnel')]):
            yy=145+j*145
            d.rounded_rectangle((595,yy,1180,yy+100),radius=18,fill='#1b4053',outline='#58c9c0',width=2)
            d.text((625,yy+12),label,font=font(30,True),fill='#ffffff')
            d.text((625,yy+54),sub,font=font(19),fill='#c8d9e1')
            if j<2: d.text((866,yy+100),'↕',font=font(26),fill='#d8ad68')
    d.text((48,674),'DÉMONSTRATION  ·  DONNÉES SIMULÉES',font=font(13,True),fill='#a9becb')
    d.rectangle((0,713,int(W*(index+t)/len(scenes)),719),fill='#58c9c0')
    return im
out=DOC/'DJE-Airport-demo.mp4'
proc=subprocess.Popen([ffmpeg,'-y','-loglevel','error','-f','rawvideo','-vcodec','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-an','-c:v','mpeg4','-q:v','4','-pix_fmt','yuv420p','-movflags','+faststart',str(out)],stdin=subprocess.PIPE)
for i,scene in enumerate(scenes):
    # Render text and screenshots once per scene; animate the progress bar.
    base=frame(scene,i,0)
    for n in range(7*FPS):
        im=base.copy()
        ImageDraw.Draw(im).rectangle((0,713,int(W*(i+n/(7*FPS))/len(scenes)),719),fill='#58c9c0')
        proc.stdin.write(im.tobytes())
proc.stdin.close()
if proc.wait(): raise SystemExit('ffmpeg failed')
print(out)

