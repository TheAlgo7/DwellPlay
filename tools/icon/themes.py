"""
DwellPlay's themes: one soft material each, tinted a little towards its accent and lit from the top
left. Computes the palettes (OKLCH, so every theme has the same depth), checks their contrast, and
draws the launcher and splash art, which needs real blurred shades that Android vectors can't do.

    python tools/icon/themes.py            check, then write every drawable, mipmap, colour and style
    python tools/icon/themes.py --kotlin   print the palettes for ui/theme/Theme.kt

Needs numpy and Pillow. The mark itself comes from mark.py.
"""
import math
import os
import sys
from functools import lru_cache

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter

from mark import HERE, geometry, outline, _centroid

APP = os.path.join(HERE, "..", "..", "app", "src")

# key: (accent, ink on it, chroma of the material). The first is the default and has no suffix.
THEMES = {
    "champagne": ("#C9AD7F", "dark", 0.006),
    "ice": ("#8ABCE8", "dark", 0.012),
    "titanium": ("#D1D5DB", "dark", 0.004),
    "amber": ("#E8A65D", "dark", 0.010),
    "violet": ("#A78BFA", "dark", 0.014),
    "crimson": ("#C9183C", "light", 0.008),
    "doom": ("#6FCB45", "dark", 0.018),
}
HUE = {"crimson": 285.0, "champagne": 58.0}  # crimson on cool graphite (its own hue turns it brown); gold a little warmer than its own, which reads olive


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def lin(c):
    c = c / 255
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def lum(h):
    r, g, b = (lin(v) for v in rgb(h))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a, b):
    x, y = sorted((lum(a), lum(b)), reverse=True)
    return (x + 0.05) / (y + 0.05)


def to_oklch(h):
    r, g, b = (lin(v) for v in rgb(h))
    l = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b) ** (1 / 3)
    m = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b) ** (1 / 3)
    s = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b) ** (1 / 3)
    L = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
    a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    b2 = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    return L, math.hypot(a, b2), math.degrees(math.atan2(b2, a)) % 360


def oklch(L, C, H):
    a, b = C * math.cos(math.radians(H)), C * math.sin(math.radians(H))
    l = (L + 0.3963377774 * a + 0.2158037573 * b) ** 3
    m = (L - 0.1055613458 * a - 0.0638541728 * b) ** 3
    s = (L - 0.0894841775 * a - 1.2914855480 * b) ** 3
    out = (4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
           -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
           -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s)
    enc = lambda v: 12.92 * v if v <= 0.0031308 else 1.055 * v ** (1 / 2.4) - 0.055
    return "#" + "".join(f"{round(255 * min(1, max(0, enc(min(1, max(0, v)))))):02X}" for v in out)


def palette(key):
    accent, ink, c = THEMES[key]
    L, C, H = to_oklch(accent)
    h = HUE.get(key, H)
    p = dict(
        canvas=oklch(0.258, c, h), canvasRaised=oklch(0.274, c, h), surface=oklch(0.274, c, h),
        surfaceHigh=oklch(0.300, c, h), surfaceTop=oklch(0.335, c, h),
        text=oklch(0.962, c * 0.4, h), text2=oklch(0.775, c, h), text3=oklch(0.690, c, h),
        accent=accent, onAccent=oklch(0.175, c * 1.4, h) if ink == "dark" else "#F7F4F5",
        light=oklch(0.350, c * 1.2, h), shade=oklch(0.155, c * 0.8, h),
        faceTop=oklch(0.300, c * 1.1, h), faceBottom=oklch(0.238, c, h),
        well=oklch(0.222, c, h), edge=oklch(0.575, c, h),
        accentInk=accent if contrast(accent, oklch(0.300, c, h)) >= 4.5 else oklch(0.66, C, H),
        accentTop=oklch(min(L + (0.045 if ink == "dark" else 0.028), 0.95), C, H), accentBottom=oklch(L - 0.075, C, H),
    )
    return p


def check(key, p):
    rows = [("text / raised", "text", "faceTop", 7), ("text2 / raised", "text2", "faceTop", 4.5), ("text3 / raised", "text3", "faceTop", 4.5),
            ("on accent, light end", "onAccent", "accentTop", 4.5), ("on accent, dark end", "onAccent", "accentBottom", 4.5),
            ("field edge / canvas", "edge", "canvas", 3), ("accent icon / raised", "accentInk", "faceTop", 3), ("accent line / well", "accentInk", "well", 3)]
    out, ok = [], True
    for name, a, b, need in rows:
        v = contrast(p[a], p[b])
        ok &= v >= need
        out.append(f"{name} {v:.2f}{'' if v >= need else ' FAIL needs ' + str(need)}")
    print(f"{key:10} " + ", ".join(out))
    return ok


def kotlin(key, p):
    lines = [f"val {key.capitalize()}Colors =", "    Colors("]
    for n in ("canvas", "canvasRaised", "surface", "surfaceHigh", "surfaceTop"):
        lines.append(f"        {n} = Color(0xFF{p[n][1:]}),")
    lines.append(f"        hairline = Color(0x18{p['text'][1:]}),")
    for n in ("text", "text2", "text3", "accent", "onAccent", "light", "shade", "faceTop", "faceBottom", "well", "edge", "accentInk", "accentTop", "accentBottom"):
        lines.append(f"        {n} = Color(0xFF{p[n][1:]}),")
    return "\n".join(lines + ["    )", ""])


@lru_cache(maxsize=None)
def mark_mask(px, width):
    """The mark `width` px wide, optically centred on a px square, antialiased."""
    k = 4
    shapes = geometry()
    pts = np.vstack([outline(a, r) for a, r in shapes])
    (x0, y0), (x1, y1) = pts.min(0), pts.max(0)
    s = width / (x1 - x0)
    cx, cy = _centroid(shapes)
    ox, oy = ((x0 + x1) / 2 + cx) / 2, ((y0 + y1) / 2 + cy) / 2
    big = Image.new("L", (px * k, px * k))
    d = ImageDraw.Draw(big)
    for poly, radii in shapes:
        d.polygon([(((x - ox) * s + px / 2) * k, ((y - oy) * s + px / 2) * k) for x, y in outline(poly, radii)], fill=255)
    return big.resize((px, px), Image.LANCZOS)


def ramp(px, a, b, lo, hi):
    """Top-left to bottom-right gradient, spanning lo..hi of the diagonal."""
    y, x = np.mgrid[0:px, 0:px] / (px - 1)
    t = np.clip(((x + y) / 2 - lo) / (hi - lo), 0, 1)[..., None]
    return Image.fromarray(np.uint8(np.array(rgb(a)) * (1 - t) + np.array(rgb(b)) * t + 0.5))


def raised_mark(px, width, top, bottom, light, shade):
    """The mark standing out of the surface: cast shade, lit edge, a rounded face."""
    m = mark_mask(px, width)
    u = width / 100
    art = Image.new("RGBA", (px, px))

    def cast(color, off, blur, alpha):
        a = ImageChops.offset(m, round(off * u), round(off * u)).filter(ImageFilter.GaussianBlur(blur * u)).point(lambda v: round(v * alpha))
        layer = Image.new("RGBA", (px, px), rgb(color) + (0,))
        layer.putalpha(a)
        art.alpha_composite(layer)

    cast(light, -3.2, 4.0, 0.95)
    cast(shade, 5.0, 6.0, 0.95)
    cast(shade, 1.6, 1.6, 0.55)
    face = ramp(px, top, bottom, 0.28, 0.72).convert("RGBA")
    # The bevel: a lit line along the upper-left edges, a dark one along the lower right.
    for off, color, alpha in ((1.5, (255, 255, 255), 0.55), (-1.5, (0, 0, 0), 0.32)):
        inner = ImageChops.offset(m, round(off * u), round(off * u)).filter(ImageFilter.GaussianBlur(0.9 * u))
        line = ImageChops.subtract(m, inner).point(lambda v: round(v * alpha))
        layer = Image.new("RGBA", (px, px), color + (0,))
        layer.putalpha(line)
        face.alpha_composite(layer)
    face.putalpha(m)
    art.alpha_composite(face)
    return art


def save(art, src, folder, name):
    d = os.path.join(APP, src, "res", folder)
    os.makedirs(d, exist_ok=True)
    art.save(os.path.join(d, name + ".webp"), quality=92, method=4)


def text(src, folder, name, body):
    d = os.path.join(APP, src, "res", folder)
    os.makedirs(d, exist_ok=True)
    with open(os.path.join(d, name), "w", newline="\n", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by tools/icon/themes.py; edit it there. -->\n' + body)


def tile(top, bottom):
    return f'''<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="22"
                android:startY="22"
                android:endX="86"
                android:endY="86"
                android:startColor="{top}"
                android:endColor="{bottom}" />
        </aapt:attr>
    </path>
</vector>
'''


def write_all():
    out = os.path.join(HERE, "png")
    os.makedirs(out, exist_ok=True)
    colors, base, splash = [], [], []
    for i, key in enumerate(THEMES):
        p = palette(key)
        s = "" if i == 0 else "_" + key
        # Launcher: the accent mark raised from the theme's own material. 108dp at xxxhdpi.
        fg = raised_mark(432, 52 * 4, p["accentTop"], p["accentBottom"], p["light"], p["shade"])
        save(fg, "main", "drawable-xxxhdpi", "ic_launcher_foreground" + s)
        text("main", "drawable", f"ic_launcher_background{s}.xml", tile(p["faceTop"], p["faceBottom"]))
        # Debug builds wear the inverse, a dark mark on the accent, so the two apps never look alike.
        dl, dc, dh = to_oklch(p["accent"])
        dbg = raised_mark(432, 52 * 4, p["faceTop"], p["faceBottom"], oklch(min(0.97, dl + 0.1), dc * 0.8, dh), oklch(dl - 0.25, dc * 0.8, dh))
        save(dbg, "debug", "drawable-xxxhdpi", "ic_launcher_foreground" + s)
        text("debug", "drawable", f"ic_launcher_background{s}.xml", tile(p["accentTop"], p["accentBottom"]))
        text("main", "mipmap-anydpi-v26", f"ic_launcher{s}.xml", f'''<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background{s}" />
    <foreground android:drawable="@drawable/ic_launcher_foreground{s}" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
''')
        # Splash: 288dp at xxhdpi, inside the 192dp circle the system shows.
        save(raised_mark(864, 144 * 3, p["accentTop"], p["accentBottom"], p["light"], p["shade"]), "main", "drawable-xxhdpi", "splash_mark" + s)
        colors.append(f'    <color name="canvas{s}">#FF{p["canvas"][1:]}</color>')
        if i:
            head = f'    <style name="Theme.DwellPlay.{key.capitalize()}">\n        <item name="android:windowBackground">@color/canvas{s}</item>\n        <item name="android:colorBackground">@color/canvas{s}</item>\n'
            base.append(head + "    </style>\n")
            splash.append(head + f'        <item name="android:windowSplashScreenBackground">@color/canvas{s}</item>\n        <item name="android:windowSplashScreenAnimatedIcon">@drawable/splash_mark{s}</item>\n    </style>\n')
        # A flat 512 px copy for the store and for looking at.
        big = ramp(1024, p["faceTop"], p["faceBottom"], 0, 1).convert("RGBA")
        big.alpha_composite(raised_mark(1024, round(52 / 72 * 1024), p["accentTop"], p["accentBottom"], p["light"], p["shade"]))
        big.convert("RGB").resize((512, 512), Image.LANCZOS).save(os.path.join(out, f"dwellplay-icon-{key}.png"), optimize=True)
    text("main", "values", "colors.xml", "<resources>\n    <!-- Each theme's canvas, behind the window before Compose draws. -->\n" + "\n".join(colors) + "\n</resources>\n")
    common = '''        <item name="android:windowBackground">@color/canvas</item>
        <item name="android:colorBackground">@color/canvas</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <!-- Cars have odd cutouts; Google asks for ALWAYS or NEVER, not the phone defaults. -->
        <item name="android:windowLayoutInDisplayCutoutMode">always</item>
        <item name="android:windowLightStatusBar">false</item>
'''
    text("main", "values", "themes.xml", '<resources>\n    <!-- Dark only: a car cabin at night. -->\n    <style name="Theme.DwellPlay" parent="android:Theme.Material.NoActionBar">\n' + common + "    </style>\n\n" + "\n".join(base) + "</resources>\n")
    text("main", "values-v31", "themes.xml", '<resources>\n    <!-- Android 12+: the raised mark on the theme\'s canvas while the app starts, not the icon tile. Android 13+ picks it per theme (ui/theme/Themes.kt). -->\n    <style name="Theme.DwellPlay" parent="android:Theme.Material.NoActionBar">\n' + common
         + '        <item name="android:windowSplashScreenBackground">@color/canvas</item>\n        <item name="android:windowSplashScreenAnimatedIcon">@drawable/splash_mark</item>\n    </style>\n\n' + "\n".join(splash) + "</resources>\n")


if __name__ == "__main__":
    good = all([check(k, palette(k)) for k in THEMES])
    if "--kotlin" in sys.argv:
        print("\n".join(kotlin(k, palette(k)) for k in THEMES))
    elif good:
        write_all()
    sys.exit(0 if good else 1)
