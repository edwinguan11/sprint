from PIL import Image, ImageDraw, ImageFont
import math, os

OUT = r'C:/Users/GZB10/study-sprint'
AND = OUT + '/android/res/drawable'
os.makedirs(AND, exist_ok=True)

CREAM = (244, 238, 225)
GREEN = (31, 95, 82)
RED = (194, 64, 44)
INK = (34, 40, 44)

def make(size):
    S = size * 4  # supersample
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    r = int(S * 0.22)
    d.rounded_rectangle([0, 0, S - 1, S - 1], radius=r, fill=CREAM)
    # green frame
    m = int(S * 0.055)
    d.rounded_rectangle([m, m, S - m, S - m], radius=int(r * 0.8), outline=GREEN, width=max(4, int(S * 0.018)))
    # faint rules (notebook)
    for i in range(1, 8):
        y = int(S * 0.14 + i * S * 0.095)
        if y < S * 0.86:
            d.line([(S * 0.09, y), (S * 0.91, y)], fill=(207, 197, 174, 150), width=max(2, int(S * 0.004)))
    # rotated red seal
    seal = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    sd = ImageDraw.Draw(seal)
    half = int(S * 0.265)
    c = S // 2
    sd.rounded_rectangle([c - half, c - half, c + half, c + half], radius=int(S * 0.045), fill=RED)
    sd.rounded_rectangle([c - half + int(S * 0.035), c - half + int(S * 0.035),
                          c + half - int(S * 0.035), c + half - int(S * 0.035)],
                         radius=int(S * 0.025), outline=(255, 240, 232, 150), width=max(2, int(S * 0.008)))
    seal = seal.rotate(-7, resample=Image.BICUBIC, center=(c, c))
    img = Image.alpha_composite(img, seal)
    d = ImageDraw.Draw(img)
    f = ImageFont.truetype(r'C:/Windows/Fonts/msjhbd.ttc', int(S * 0.40))
    txt = '衝'
    bb = d.textbbox((0, 0), txt, font=f)
    d.text((c - (bb[2] - bb[0]) / 2 - bb[0], c - (bb[3] - bb[1]) / 2 - bb[1]), txt, font=f, fill=(250, 243, 232))
    # small tick bottom-right
    tw = max(5, int(S * 0.022))
    pts = [(S * 0.66, S * 0.80), (S * 0.745, S * 0.865), (S * 0.885, S * 0.70)]
    d.line(pts, fill=INK, width=tw, joint='curve')
    return img.resize((size, size), Image.LANCZOS)

for s, name in [(512, 'icon-512.png'), (192, 'icon-192.png')]:
    make(s).save(os.path.join(OUT, name))
    print('wrote', name)

make(512).save(AND + '/icon.png')
print('wrote android icon')
