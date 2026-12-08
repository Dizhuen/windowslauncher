#!/usr/bin/env python3
"""Replace baked-in English 'start'/'Start' text on XP and 98 Start buttons with Russian 'пуск'/'Пуск'."""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

DEJAVU_OBLIQUE = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Oblique.ttf"
DEJAVU_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"


def localize_xp(path: str) -> None:
    if not os.path.exists(path):
        return
    im = Image.open(path).convert("RGBA")
    w, h = im.size
    px = im.load()

    # Smooth horizontal linear interpolation between clean columns x0=65 and x1=196
    x0, x1 = 65, 196
    for y in range(14, h - 14):
        c0 = px[x0, y]
        c1 = px[x1, y]
        for x in range(x0 + 1, x1):
            t = (x - x0) / float(x1 - x0)
            px[x, y] = tuple(int(round(c0[i] * (1.0 - t) + c1[i] * t)) for i in range(4))

    font = ImageFont.truetype(DEJAVU_OBLIQUE, 38)
    text = "пуск"
    tmp = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    bbox = ImageDraw.Draw(tmp).textbbox((0, 0), text, font=font, stroke_width=1)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    tx = 72 + (120 - tw) // 2 - bbox[0]
    ty = (h - th) // 2 - bbox[1] - 3

    shadow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).text(
        (tx + 2, ty + 2), text, font=font,
        fill=(18, 58, 12, 185), stroke_width=1, stroke_fill=(18, 58, 12, 185)
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=1.1))
    im = Image.alpha_composite(im, shadow)

    fg = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(fg).text(
        (tx, ty), text, font=font,
        fill=(255, 255, 255, 255), stroke_width=1, stroke_fill=(255, 255, 255, 255)
    )
    im = Image.alpha_composite(im, fg)
    im.save(path, "PNG", optimize=True)
    print(f"Localized XP Start button: {path}")


def localize_98(path: str) -> None:
    if not os.path.exists(path):
        return
    im = Image.open(path).convert("RGBA")
    w, h = im.size
    px = im.load()
    bg = px[85, 15]
    for x in range(86, w - 10):
        for y in range(10, h - 12):
            px[x, y] = bg

    font = ImageFont.truetype(DEJAVU_BOLD, 44)
    tmp = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(tmp)
    b = d.textbbox((0, 0), "Пуск", font=font)
    tw, th = b[2] - b[0], b[3] - b[1]
    tx = 86 + (w - 96 - tw) // 2 - b[0]
    ty = (h - th) // 2 - b[1] - 1
    d.text((tx, ty), "Пуск", font=font, fill=255)
    tpx = tmp.load()
    for x in range(86, w - 10):
        for y in range(10, h - 12):
            if tpx[x, y] >= 128:
                px[x, y] = (0, 0, 0, 255)
    im.save(path, "PNG", optimize=True)
    print(f"Localized 98 Start button: {path}")


if __name__ == "__main__":
    localize_xp("app/src/main/res/drawable/start.png")
    localize_98("app/src/main/res/drawable/start_98.png")
