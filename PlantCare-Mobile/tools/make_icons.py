"""
Generates the PlantCare app logo and every icon size the Expo app needs.

    python tools/make_icons.py            (run from the PlantCare-Mobile folder)

Design: a cream leaf with a midrib and veins, framed by four rounded "scan" corners, on a deep
forest-to-leaf green gradient. Everything is drawn at 4x size and downscaled for smooth edges.

Outputs (assets/images/):
  icon.png                     1024  full-bleed square app icon
  android-icon-background.png  1024  adaptive icon background (gradient)
  android-icon-foreground.png  1024  adaptive icon foreground (leaf + scan corners, safe-zone sized)
  android-icon-monochrome.png  1024  Android 13 themed icon (white silhouette)
  splash-icon.png              1024  rounded logo for the splash screen
  logo-mark.png                 512  rounded logo used inside the app (welcome, login, about)
  favicon.png                    48  web favicon
"""
import math
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

OUT = Path(__file__).resolve().parent.parent / "assets" / "images"
SS = 4  # supersampling factor

FOREST = (27, 67, 50)      # #1B4332
PRIMARY = (45, 106, 79)    # #2D6A4F
LEAF = (64, 145, 108)      # #40916C
MINT = (149, 213, 178)     # #95D5B2
CREAM = (250, 246, 238)    # #FAF6EE


def gradient(size):
    """Diagonal forest -> leaf gradient with a soft light spot top-left."""
    w = h = size
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        for x in range(w):
            t = (x + y) / (2 * (w - 1))
            t = t * t * (3 - 2 * t)  # smoothstep
            r = FOREST[0] + (LEAF[0] - FOREST[0]) * t
            g = FOREST[1] + (LEAF[1] - FOREST[1]) * t
            b = FOREST[2] + (LEAF[2] - FOREST[2]) * t
            d = math.hypot(x - w * 0.22, y - h * 0.18) / (w * 0.9)
            glow = max(0.0, 1 - d) ** 2 * 26
            px[x, y] = (int(min(255, r + glow)), int(min(255, g + glow)), int(min(255, b + glow)))
    return img


def gradient_fast(size):
    small = gradient(256)
    return small.resize((size, size), Image.BICUBIC)


def leaf_polygon(cx, cy, length, width, angle_deg, n=220):
    """Almond leaf: pointed tip, rounder base. Returns outline points and axis helpers."""
    a = math.radians(angle_deg)
    ca, sa = math.cos(a), math.sin(a)
    pts_l, pts_r = [], []
    for i in range(n + 1):
        t = i / n                      # 0 = base, 1 = tip
        half = width / 2 * (math.sin(math.pi * t) ** 0.85) * (1 - 0.18 * t)
        u = (t - 0.5) * length         # along axis
        for side, arr in ((1, pts_l), (-1, pts_r)):
            v = side * half
            arr.append((cx + u * ca - v * sa, cy + u * sa + v * ca))
    return pts_l + pts_r[::-1]


def axis_point(cx, cy, length, angle_deg, t, offset=0.0):
    a = math.radians(angle_deg)
    u = (t - 0.5) * length
    return (cx + u * math.cos(a) - offset * math.sin(a), cy + u * math.sin(a) + offset * math.cos(a))


def draw_leaf(draw, cx, cy, length, width, angle, fill, vein):
    """Leaf body, stem, midrib and veins."""
    # stem
    base = axis_point(cx, cy, length, angle, 0.02)
    stem_end = axis_point(cx, cy, length, angle, -0.13, offset=-length * 0.03)
    draw.line([stem_end, base], fill=fill, width=int(length * 0.045))
    draw.ellipse([stem_end[0] - length * 0.0225, stem_end[1] - length * 0.0225,
                  stem_end[0] + length * 0.0225, stem_end[1] + length * 0.0225], fill=fill)
    draw.polygon(leaf_polygon(cx, cy, length, width, angle), fill=fill)
    if vein is None:
        return
    # midrib (tapering)
    steps = 40
    for i in range(steps):
        t0, t1 = 0.04 + 0.84 * i / steps, 0.04 + 0.84 * (i + 1) / steps
        w = length * (0.026 - 0.018 * (i / steps))
        draw.line([axis_point(cx, cy, length, angle, t0), axis_point(cx, cy, length, angle, t1)], fill=vein, width=max(1, int(w)))
    # side veins, curving toward the tip
    for t, frac in ((0.24, 0.74), (0.44, 0.70), (0.63, 0.62), (0.80, 0.50)):
        for side in (1, -1):
            half = width / 2 * (math.sin(math.pi * t) ** 0.85) * (1 - 0.18 * t)
            pts = []
            for k in range(13):
                s = k / 12
                along = t + 0.13 * s * (1 - 0.25 * s)
                off = side * half * frac * (s ** 0.9)
                pts.append(axis_point(cx, cy, length, angle, along, offset=off))
            for k in range(len(pts) - 1):
                w = length * (0.017 - 0.011 * k / (len(pts) - 1))
                draw.line([pts[k], pts[k + 1]], fill=vein, width=max(1, int(w)))


def draw_corners(draw, box, arm, thick, color):
    """Four rounded 'scan' corners around box=(x0,y0,x1,y1)."""
    x0, y0, x1, y1 = box
    r = thick / 2
    for (cx, cy, dx, dy) in ((x0, y0, 1, 1), (x1, y0, -1, 1), (x0, y1, 1, -1), (x1, y1, -1, -1)):
        draw.line([(cx, cy + dy * r), (cx + dx * arm, cy + dy * r)], fill=color, width=int(thick))
        draw.line([(cx + dx * r, cy), (cx + dx * r, cy + dy * arm)], fill=color, width=int(thick))
        for ex, ey in ((cx + dx * arm, cy + dy * r), (cx + dx * r, cy + dy * arm), (cx + dx * r, cy + dy * r)):
            draw.ellipse([ex - r, ey - r, ex + r, ey + r], fill=color)


def mark_layer(size, scale, leaf_fill=CREAM, vein=PRIMARY, corner=MINT, shadow=True):
    """Transparent layer with the leaf + scan corners centred; `scale` = fraction of the canvas used.
    Adaptive icons use 0.42 so the corners stay inside Android's 66dp safe circle (radius 0.305 of 108dp)."""
    S = size * SS
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    span = S * scale
    c = S / 2
    if shadow:
        sh = Image.new("RGBA", (S, S), (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        draw_leaf(sd, c + span * 0.02, c + span * 0.05, span * 0.80, span * 0.46, -45, (0, 0, 0, 70), None)
        sh = sh.filter(ImageFilter.GaussianBlur(span * 0.035))
        layer = Image.alpha_composite(layer, sh)
    d = ImageDraw.Draw(layer)
    half = span / 2
    draw_corners(d, (c - half, c - half, c + half, c + half), arm=span * 0.20, thick=span * 0.055, color=corner + (255,))
    draw_leaf(d, c, c + span * 0.02, span * 0.80, span * 0.46, -45, leaf_fill + (255,), vein + (255,) if vein else None)
    return layer


def rounded_mask(size, radius_frac=0.225):
    S = size * SS
    m = Image.new("L", (S, S), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * radius_frac), fill=255)
    return m


def finish(img, size):
    return img.resize((size, size), Image.LANCZOS)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    N = 1024
    S = N * SS
    bg = gradient_fast(S).convert("RGBA")

    # 1. Full-bleed app icon (launchers apply their own mask)
    icon = Image.alpha_composite(bg, mark_layer(N, 0.62))
    finish(icon, N).convert("RGB").save(OUT / "icon.png", optimize=True)

    # 2. Adaptive icon: background + foreground (content inside the 66% safe zone)
    finish(bg, N).convert("RGB").save(OUT / "android-icon-background.png", optimize=True)
    finish(mark_layer(N, 0.42), N).save(OUT / "android-icon-foreground.png", optimize=True)

    # 3. Monochrome (Android 13 themed icons): white silhouette, veins cut out
    mono = mark_layer(N, 0.42, leaf_fill=(255, 255, 255), vein=(0, 0, 0), corner=(255, 255, 255), shadow=False)
    r, g, b, a = mono.split()
    keep = ImageChops.multiply(a, r.point(lambda v: 255 if v > 128 else 0))
    white = Image.new("RGBA", mono.size, (255, 255, 255, 0))
    white.putalpha(keep)
    finish(white, N).save(OUT / "android-icon-monochrome.png", optimize=True)

    # 4. Rounded logo for splash + in-app use + favicon
    rounded = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    rounded.paste(icon, (0, 0), rounded_mask(N))
    finish(rounded, N).save(OUT / "splash-icon.png", optimize=True)
    finish(rounded, 512).save(OUT / "logo-mark.png", optimize=True)
    finish(rounded, 48).save(OUT / "favicon.png", optimize=True)

    # 5. Preview sheet (not used by the app)
    prev = Image.new("RGB", (1180, 420), CREAM)
    pd = ImageDraw.Draw(prev)
    big = finish(rounded, 300)
    prev.paste(big, (40, 60), big)
    circ = Image.new("L", (240, 240), 0)
    ImageDraw.Draw(circ).ellipse([0, 0, 239, 239], fill=255)
    adaptive = Image.alpha_composite(finish(bg, 360), finish(mark_layer(N, 0.42), 360)).crop((60, 60, 300, 300))
    prev.paste(adaptive, (400, 90), circ)
    sq = finish(rounded, 180)
    prev.paste(sq, (700, 120), sq)
    for i, sz in enumerate((96, 64, 48)):
        small = finish(rounded, sz)
        prev.paste(small, (920 + i * 0 + (0 if i == 0 else 0), 40 + sum((96, 64, 48)[:i]) + i * 30), small)
    pd.text((40, 375), "PlantCare app icon - launcher (rounded), Android adaptive (circle), small sizes", fill=FOREST)
    prev.save(OUT.parent.parent / "tools" / "icon-preview.png")
    print("icons written to", OUT)


if __name__ == "__main__":
    main()
