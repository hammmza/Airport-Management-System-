"""Render the French demonstration from the saved interface and trace captures.

Requires Pillow and ffmpeg. Set FFMPEG_EXE to the executable path if needed.
The technical trace uses a local Node demo adapter and an isolated PostgreSQL DB.
"""
import os
import shutil
import subprocess
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
VISUALS = ROOT / "docs" / "demo-visuals"
FFMPEG = os.environ.get("FFMPEG_EXE") or shutil.which("ffmpeg")
if not FFMPEG:
    raise SystemExit("Set FFMPEG_EXE or install ffmpeg.")
FONT_DIR = Path("C:/Windows/Fonts")
W, H, FPS = 1280, 720, 24
NAVY = "#10263c"
MINT = "#63d3c7"
GOLD = "#e3bd7d"

def font(size, bold=False):
    return ImageFont.truetype(str(FONT_DIR / ("segoeuib.ttf" if bold else "segoeui.ttf")), size)

def lines(draw, text, face, width):
    result, line = [], ""
    for word in text.split():
        candidate = (line + " " + word).strip()
        if line and draw.textlength(candidate, font=face) > width:
            result.append(line)
            line = word
        else:
            line = candidate
    if line:
        result.append(line)
    return result

SCENES = [
    ("01-home.png", "01  /  PORTAIL", "DJE Airport", "Le portail rassemble les horaires, les services et le parcours voyageur.", 7),
    ("02-flights.png", "02  /  VOLS", "Rechercher un vol", "Angular transmet les filtres à l’API et affiche les résultats reçus.", 7),
    ("03-booking.png", "03  /  RÉSERVATION", "Parcours voyageur", "Le formulaire guide le choix du vol, du passager et du siège. Paiement simulé.", 7),
    ("04-operations.png", "04  /  PERSONNEL", "Centre des opérations", "Aperçu simulé des indicateurs et des mouvements aéroportuaires.", 7),
    ("06-technical-trace.png", "05  /  ARCHITECTURE", "Du HTTP au SQL", "La trace montre une requête réelle via l’adaptateur Node de démonstration vers PostgreSQL. Le projet prévoit Spring Boot.", 11),
    ("05-updated-board.png", "06  /  RÉSULTAT", "Statut actualisé", "Le statut de BJ520 a été modifié en base. Le tableau affiche ensuite « Retardé » après rechargement.", 8),
]

def base(scene, index):
    image_name, tag, title, description, _ = scene
    canvas = Image.new("RGB", (W, H), NAVY)
    draw = ImageDraw.Draw(canvas)
    for x in range(0, W, 48):
        draw.line((x, 0, x, H), fill="#162e43")
    for y in range(0, H, 48):
        draw.line((0, y, W, y), fill="#162e43")
    draw.rounded_rectangle((44, 34, 94, 84), radius=14, fill="#21485a")
    draw.polygon([(53,66),(83,41),(73,60),(60,69)], fill=MINT)
    draw.polygon([(53,66),(83,41),(65,61)], fill="#f6e7c7")
    draw.text((108, 36), "DJE Airport", font=font(25, True), fill="white")
    draw.text((109, 68), "DJERBA–ZARZIS", font=font(11, True), fill=GOLD)
    draw.text((44, 151), tag, font=font(16, True), fill=GOLD)
    y = 195
    for line in lines(draw, title, font(43, True), 420):
        draw.text((44, y), line, font=font(43, True), fill="white")
        y += 53
    y += 22
    for line in lines(draw, description, font(22), 410):
        draw.text((44, y), line, font=font(22), fill="#ccdde5")
        y += 32
    shot = Image.open(VISUALS / image_name).convert("RGB")
    shot.thumbnail((720, 590), Image.Resampling.LANCZOS)
    x, y = 525 + (720-shot.width)//2, 77 + (590-shot.height)//2
    draw.rounded_rectangle((x-7,y-7,x+shot.width+7,y+shot.height+7), radius=14, fill="#3a5869")
    canvas.paste(shot, (x,y))
    draw.text((44, 671), "DÉMONSTRATION  ·  ENVIRONNEMENT LOCAL", font=font(13, True), fill="#a7bbc7")
    return canvas

out = ROOT / "docs" / "DJE-Airport-demo-pro.mp4"
process = subprocess.Popen([
    FFMPEG, "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24",
    "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-", "-an", "-c:v", "mpeg4",
    "-q:v", "4", "-pix_fmt", "yuv420p", "-movflags", "+faststart", str(out)
], stdin=subprocess.PIPE)
total = sum(s[4] * FPS for s in SCENES)
previous = None
offset = 0
for i, scene in enumerate(SCENES):
    current = base(scene, i)
    for frame in range(scene[4] * FPS):
        if previous is not None and frame < 10:
            image = Image.blend(previous, current, (frame + 1) / 10)
        else:
            image = current.copy()
        d = ImageDraw.Draw(image)
        d.rectangle((0, 713, W, 719), fill="#274659")
        d.rectangle((0, 713, int(W * (offset + frame) / total), 719), fill=MINT)
        process.stdin.write(image.tobytes())
    previous = current
    offset += scene[4] * FPS
process.stdin.close()
if process.wait():
    raise SystemExit("Video encoding failed")
print(out)
