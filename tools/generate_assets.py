#!/usr/bin/env python3
"""Generates launcher icons, widget preview and README artwork without Android Studio.

Requires Pillow and NumPy. Run from the repository root:
    python3 tools/generate_assets.py
"""
from __future__ import annotations

import math
import os
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
DOCS = ROOT / "docs"
FONT_REGULAR = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

THEMES = {
    "graphite": {
        "title": "GLASS DARK",
        "gradient": ((29, 32, 42), (10, 12, 17)),
        "stroke": (255, 255, 255, 54),
        "accent": (220, 232, 255),
        "orb1": (143, 180, 255, 0.38, 0.92, 0.02, 0.40),
        "orb2": (108, 126, 166, 0.18, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (8, 9, 13),
    },
    "crimson": {
        "title": "CRIMSON GLASS",
        "gradient": ((43, 17, 25), (13, 6, 9)),
        "stroke": (255, 107, 129, 72),
        "accent": (255, 92, 122),
        "orb1": (255, 59, 92, 0.62, 0.92, -0.02, 0.42),
        "orb2": (107, 42, 74, 0.38, 0.06, 0.98, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (11, 7, 9),
    },
    "blue": {
        "title": "BLUE GLASS",
        "gradient": ((18, 36, 61), (7, 11, 20)),
        "stroke": (102, 184, 255, 66),
        "accent": (102, 184, 255),
        "orb1": (45, 125, 255, 0.55, 0.92, 0.0, 0.40),
        "orb2": (42, 79, 160, 0.30, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (7, 11, 20),
    },
    "purple": {
        "title": "VIOLET GLASS",
        "gradient": ((36, 21, 59), (11, 8, 20)),
        "stroke": (196, 155, 255, 66),
        "accent": (196, 155, 255),
        "orb1": (139, 92, 246, 0.60, 0.92, 0.0, 0.42),
        "orb2": (91, 44, 160, 0.34, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (11, 8, 20),
    },
    "green": {
        "title": "EMERALD GLASS",
        "gradient": ((16, 43, 29), (6, 16, 11)),
        "stroke": (110, 240, 174, 66),
        "accent": (110, 240, 174),
        "orb1": (16, 185, 129, 0.55, 0.92, 0.0, 0.40),
        "orb2": (31, 106, 74, 0.32, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (6, 16, 11),
    },
    "orange": {
        "title": "ORANGE GLASS",
        "gradient": ((52, 25, 11), (17, 10, 5)),
        "stroke": (255, 174, 107, 66),
        "accent": (255, 174, 107),
        "orb1": (255, 122, 26, 0.60, 0.92, 0.0, 0.40),
        "orb2": (154, 74, 26, 0.34, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (17, 10, 5),
    },
    "yellow": {
        "title": "SOLAR GLASS",
        "gradient": ((47, 39, 16), (16, 14, 5)),
        "stroke": (255, 224, 102, 66),
        "accent": (255, 224, 102),
        "orb1": (245, 197, 24, 0.50, 0.92, 0.0, 0.38),
        "orb2": (138, 115, 24, 0.30, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (16, 14, 5),
    },
    "teal": {
        "title": "TEAL GLASS",
        "gradient": ((14, 44, 47), (5, 16, 18)),
        "stroke": (94, 234, 212, 66),
        "accent": (94, 234, 212),
        "orb1": (20, 184, 166, 0.55, 0.92, 0.0, 0.40),
        "orb2": (26, 107, 122, 0.34, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (5, 16, 18),
    },
    "pink": {
        "title": "ROSE GLASS",
        "gradient": ((51, 19, 47), (17, 8, 16)),
        "stroke": (255, 143, 208, 66),
        "accent": (255, 143, 208),
        "orb1": (255, 79, 163, 0.60, 0.92, 0.0, 0.40),
        "orb2": (138, 42, 100, 0.34, 0.06, 0.95, 0.30),
        "radius_dp": 26,
        "sheen": True,
        "bg": (17, 8, 16),
    },
    "minimal": {
        "title": "MINIMAL",
        "gradient": ((14, 14, 17), (10, 10, 12)),
        "stroke": (255, 255, 255, 40),
        "accent": (242, 242, 242),
        "orb1": None,
        "orb2": None,
        "radius_dp": 22,
        "sheen": False,
        "bg": (10, 10, 11),
    },
}

def font(size: float, bold: bool = False) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REGULAR, max(1, int(round(size))))


def overlay_color(hex_color: tuple[int, int, int], alpha: int) -> tuple[int, int, int, int]:
    return (*hex_color, alpha)


def build_glass(
    width: int,
    height: int,
    theme_key: str,
    radius: int | None = None,
) -> Image.Image:
    """High-quality RGBA glass card rendered with NumPy gradients + Pillow mask."""
    t = THEMES[theme_key]
    y = np.linspace(0, 1, height)[:, None]
    x = np.linspace(0, 1, width)[None, :]
    mix = np.clip(0.58 * x + 0.42 * y, 0, 1)[..., None]
    c1 = np.array(t["gradient"][0], dtype=np.float32)
    c2 = np.array(t["gradient"][1], dtype=np.float32)
    arr = c1[None, None, :] * (1.0 - mix) + c2[None, None, :] * mix

    if t["sheen"]:
        sheen = (np.clip(1.0 - y / 0.46, 0, 1) * 0.055)[..., None]
        arr = arr * (1.0 - sheen) + 255.0 * sheen

    gy, gx = np.mgrid[0:height, 0:width].astype(np.float32)
    for key in ("orb1", "orb2"):
        orb = t.get(key)
        if not orb:
            continue
        cr, cg, cb, strength, fx, fy, fr = orb
        cx, cy, radius_px = fx * width, fy * height, fr * width
        dist = np.sqrt((gx - cx) ** 2 + (gy - cy) ** 2)
        alpha = (np.exp(-((dist / radius_px) ** 2) * 2.1) * strength)[..., None]
        arr = arr * (1.0 - alpha) + np.array((cr, cg, cb), dtype=np.float32)[None, None, :] * alpha

    arr = np.clip(arr, 0, 255).astype(np.uint8)
    card = Image.fromarray(arr, "RGB").convert("RGBA")
    mask = Image.new("L", (width, height), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, width - 1, height - 1),
        radius=radius if radius is not None else int(round(26 * width / 720)),
        fill=255,
    )
    card.putalpha(mask)
    border = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    bd = ImageDraw.Draw(border)
    bd.rounded_rectangle(
        (1, 1, width - 2, height - 2),
        radius=(radius if radius is not None else int(round(26 * width / 720))) - 1,
        outline=t["stroke"],
        width=max(2, int(round(1.2 * width / 720))),
    )
    card = Image.alpha_composite(card, border)
    return card


def draw_tracked(
    draw: ImageDraw.ImageDraw,
    x: float,
    y: float,
    text: str,
    fnt: ImageFont.FreeTypeFont,
    fill: tuple[int, int, int, int],
    tracking: float = 0.0,
    anchor: str = "lm",
) -> None:
    width = sum(draw.textlength(ch, font=fnt) for ch in text) + tracking * max(0, len(text) - 1)
    if anchor == "rm":
        x -= width
    elif anchor == "mm":
        x -= width / 2
    for ch in text:
        draw.text((x, y), ch, font=fnt, fill=fill, anchor="lm")
        x += draw.textlength(ch, font=fnt) + tracking


def draw_widget(theme_key: str, width: int = 720, height: int = 340, ss: int = 2) -> Image.Image:
    """Renders a 4x2 widget mockup. All coordinates are in a 720x340 design grid."""
    W, H = width * ss, height * ss
    k = W / 720.0
    t = THEMES[theme_key]

    def px(value: float) -> int:
        return int(round(value * k))

    radius = px(t["radius_dp"] * 720 / 250.0)  # 26dp at 250dp-wide design -> ~75px
    card = build_glass(W, H, theme_key, radius=radius)
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)

    pad_x = px(36)
    top = px(24)

    # Day pill
    day_text = "СЕГОДНЯ · ПОНЕДЕЛЬНИК"
    day_font = font(px(23))
    day_w = sum(d.textlength(ch, font=day_font) for ch in day_text) + px(1.3) * (len(day_text) - 1)
    chip_h = px(40)
    d.rounded_rectangle(
        (pad_x, top, pad_x + day_w + px(36), top + chip_h),
        radius=chip_h // 2,
        fill=(255, 255, 255, 20),
        outline=(255, 255, 255, 28),
        width=max(1, px(1)),
    )
    draw_tracked(
        d,
        pad_x + px(18),
        top + chip_h / 2,
        day_text,
        day_font,
        (255, 255, 255, 200),
        tracking=px(1.3),
    )

    # Refresh button
    r = px(22)
    cx, cy = W - pad_x - r, top + chip_h // 2
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(255, 255, 255, 22), outline=(255, 255, 255, 38), width=max(1, px(1.2)))
    rr = px(9)
    d.arc((cx - rr, cy - rr, cx + rr, cy + rr), start=35, end=315, fill=(255, 255, 255, 235), width=max(2, px(2.4)))
    arr = [
        (cx + rr + px(1), cy - px(8)),
        (cx + rr + px(7), cy - px(2)),
        (cx + rr - px(3), cy - px(2)),
    ]
    d.polygon(arr, fill=(255, 255, 255, 235))

    # Hero subject
    hero_font = font(px(62), bold=True)
    d.text((pad_x, px(70)), "Математика", font=hero_font, fill=(255, 255, 255, 255), anchor="la")

    # Details
    details_font = font(px(27))
    d.text(
        (pad_x, px(146)),
        "08:30–09:15  ·  каб. 204  ·  Иванова",
        font=details_font,
        fill=(255, 255, 255, 158),
        anchor="la",
    )

    accent = (*t["accent"], 255)
    label_font = font(px(22))
    label_y = px(243)

    # Left: countdown
    draw_tracked(d, pad_x, label_y, "ДО ПЕРЕМЕНЫ", label_font, accent, tracking=px(1.4))
    d.text((pad_x - px(2), px(266)), "12:48", font=font(px(62), bold=True), fill=accent, anchor="la")

    # Right: next lesson
    right = W - pad_x
    draw_tracked(d, right, label_y, "ДАЛЕЕ", label_font, (255, 255, 255, 132), tracking=px(1.4), anchor="rm")
    d.text((right, px(268)), "10:15  ·  Физика", font=font(px(29), bold=True), fill=(255, 255, 255, 235), anchor="ra")
    d.text((right, px(303)), "каб. 305", font=font(px(27)), fill=(255, 255, 255, 170), anchor="ra")

    result = Image.alpha_composite(card, layer)
    return result.resize((width, height), Image.LANCZOS)


def add_shadow(canvas: Image.Image, card: Image.Image, x: int, y: int) -> None:
    alpha = card.getchannel("A").filter(ImageFilter.GaussianBlur(18))
    shadow = Image.new("RGBA", card.size, (0, 0, 0, 0))
    shadow.putalpha(alpha.point(lambda v: int(v * 0.55)))
    canvas.alpha_composite(shadow, (x, y + 14))


def make_docs_preview() -> None:
    import math

    order = ["graphite", "crimson", "blue", "purple", "green", "orange", "yellow", "teal", "pink", "minimal"]
    page_w = 1200
    card_w, card_h = 520, 246
    gap_x, gap_y, label_h = 24, 52, 30
    margin_x = (page_w - 2 * card_w - gap_x) // 2
    rows = math.ceil(len(order) / 2)
    header_h = 208
    page_h = header_h + rows * (card_h + gap_y) + 20

    y = np.linspace(0, 1, page_h)[:, None]
    arr = np.zeros((page_h, page_w, 3), dtype=np.float32)
    arr[..., 0] = 8 + 7 * y
    arr[..., 1] = 9 + 8 * y
    arr[..., 2] = 14 + 14 * y

    gy, gx = np.mgrid[0:page_h, 0:page_w].astype(np.float32)
    for cx, cy, rad, color, strength in [
        (page_w * 0.9, 120, 460, (255, 59, 92), 0.22),
        (page_w * 0.05, page_h * 0.45, 520, (74, 104, 170), 0.20),
        (page_w * 0.55, page_h * 0.72, 520, (110, 60, 170), 0.12),
        (page_w * 0.9, page_h * 0.96, 420, (30, 140, 110), 0.14),
    ]:
        dist = np.sqrt((gx - cx) ** 2 + (gy - cy) ** 2)
        alpha = (np.exp(-((dist / rad) ** 2) * 2.0) * strength)[..., None]
        arr = arr * (1 - alpha) + np.array(color, dtype=np.float32)[None, None, :] * alpha
    page = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGB").convert("RGBA")

    d = ImageDraw.Draw(page)
    d.text((64, 48), "Lesson Glass Widget", font=font(54, bold=True), fill=(255, 255, 255, 245))
    d.text(
        (66, 116),
        "Android 16 · Kotlin · 7 фото за импорт · шрифт, размер и 12/24 ч · 10 тем",
        font=font(22),
        fill=(255, 255, 255, 150),
    )
    d.text(
        (66, 154),
        "Концепт-превью всех тем оформления",
        font=font(19),
        fill=(255, 255, 255, 95),
    )

    for index, theme_key in enumerate(order):
        col, row = index % 2, index // 2
        t = THEMES[theme_key]
        x = margin_x + col * (card_w + gap_x)
        label_y = header_h + row * (card_h + gap_y)
        d = ImageDraw.Draw(page)
        draw_tracked(
            d,
            x + 6,
            label_y,
            t["title"],
            font(18, bold=True),
            overlay_color(t["accent"], 235),
            tracking=2.4,
        )
        card = draw_widget(theme_key, width=card_w, height=card_h, ss=2)
        card_y = label_y + label_h
        add_shadow(page, card, x, card_y)
        page.alpha_composite(card, (x, card_y))

    page.convert("RGB").save(DOCS / "preview-widget.png", "PNG", optimize=True)

def make_icon() -> Image.Image:
    """Creates 432x432 adaptive-icon foreground with transparent background."""
    ss = 3
    S = 432 * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))

    # Glass tile with a soft crimson glow clipped to the rounded shape
    x0, y0, x1, y1 = 94 * ss, 94 * ss, 338 * ss, 338 * ss
    tile_w, tile_h = x1 - x0, y1 - y0
    tile = build_glass(tile_w, tile_h, "graphite", radius=62 * ss)
    ty, tx = np.mgrid[0:tile_h, 0:tile_w].astype(np.float32)
    dist = np.sqrt((tx - tile_w * 0.88) ** 2 + (ty - tile_h * 0.08) ** 2)
    pixels = np.array(tile).astype(np.float32)
    glow_alpha = (np.exp(-((dist / (tile_w * 0.50)) ** 2) * 2.0) * 0.60)[..., None]
    glow_alpha = glow_alpha * (pixels[..., 3:4] / 255.0)
    pixels[..., :3] = pixels[..., :3] * (1.0 - glow_alpha) + np.array(
        (255, 59, 92), dtype=np.float32
    )[None, None, :] * glow_alpha
    tile = Image.fromarray(np.clip(pixels, 0, 255).astype(np.uint8), "RGBA")
    img.alpha_composite(tile, (x0, y0))

    d = ImageDraw.Draw(img)
    cx, cy = S // 2, int(186 * ss)
    ring = 46 * ss
    white = (255, 255, 255, 245)
    # Clock ring
    d.arc((cx - ring, cy - ring, cx + ring, cy + ring), start=30, end=390, fill=white, width=11 * ss)
    # Clock hands with rounded caps
    d.line((cx, cy, cx, cy - 32 * ss), fill=white, width=11 * ss)
    d.ellipse((cx - 5.5 * ss, cy - 32 * ss - 5.5 * ss, cx + 5.5 * ss, cy - 32 * ss + 5.5 * ss), fill=white)
    d.line((cx, cy, cx + 29 * ss, cy), fill=white, width=11 * ss)
    d.ellipse((cx + 29 * ss - 5.5 * ss, cy - 5.5 * ss, cx + 29 * ss + 5.5 * ss, cy + 5.5 * ss), fill=white)
    d.ellipse((cx - 10 * ss, cy - 10 * ss, cx + 10 * ss, cy + 10 * ss), fill=(255, 76, 108, 255))
    # Schedule rows
    d.rounded_rectangle((145 * ss, 274 * ss, 287 * ss, 286 * ss), radius=6 * ss, fill=(255, 255, 255, 240))
    d.rounded_rectangle((145 * ss, 298 * ss, 248 * ss, 310 * ss), radius=6 * ss, fill=(255, 255, 255, 138))
    return img.resize((432, 432), Image.LANCZOS)


def make_monochrome() -> Image.Image:
    ss = 3
    S = 432 * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cx, cy = S // 2, int(184 * ss)
    ring = 52 * ss
    white = (255, 255, 255, 255)
    d.arc((cx - ring, cy - ring, cx + ring, cy + ring), start=30, end=390, fill=white, width=13 * ss)
    d.line((cx, cy, cx, cy - 36 * ss), fill=white, width=13 * ss)
    d.line((cx, cy, cx + 32 * ss, cy), fill=white, width=13 * ss)
    d.ellipse((cx - 8 * ss, cy - 8 * ss, cx + 8 * ss, cy + 8 * ss), fill=white)
    d.rounded_rectangle((134 * ss, 272 * ss, 298 * ss, 288 * ss), radius=8 * ss, fill=white)
    d.rounded_rectangle((134 * ss, 302 * ss, 248 * ss, 318 * ss), radius=8 * ss, fill=white)
    return img.resize((432, 432), Image.LANCZOS)


def make_legacy_icon(foreground: Image.Image, size: int, round_icon: bool = False) -> Image.Image:
    canvas = build_glass(size, size, "graphite", radius=size if round_icon else int(size * 0.22)).resize((size, size), Image.LANCZOS)
    # Darken background and place the glyph from the adaptive foreground
    fg = foreground.resize((size, size), Image.LANCZOS)
    canvas = Image.alpha_composite(canvas, fg)
    return canvas


def main() -> None:
    DOCS.mkdir(parents=True, exist_ok=True)
    for directory in [
        RES / "drawable-nodpi",
        RES / "drawable-xxhdpi",
        RES / "mipmap-anydpi-v26",
        RES / "mipmap-mdpi",
        RES / "mipmap-hdpi",
        RES / "mipmap-xhdpi",
        RES / "mipmap-xxhdpi",
        RES / "mipmap-xxxhdpi",
        DOCS,
    ]:
        directory.mkdir(parents=True, exist_ok=True)

    # Launcher preview image for widget picker (4x2)
    preview = draw_widget("graphite", width=720, height=340, ss=2)
    preview.save(RES / "drawable-nodpi" / "widget_preview.png", "PNG", optimize=True)

    foreground = make_icon()
    foreground.save(RES / "drawable-xxhdpi" / "ic_launcher_foreground.png", "PNG", optimize=True)
    make_monochrome().save(RES / "drawable-xxhdpi" / "ic_launcher_monochrome.png", "PNG", optimize=True)
    foreground.resize((512, 512), Image.LANCZOS).save(DOCS / "icon.png", "PNG", optimize=True)

    legacy_master = make_legacy_icon(foreground, 432)
    densities = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for density, size in densities.items():
        legacy_master.resize((size, size), Image.LANCZOS).save(
            RES / f"mipmap-{density}" / "ic_launcher.png", "PNG", optimize=True
        )
        round_master = make_legacy_icon(foreground, 432, round_icon=True)
        round_master.resize((size, size), Image.LANCZOS).save(
            RES / f"mipmap-{density}" / "ic_launcher_round.png", "PNG", optimize=True
        )

    adaptive = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
"""
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        (RES / "mipmap-anydpi-v26" / name).write_text(adaptive, encoding="utf-8")

    make_docs_preview()
    print("Assets generated:")
    for path in [
        RES / "drawable-nodpi" / "widget_preview.png",
        RES / "drawable-xxhdpi" / "ic_launcher_foreground.png",
        RES / "drawable-xxhdpi" / "ic_launcher_monochrome.png",
        DOCS / "preview-widget.png",
        DOCS / "icon.png",
    ]:
        print(" -", path.relative_to(ROOT), path.stat().st_size, "bytes")


if __name__ == "__main__":
    main()
