#!/usr/bin/env python3
"""Generates the seasonal thematic banners (EN/RU) for GlassSchool.

Four themed 1280x600 banners in the same 2.x Liquid / Frosted Glass design
language as assets/hero-*.svg, each telling one school-year story through the
real widget states of the app:

    newyear    — New Year / winter holidays (Liquid Glass, midnight + gold)
    september  — September 1 / first bell (Liquid Glass, warm amber + emerald)
    summer     — summer holidays (Frosted Glass, aqua + sun)
    lastbell   — the last bell / end of the school year (Liquid Glass, violet)

Output goes to docs/banners/ (documentation artwork only) so the core README
assets (assets/hero-en.svg, assets/hero-ru.svg, assets/divider.svg) are not
cluttered with extra files. Nothing here is ever shipped in the APK or uploaded
to release assets.

Requires Pillow for text-width measurements, shared with generate_banners.py.
Run from the repository root:
    python3 tools/generate_thematic_banners.py
"""
from __future__ import annotations

import html
import math
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))

from generate_banners import (  # noqa: E402
    FONT_BOLD,
    FONT_MONO,
    FONT_REGULAR,
    HEIGHT,
    MONO,
    PALETTES,
    SANS,
    VERSION,
    WIDTH,
    esc,
    fit_size,
    text_width,
)

OUT = ROOT / "docs" / "banners"

# Big glass widget card on the right (banner coordinates).
CX, CY, CW, CH = 764.0, 132.0, 308.0, 344.0


# --------------------------------------------------------------------------- #
# geometry / ornaments
# --------------------------------------------------------------------------- #
def star_points(cx: float, cy: float, outer: float, inner: float, points: int = 5, rot: float = -90.0) -> str:
    coords = []
    for i in range(points * 2):
        radius = outer if i % 2 == 0 else inner
        angle = math.radians(rot + i * 180.0 / points)
        coords.append(f"{cx + radius * math.cos(angle):.1f},{cy + radius * math.sin(angle):.1f}")
    return " ".join(coords)


def sparkle(cx: float, cy: float, r: float, color: str, opacity: float = 0.9) -> str:
    """Four-point sparkle with concave sides."""
    k = r * 0.26
    return (
        f'<path d="M{cx:.1f} {cy - r:.1f} Q{cx + k:.1f} {cy - k:.1f} {cx + r:.1f} {cy:.1f} '
        f'Q{cx + k:.1f} {cy + k:.1f} {cx:.1f} {cy + r:.1f} Q{cx - k:.1f} {cy + k:.1f} {cx - r:.1f} {cy:.1f} '
        f'Q{cx - k:.1f} {cy - k:.1f} {cx:.1f} {cy - r:.1f} Z" fill="{color}" opacity="{opacity}"/>'
    )


def snowflake(cx: float, cy: float, r: float, color: str = "#EAF2FF", opacity: float = 0.7,
              width: float = 1.7, rot: float = 0.0) -> str:
    parts = [
        f'<g transform="translate({cx:.1f} {cy:.1f}) rotate({rot:.1f})" stroke="{color}" '
        f'stroke-opacity="{opacity}" stroke-width="{width}" stroke-linecap="round" fill="none">'
    ]
    for i in range(6):
        parts.append(f'<g transform="rotate({i * 60})">')
        parts.append(f'<line x1="0" y1="0" x2="0" y2="{-r:.1f}"/>')
        for frac, blen in ((0.5, 0.27), (0.78, 0.18)):
            yb = -r * frac
            dl = r * blen
            parts.append(f'<path d="M0 {yb:.1f} l{dl:.1f} {-dl:.1f} M0 {yb:.1f} l{-dl:.1f} {-dl:.1f}"/>')
        parts.append("</g>")
    parts.append(f'<circle cx="0" cy="0" r="{max(1.5, r * 0.11):.1f}" fill="{color}" fill-opacity="{opacity}" stroke="none"/>')
    parts.append("</g>")
    return "".join(parts)


def leaf(cx: float, cy: float, size: float, rot: float, grad: str) -> str:
    s = size / 40.0
    return (
        f'<g transform="translate({cx:.1f} {cy:.1f}) rotate({rot:.1f}) scale({s:.2f})">'
        f'<path d="M0 -42 C 20 -30 24 -5 0 14 C -24 -5 -20 -30 0 -42 Z" fill="url(#{grad})" '
        f'stroke="#FFE7C2" stroke-opacity=".6" stroke-width="1.2"/>'
        f'<path d="M0 14 C 1 20 2 26 2 33" stroke="#B45309" stroke-width="2.4" stroke-linecap="round" fill="none"/>'
        f'<path d="M0 -36 L0 12 M0 -24 l11 -8 M0 -18 l-11 -7 M0 -8 l13 -8 M0 -2 l-12 -7" '
        f'stroke="#FFE7C2" stroke-opacity=".55" stroke-width="1.15" stroke-linecap="round" fill="none"/>'
        f"</g>"
    )


def ornament(x: float, y: float, r: float, color: str) -> str:
    return (
        f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" fill="{color}" stroke="#fff" stroke-opacity=".55" stroke-width="1"/>'
        f'<circle cx="{x - r * 0.32:.1f}" cy="{y - r * 0.34:.1f}" r="{r * 0.3:.1f}" fill="#fff" opacity=".7"/>'
    )


def confetti(x: float, y: float, rot: float, color: str, kind: str = "rect", opacity: float = 0.92) -> str:
    if kind == "dot":
        return f'<circle cx="{x:.1f}" cy="{y:.1f}" r="3.6" fill="{color}" opacity="{opacity}"/>'
    return (
        f'<rect x="{x - 7:.1f}" y="{y - 3:.1f}" width="14" height="6" rx="2" fill="{color}" opacity="{opacity}" '
        f'transform="rotate({rot:.1f} {x:.1f} {y:.1f})"/>'
    )


def specks(color: str, base_op: float, seed: int, count: int = 26) -> str:
    out = []
    for i in range(count):
        x = ((i * 73 + seed * 17) % 101) / 101.0 * WIDTH
        y = ((i * 37 + seed * 29) % 97) / 97.0 * HEIGHT
        op = base_op * (0.45 + 0.55 * ((i * 13) % 7) / 6.0)
        out.append(f'<circle cx="{x:.0f}" cy="{y:.0f}" r="1.3" fill="{color}" opacity="{op:.2f}"/>')
    return "".join(out)


# --------------------------------------------------------------------------- #
# shared components
# --------------------------------------------------------------------------- #
def badge(x: float, y: float, label: str, accent: bool, dot: str | None, light: bool,
          accent_color: str, plain_text: str, size: float = 22, pad: int = 15, height: int = 42) -> tuple[str, float]:
    width = text_width(label, size, FONT_BOLD) + pad * 2
    if light:
        fill, stroke, text_fill, fill_op, stroke_op, weight = "#0F172A", "#0F172A", plain_text, ".05", ".13", "600"
        if accent:
            fill = stroke = text_fill = accent_color
            fill_op, stroke_op, weight = ".10", ".45", "700"
    else:
        fill, stroke, text_fill, fill_op, stroke_op, weight = "#fff", "#fff", plain_text, ".055", ".14", "600"
        if accent:
            fill = stroke = text_fill = accent_color
            fill_op, stroke_op, weight = ".14", ".55", "700"
    text_x = x + pad
    parts = [
        f'<rect x="{x:.1f}" y="{y:.1f}" width="{width:.1f}" height="{height}" rx="{height / 2:.1f}" '
        f'fill="{fill}" fill-opacity="{fill_op}" stroke="{stroke}" stroke-opacity="{stroke_op}" stroke-width="1.2"/>'
    ]
    if dot:
        parts.append(f'<circle cx="{x + pad + 5:.1f}" cy="{y + height / 2:.1f}" r="4.6" fill="{dot}"/>')
        text_x += 16
    baseline = y + height / 2 + size * 0.34
    parts.append(
        f'<text x="{text_x:.1f}" y="{baseline:.1f}" font-family="{SANS}" font-size="{size}" '
        f'font-weight="{weight}" fill="{text_fill}">{esc(label)}</text>'
    )
    return "".join(parts), width


def palette_dots(x0: float, cy: float, stroke: str, stroke_op: float, r: float = 12.5, step: float = 34) -> str:
    parts = []
    for index, (first, second) in enumerate(PALETTES):
        cx = x0 + r + index * step
        gid = f"pal{index}"
        parts.append(
            f'<defs><linearGradient id="{gid}" x1="0" y1="0" x2="1" y2="1">'
            f'<stop offset="0" stop-color="{first}"/><stop offset="1" stop-color="{second}"/></linearGradient></defs>'
            f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r}" fill="url(#{gid})" stroke="{stroke}" stroke-opacity="{stroke_op}" stroke-width="1.2"/>'
        )
    return "".join(parts)


def widget_card(v: dict, t: dict, light: bool) -> str:
    """One big glass widget card showing the themed app state."""
    x, y, w, h = CX, CY, CW, CH
    tp, ts, tt = v["text_primary"], v["text_secondary"], v["text_tertiary"]
    shadow = "hdropl" if light else "hdrop"
    parts = [f'<clipPath id="wclip"><rect x="{x}" y="{y}" width="{w}" height="{h}" rx="28"/></clipPath>']
    parts.append(
        f'<g filter="url(#{shadow})"><rect x="{x}" y="{y}" width="{w}" height="{h}" rx="28" '
        f'fill="{v["card_fill"]}" fill-opacity="{v["card_fill_op"]}"/></g>'
    )
    parts.append('<g clip-path="url(#wclip)">')
    for ox, oy, radius, color, op in v["inner_orbs"]:
        parts.append(f'<circle cx="{ox:.0f}" cy="{oy:.0f}" r="{radius}" fill="{color}" opacity="{op}" filter="url(#hblur2)"/>')
    parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h * 0.5:.0f}" fill="url(#ggloss)" opacity="{v["gloss_op"]}"/>')
    parts.append("</g>")
    parts.append(
        f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="28" fill="none" stroke="{v["stroke"]}" '
        f'stroke-opacity="{v["stroke_op"]}" stroke-width="1.2"/>'
    )
    parts.append(
        f'<line x1="{x + 26:.1f}" y1="{y + 1.6:.1f}" x2="{x + w - 26:.1f}" y2="{y + 1.6:.1f}" '
        f'stroke="#fff" stroke-opacity="{v["spec_op"]}" stroke-width="1.4" stroke-linecap="round"/>'
    )

    left, right = x + 20, x + w - 20
    # day / state chip
    chip = t["chip"]
    chip_size = fit_size(chip, 9.6, right - left - 46, FONT_MONO, 7.8)
    chip_w = text_width(chip, chip_size, FONT_MONO) + 20
    chip_y = y + 20
    parts.append(
        f'<rect x="{left:.1f}" y="{chip_y:.1f}" width="{chip_w:.1f}" height="24" rx="12" fill="{v["chip_fill"]}" '
        f'fill-opacity="{v["chip_op"]}" stroke="{v["chip_stroke"]}" stroke-opacity="{v["chip_stroke_op"]}" stroke-width=".9"/>'
    )
    parts.append(
        f'<text x="{left + 10:.1f}" y="{chip_y + 15.8:.1f}" font-family="{MONO}" font-size="{chip_size:.1f}" '
        f'font-weight="600" letter-spacing=".6" fill="{tp}" fill-opacity=".82">{esc(chip)}</text>'
    )
    # refresh button
    rcx, rcy = x + w - 32, chip_y + 12
    parts.append(
        f'<circle cx="{rcx:.1f}" cy="{rcy:.1f}" r="11" fill="{v["chip_fill"]}" fill-opacity="{v["chip_op"]}" '
        f'stroke="{v["chip_stroke"]}" stroke-opacity="{v["chip_stroke_op"]}" stroke-width=".9"/>'
    )
    parts.append(
        f'<path d="M{rcx + 2.9:.1f} {rcy - 5.1:.1f} A 6.2 6.2 0 1 1 {rcx - 3.5:.1f} {rcy + 1.8:.1f}" fill="none" '
        f'stroke="{tp}" stroke-opacity=".78" stroke-width="1.8" stroke-linecap="round"/>'
    )

    if t.get("time"):
        parts.append(
            f'<text x="{left - 1:.1f}" y="{y + 94:.1f}" font-family="{SANS}" font-size="48" font-weight="500" '
            f'letter-spacing="-1.8" fill="{tp}">{esc(t["time"])}</text>'
        )
        parts.append(
            f'<text x="{left:.1f}" y="{y + 120:.1f}" font-family="{SANS}" font-size="18.5" font-weight="600" fill="{tp}">{esc(t["hero"])}</text>'
        )
        details_y = y + 138
    else:
        hero_size = fit_size(t["hero"], 27, right - left, FONT_BOLD, 18.5)
        parts.append(
            f'<text x="{left - 0.5:.1f}" y="{y + 92:.1f}" font-family="{SANS}" font-size="{hero_size:.1f}" '
            f'font-weight="600" letter-spacing="-.2" fill="{tp}">{esc(t["hero"])}</text>'
        )
        details_y = y + 114
    det_size = fit_size(t["details"], 12.5, right - left, FONT_REGULAR, 10.2)
    parts.append(
        f'<text x="{left:.1f}" y="{details_y:.1f}" font-family="{SANS}" font-size="{det_size:.1f}" fill="{ts}">{esc(t["details"])}</text>'
    )

    # countdown
    label = t["count_label"]
    lab_size = fit_size(label, 9.8, right - left, FONT_BOLD, 8.2)
    parts.append(
        f'<text x="{left:.1f}" y="{y + 176:.1f}" font-family="{SANS}" font-size="{lab_size:.1f}" font-weight="700" '
        f'letter-spacing="1.25" fill="{v["accent"]}">{esc(label)}</text>'
    )
    count_size = fit_size(t["count"], 38, right - left, FONT_BOLD, 26)
    parts.append(
        f'<text x="{left - 0.5:.1f}" y="{y + 220:.1f}" font-family="{SANS}" font-size="{count_size:.1f}" font-weight="500" '
        f'letter-spacing="-1.2" fill="{tp}">{esc(t["count"])}</text>'
    )
    bar_y, bar_h = y + 236, 8.0
    parts.append(
        f'<rect x="{left:.1f}" y="{bar_y:.1f}" width="{right - left:.1f}" height="{bar_h}" rx="{bar_h / 2}" '
        f'fill="{v["track"]}" fill-opacity="{v["track_op"]}"/>'
    )
    parts.append(
        f'<rect x="{left:.1f}" y="{bar_y:.1f}" width="{(right - left) * v["progress"]:.1f}" height="{bar_h}" '
        f'rx="{bar_h / 2}" fill="url(#wbar)"/>'
    )
    # hairline + next lesson
    parts.append(
        f'<line x1="{left:.1f}" y1="{y + 264:.1f}" x2="{right:.1f}" y2="{y + 264:.1f}" stroke="{tp}" stroke-opacity=".10" stroke-width="1"/>'
    )
    nl = t["next_label"]
    parts.append(
        f'<text x="{left:.1f}" y="{y + 290:.1f}" font-family="{SANS}" font-size="9.8" font-weight="700" '
        f'letter-spacing="1.25" fill="{tt}">{esc(nl)}</text>'
    )
    next_size = fit_size(t["next"], 14.5, right - left, FONT_BOLD, 11.5)
    parts.append(
        f'<text x="{left:.1f}" y="{y + 312:.1f}" font-family="{SANS}" font-size="{next_size:.1f}" font-weight="600" '
        f'fill="{tp}" fill-opacity=".92">{esc(t["next"])}</text>'
    )
    return "".join(parts)


# --------------------------------------------------------------------------- #
# theme artwork
# --------------------------------------------------------------------------- #
NEWYEAR_DEFS = """
<linearGradient id="treeg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#9AF5DC"/><stop offset=".48" stop-color="#2BC49A"/><stop offset="1" stop-color="#0B7A5E"/>
</linearGradient>
<radialGradient id="starg" cx=".38" cy=".32" r=".8">
  <stop offset="0" stop-color="#FFFBE0"/><stop offset=".55" stop-color="#FFD36E"/><stop offset="1" stop-color="#F59E0B"/>
</radialGradient>
"""


def newyear_decor() -> str:
    cx = 1134.0
    parts = [
        '<ellipse cx="1134" cy="494" rx="102" ry="15" fill="#DCE8FF" opacity=".18" filter="url(#hblur2)"/>',
        f'<circle cx="{cx}" cy="74" r="36" fill="#FFD36E" opacity=".5" filter="url(#hblur2)"/>',
        f'<rect x="{cx - 11}" y="458" width="22" height="36" rx="6" fill="#8A5A3C"/>',
        f'<rect x="{cx - 11}" y="458" width="22" height="36" rx="6" fill="#fff" fill-opacity=".12"/>',
    ]
    tiers = [(250.0, 468.0, 96.0), (170.0, 396.0, 78.0), (110.0, 316.0, 58.0)]
    for apex_y, base_y, hw in tiers:
        dh = base_y - apex_y
        path = (
            f"M {cx} {apex_y} "
            f"C {cx + hw * 0.32:.1f} {apex_y + dh * 0.40:.1f} {cx + hw * 0.66:.1f} {base_y - 30:.1f} {cx + hw:.1f} {base_y - 8:.1f} "
            f"Q {cx + hw * 0.56:.1f} {base_y + 14:.1f} {cx} {base_y + 16:.1f} "
            f"Q {cx - hw * 0.56:.1f} {base_y + 14:.1f} {cx - hw:.1f} {base_y - 8:.1f} "
            f"C {cx - hw * 0.66:.1f} {base_y - 30:.1f} {cx - hw * 0.32:.1f} {apex_y + dh * 0.40:.1f} {cx} {apex_y} Z"
        )
        parts.append(
            f'<path d="{path}" fill="url(#treeg)" fill-opacity=".95" stroke="#D1FAE5" stroke-opacity=".42" '
            f'stroke-width="1.4" stroke-linejoin="round"/>'
        )
        # left-slope specular highlight
        parts.append(
            f'<path d="M {cx - 5:.1f} {apex_y + 15:.1f} C {cx - hw * 0.24:.1f} {apex_y + dh * 0.34:.1f} '
            f'{cx - hw * 0.42:.1f} {base_y - 56:.1f} {cx - hw * 0.64:.1f} {base_y - 26:.1f}" fill="none" '
            f'stroke="#FFFFFF" stroke-opacity=".3" stroke-width="2.2" stroke-linecap="round"/>'
        )
    # ornaments (drawn over the tiers, kept out of the overlap zones)
    for ox, oy, col in [
        (cx - 22, 214, "#FFD36E"), (cx + 20, 252, "#FF8A9A"), (cx - 4, 292, "#A5F3FC"),
        (cx - 46, 352, "#FFD36E"), (cx + 44, 360, "#FF8A9A"), (cx - 16, 382, "#A5F3FC"), (cx + 22, 388, "#FFD36E"),
        (cx - 62, 438, "#FF8A9A"), (cx + 58, 444, "#FFD36E"), (cx - 28, 456, "#A5F3FC"), (cx + 26, 460, "#FF8A9A"),
    ]:
        parts.append(ornament(ox, oy, 4.8, col))
    # star
    parts.append(f'<polygon points="{star_points(cx, 74, 28, 12)}" fill="url(#starg)" stroke="#FFF7CC" stroke-opacity=".85" stroke-width="1.1"/>')
    parts.append(f'<polygon points="{star_points(cx, 74, 12, 5)}" fill="#fff" opacity=".55"/>')
    # snowflakes around the tree and the card
    for fx, fy, fr, fo, frot in [
        (704, 108, 17, 0.62, 8), (1198, 122, 13, 0.5, 20), (742, 512, 21, 0.45, 14),
        (1214, 520, 17, 0.42, 32), (1094, 74, 11, 0.5, 5), (688, 420, 11, 0.4, 18),
        (1224, 430, 10, 0.4, 26), (980, 86, 9, 0.4, 12),
    ]:
        parts.append(snowflake(fx, fy, fr, color="#EAF2FF", opacity=fo, rot=frot))
    for i in range(16):
        dx = 664 + ((i * 53 + 19) % 560)
        dy = 52 + ((i * 41 + 7) % 520)
        if 750 < dx < 1084 and 118 < dy < 492:
            continue
        parts.append(f'<circle cx="{dx}" cy="{dy}" r="{1.2 + (i % 3) * 0.5:.1f}" fill="#EAF2FF" opacity="{0.22 + (i % 4) * 0.09:.2f}"/>')
    return "".join(parts)


def newyear_front() -> str:
    return (
        snowflake(1222, 348, 9, opacity=0.5, rot=12)
        + snowflake(722, 92, 8, opacity=0.5, rot=24)
        + sparkle(1096, 132, 7, "#FFE9A8", 0.85)
        + sparkle(1174, 504, 6, "#FFFFFF", 0.7)
        + "".join(
            f'<circle cx="{x}" cy="{y}" r="{r}" fill="#EAF2FF" opacity="{o}"/>'
            for x, y, r, o in [(706, 236, 1.8, 0.45), (734, 322, 1.5, 0.4), (1194, 232, 1.8, 0.45),
                               (1114, 524, 1.6, 0.4), (1206, 60, 1.4, 0.4), (700, 160, 1.4, 0.35)]
        )
    )


SEPTEMBER_DEFS = """
<linearGradient id="bellg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFF6D5"/><stop offset=".5" stop-color="#FFC857"/><stop offset="1" stop-color="#E08A28"/>
</linearGradient>
<linearGradient id="rimg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFE79A"/><stop offset="1" stop-color="#D98A25"/>
</linearGradient>
<linearGradient id="clapg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFD166"/><stop offset="1" stop-color="#A85A12"/>
</linearGradient>
<linearGradient id="leaf1" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#FFC46B"/><stop offset="1" stop-color="#F97316"/>
</linearGradient>
<linearGradient id="leaf2" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#FF8A5C"/><stop offset="1" stop-color="#DC2626"/>
</linearGradient>
<linearGradient id="leaf3" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#FFE07A"/><stop offset="1" stop-color="#F59E0B"/>
</linearGradient>
"""


def september_decor() -> str:
    cx = 1116.0
    parts = [
        f'<circle cx="{cx}" cy="280" r="156" fill="#FFB35C" opacity=".2" filter="url(#hblur)"/>',
        # handle ring (under the dome)
        f'<circle cx="{cx}" cy="142" r="15" fill="none" stroke="url(#rimg)" stroke-width="9"/>',
        f'<circle cx="{cx}" cy="142" r="15" fill="none" stroke="#fff" stroke-opacity=".35" stroke-width="2" stroke-dasharray="10 40"/>',
        # clapper
        f'<circle cx="{cx}" cy="414" r="16" fill="url(#clapg)"/>',
        f'<circle cx="{cx - 5}" cy="408" r="4.4" fill="#fff" opacity=".38"/>',
        # dome
        f'<path d="M {cx} 158 C {cx - 37} 158 {cx - 55} 196 {cx - 63} 252 C {cx - 69} 300 {cx - 78} 352 {cx - 112} 384 '
        f'L {cx + 112} 384 C {cx + 78} 352 {cx + 69} 300 {cx + 63} 252 C {cx + 55} 196 {cx + 37} 158 {cx} 158 Z" '
        f'fill="url(#bellg)" stroke="#FFECB8" stroke-opacity=".55" stroke-width="1.3"/>',
        # gloss + contour highlight
        f'<ellipse cx="{cx - 32}" cy="238" rx="12" ry="48" fill="#fff" opacity=".36" transform="rotate(12 {cx - 32} 238)"/>',
        f'<path d="M {cx - 22} 176 C {cx - 48} 214 {cx - 56} 292 {cx - 76} 356" fill="none" stroke="#fff" '
        f'stroke-opacity=".4" stroke-width="3" stroke-linecap="round"/>',
        # rim
        f'<rect x="{cx - 124}" y="378" width="248" height="28" rx="14" fill="url(#rimg)" stroke="#FFE9A8" stroke-opacity=".65" stroke-width="1.2"/>',
        f'<line x1="{cx - 108}" y1="382.5" x2="{cx + 108}" y2="382.5" stroke="#fff" stroke-opacity=".55" stroke-width="1.6" stroke-linecap="round"/>',
    ]
    # sparkles ringing the bell
    parts.append(sparkle(1214, 128, 11, "#FFE9A8", 0.95))
    parts.append(sparkle(1000, 138, 8, "#FFE9A8", 0.8))
    parts.append(sparkle(1236, 292, 7, "#FFE9C4", 0.7))
    # autumn leaves
    parts.append(leaf(702, 126, 46, -28, "leaf1"))
    parts.append(leaf(736, 508, 42, 26, "leaf2"))
    parts.append(leaf(1046, 88, 34, 44, "leaf3"))
    parts.append(leaf(1210, 486, 32, 152, "leaf1"))
    parts.append(leaf(690, 372, 26, -62, "leaf3"))
    parts.append(leaf(1146, 52, 22, 118, "leaf2"))
    # drifting amber specks
    for i in range(12):
        dx = 672 + ((i * 61 + 23) % 530)
        dy = 46 + ((i * 43 + 11) % 510)
        if 752 < dx < 1084 and 120 < dy < 490:
            continue
        parts.append(f'<circle cx="{dx}" cy="{dy}" r="{1.3 + (i % 3) * 0.5:.1f}" fill="#FFC857" opacity="{0.22 + (i % 4) * 0.08:.2f}"/>')
    return "".join(parts)


def september_front() -> str:
    return (
        leaf(1206, 86, 20, 30, "leaf3")
        + sparkle(736, 84, 7, "#FFD166", 0.85)
        + sparkle(1104, 512, 6, "#FFE9A8", 0.75)
    )


SUMMER_DEFS = """
<radialGradient id="sung" cx=".4" cy=".36" r=".75">
  <stop offset="0" stop-color="#FFFBEA"/><stop offset=".55" stop-color="#FFE066"/><stop offset="1" stop-color="#FFB347"/>
</radialGradient>
<linearGradient id="waveg1" x1="640" y1="0" x2="1280" y2="0" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#7DD3FC" stop-opacity="0"/><stop offset=".16" stop-color="#7DD3FC" stop-opacity=".42"/><stop offset="1" stop-color="#7DD3FC" stop-opacity=".42"/>
</linearGradient>
<linearGradient id="waveg2" x1="640" y1="0" x2="1280" y2="0" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#38BDF8" stop-opacity="0"/><stop offset=".18" stop-color="#38BDF8" stop-opacity=".32"/><stop offset="1" stop-color="#38BDF8" stop-opacity=".34"/>
</linearGradient>
<linearGradient id="waveg3" x1="640" y1="0" x2="1280" y2="0" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#0EA5E9" stop-opacity="0"/><stop offset=".2" stop-color="#0EA5E9" stop-opacity=".22"/><stop offset="1" stop-color="#0EA5E9" stop-opacity=".24"/>
</linearGradient>
"""


def summer_decor() -> str:
    cx, cy = 1134.0, 168.0
    parts = [f'<circle cx="{cx}" cy="{cy}" r="118" fill="#FFE066" opacity=".5" filter="url(#hblur2)"/>']
    # sun rays
    for i in range(12):
        a = math.radians(i * 30 + 15)
        r1, r2 = 72.0, (96.0 if i % 2 == 0 else 86.0)
        parts.append(
            f'<line x1="{cx + r1 * math.cos(a):.1f}" y1="{cy + r1 * math.sin(a):.1f}" '
            f'x2="{cx + r2 * math.cos(a):.1f}" y2="{cy + r2 * math.sin(a):.1f}" '
            f'stroke="#FFC24A" stroke-width="7" stroke-linecap="round" opacity=".9"/>'
        )
    parts.append(f'<circle cx="{cx}" cy="{cy}" r="54" fill="url(#sung)" stroke="#FFF7D6" stroke-opacity=".85" stroke-width="1.4"/>')
    parts.append(f'<path d="M {cx - 34} {cy - 16} A 37 37 0 0 1 {cx - 6} {cy - 38}" fill="none" stroke="#fff" stroke-opacity=".65" stroke-width="4" stroke-linecap="round"/>')
    # waves along the bottom of the right column
    parts.append('<path d="M 640 512 C 730 484 804 538 890 514 C 974 492 1046 536 1136 514 C 1206 498 1250 514 1280 506 L 1280 600 L 640 600 Z" fill="url(#waveg1)"/>')
    parts.append('<path d="M 640 540 C 742 516 820 562 920 538 C 1012 518 1092 562 1184 540 C 1232 530 1262 540 1280 534 L 1280 600 L 640 600 Z" fill="url(#waveg2)"/>')
    parts.append('<path d="M 640 566 C 750 546 844 584 950 562 C 1050 544 1140 582 1230 562 C 1250 558 1268 564 1280 560 L 1280 600 L 640 600 Z" fill="url(#waveg3)"/>')
    parts.append('<path d="M 660 509 C 738 486 806 535 890 512 C 974 490 1046 534 1136 512 C 1204 497 1248 512 1276 505" fill="none" stroke="#FFFFFF" stroke-opacity=".8" stroke-width="2.4" stroke-linecap="round"/>')
    # foam dots
    for x, y, r, o in [(760, 520, 2.6, 0.75), (824, 504, 2.0, 0.65), (1004, 504, 2.4, 0.7), (1180, 526, 2.8, 0.7),
                       (700, 548, 2.2, 0.6), (1092, 552, 2.2, 0.55), (1236, 512, 2.0, 0.65)]:
        parts.append(f'<circle cx="{x}" cy="{y}" r="{r}" fill="#FFFFFF" opacity="{o}"/>')
    # paper plane + dashed trail above the card
    parts.append('<path d="M 656 104 C 672 84 692 98 706 84" fill="none" stroke="#0E7490" stroke-opacity=".4" stroke-width="2.2" stroke-linecap="round" stroke-dasharray="5 7"/>')
    parts.append(
        '<g transform="translate(718 74) rotate(-8)">'
        '<path d="M0 0 L40 -10 L16 12 Z" fill="#FFFFFF" stroke="#0E7490" stroke-opacity=".4" stroke-width="1.1" stroke-linejoin="round"/>'
        '<path d="M16 12 L40 -10 L22 1 Z" fill="#BAE6FD"/>'
        '<path d="M0 0 L22 1 L16 12 Z" fill="#E0F2FE"/>'
        '</g>'
    )
    return "".join(parts)


def summer_front() -> str:
    return (
        sparkle(1046, 116, 7, "#FFE066", 0.95)
        + sparkle(1222, 440, 6, "#FFFFFF", 0.85)
        + sparkle(708, 252, 6, "#F59E0B", 0.55)
        + f'<circle cx="734" cy="420" r="10" fill="none" stroke="#FFFFFF" stroke-opacity=".7" stroke-width="2"/>'
        + f'<circle cx="1212" cy="300" r="7" fill="none" stroke="#FFFFFF" stroke-opacity=".65" stroke-width="1.8"/>'
        + f'<circle cx="698" cy="176" r="6" fill="none" stroke="#FFFFFF" stroke-opacity=".65" stroke-width="1.6"/>'
    )


LASTBELL_DEFS = """
<linearGradient id="capg" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#E4DAFF"/><stop offset=".5" stop-color="#9B7BF7"/><stop offset="1" stop-color="#5B21B6"/>
</linearGradient>
<linearGradient id="capg2" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#5B21B6"/><stop offset="1" stop-color="#2E1065"/>
</linearGradient>
<linearGradient id="goldg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFF0B8"/><stop offset=".55" stop-color="#FFD166"/><stop offset="1" stop-color="#F59E0B"/>
</linearGradient>
"""


def lastbell_decor() -> str:
    cx = 1124.0
    parts = [
        f'<circle cx="{cx}" cy="248" r="150" fill="#8B5CF6" opacity=".3" filter="url(#hblur)"/>',
        # cap base
        f'<path d="M {cx - 60} 226 L {cx + 60} 226 L {cx + 60} 270 Q {cx + 60} 312 {cx} 312 Q {cx - 60} 312 {cx - 60} 270 Z" '
        f'fill="url(#capg2)" stroke="#C4B5FD" stroke-opacity=".35" stroke-width="1.2"/>',
        f'<path d="M {cx - 46} 262 Q {cx - 32} 300 {cx + 6} 302" fill="none" stroke="#fff" stroke-opacity=".2" stroke-width="2.4" stroke-linecap="round"/>',
        # board thickness + board
        f'<path d="M {cx} 150 L {cx + 108} 200 L {cx} 250 L {cx - 108} 200 Z" fill="#2E1065" opacity=".85" '
        f'stroke="#2E1065" stroke-width="10" stroke-linejoin="round"/>',
        f'<path d="M {cx} 138 L {cx + 108} 188 L {cx} 238 L {cx - 108} 188 Z" fill="url(#capg)" '
        f'stroke="url(#capg)" stroke-width="8" stroke-linejoin="round"/>',
        f'<path d="M {cx - 108} 188 L {cx} 138 L {cx + 108} 188 L {cx} 238 Z" fill="none" '
        f'stroke="#EDE9FE" stroke-opacity=".5" stroke-width="1.3" stroke-linejoin="round"/>',
        f'<path d="M {cx - 96} 186 L {cx - 4} 144" fill="none" stroke="#fff" stroke-opacity=".55" stroke-width="2.4" stroke-linecap="round"/>',
        # tassel
        f'<path d="M {cx} 188 Q {cx + 62} 190 {cx + 80} 240" fill="none" stroke="#FFD166" stroke-width="4.6" stroke-linecap="round"/>',
        f'<circle cx="{cx + 80}" cy="240" r="7" fill="url(#goldg)" stroke="#FFF7CC" stroke-opacity=".7" stroke-width="1"/>',
        f'<path d="M {cx + 80} 247 L {cx + 75} 288 M {cx + 80} 247 L {cx + 82} 290 M {cx + 80} 247 L {cx + 89} 286" '
        f'fill="none" stroke="#FFD166" stroke-width="4.2" stroke-linecap="round"/>',
        # button
        f'<circle cx="{cx}" cy="188" r="7.5" fill="url(#goldg)" stroke="#FFF7CC" stroke-opacity=".7" stroke-width="1"/>',
    ]
    # confetti (behind card; kept clear of the card rectangle so it does not ghost through the glass)
    for x, y, rot, col, kind in [
        (1022, 90, -22, "#FF8FD0", "rect"), (1086, 62, 32, "#FFD166", "rect"), (1184, 68, 16, "#C4B5FD", "rect"),
        (1232, 132, -34, "#7CF0D0", "dot"), (1126, 500, 24, "#FFD166", "dot"), (1178, 330, -18, "#FF8FD0", "rect"),
        (1112, 456, 30, "#C4B5FD", "rect"), (1236, 236, 42, "#FF8FD0", "dot"),
    ]:
        parts.append(confetti(x, y, rot, col, kind))
    # curled ribbons (kept inside the frame)
    parts.append('<path d="M 1190 450 q 14 -26 30 -14 q 12 10 22 -8" fill="none" stroke="#FF8FD0" stroke-opacity=".9" stroke-width="5" stroke-linecap="round"/>')
    parts.append('<path d="M 678 104 q 12 -16 26 -4 q 12 10 26 -6" fill="none" stroke="#FFD166" stroke-opacity=".85" stroke-width="4.6" stroke-linecap="round"/>')
    parts.append('<path d="M 1196 86 q 8 -17 22 -10 q 8 7 17 -4" fill="none" stroke="#C4B5FD" stroke-opacity=".8" stroke-width="4.2" stroke-linecap="round"/>')
    return "".join(parts)


def lastbell_front() -> str:
    return (
        confetti(1050, 108, 26, "#FFD166", "rect")
        + confetti(1224, 390, -20, "#7CF0D0", "rect")
        + confetti(694, 494, 18, "#FF8FD0", "rect")
        + confetti(1116, 528, -30, "#C4B5FD", "rect")
        + sparkle(1014, 112, 8, "#FFE9A8", 0.9)
        + sparkle(1214, 306, 7, "#FFFFFF", 0.8)
        + sparkle(722, 160, 6, "#FFD166", 0.75)
        + confetti(742, 480, 0, "#FFD166", "dot")
        + confetti(1184, 532, 0, "#FF8FD0", "dot")
    )


# --------------------------------------------------------------------------- #
# theme table
# --------------------------------------------------------------------------- #
def w_inner(offsets: list[tuple[float, float, float, str, float]]) -> list[tuple[float, float, float, str, str]]:
    """Offsets inside the card (dx, dy from the card's top-left corner) -> absolute coords."""
    return [(CX + dx, CY + dy, radius, color, f"{op:.2f}".lstrip("0")) for dx, dy, radius, color, op in offsets]


THEMES: dict[str, dict] = {
    # ------------------------------------------------------------------ #
    "newyear": {
        "light": False,
        "bg": ("#0B1236", "#141B48", "#05070F"),
        "orbs": [
            (1170, 20, 250, "#4C6FFF", 0.42, "8s"),
            (840, 615, 230, "#FF3B6B", 0.26, "10s"),
            (30, 625, 210, "#3D1E8F", 0.55, None),
            (640, 320, 250, "#FFC857", 0.09, None),
        ],
        "sheet_op": ".028",
        "specks": ("#FFFFFF", 0.05, 7),
        "frame_fill": ("#fff", ".055"),
        "frame_stroke": "url(#gglassStroke)",
        "spec_line": ("#fff", ".34"),
        "title_grad": [("0", "#FFFFFF"), (".58", "#FFF1D6"), ("1", "#FFD36E")],
        "eyebrow_color": "#FFC857",
        "underline": ("solid", "#FFD36E"),
        "sub_color": "#D7DEF5",
        "strip_color": "#98A3C4",
        "plain_text": "#E6ECFA",
        "accent_badge": "#FFD36E",
        "dots_stroke": ("#fff", ".28"),
        "widget": {
            "card_fill": "#fff", "card_fill_op": ".10",
            "stroke": "#fff", "stroke_op": ".30", "gloss_op": ".14", "spec_op": ".55",
            "text_primary": "#F8FAFF", "text_secondary": "#C6D0E8", "text_tertiary": "#96A2C2",
            "chip_fill": "#fff", "chip_op": ".10", "chip_stroke": "#fff", "chip_stroke_op": ".22",
            "track": "#fff", "track_op": ".14",
            "accent": "#FFD36E", "bar": ("#FFD36E", "#FF8A9A"), "progress": 0.62,
            "inner_orbs": w_inner([(306, 44, 96, "#FFB84D", 0.42), (22, 314, 108, "#6D4BFF", 0.55), (284, 328, 66, "#FF5C7A", 0.30)]),
        },
        "defs": NEWYEAR_DEFS,
        "decor_back": newyear_decor,
        "decor_front": newyear_front,
        "copy": {
            "en": {
                "alt": "GlassSchool — Happy New Year! Schedule widget with winter holidays",
                "eyebrow": "DECEMBER 31 · NEW YEAR",
                "title": "Happy New Year!",
                "subtitle": ["Winter holidays are already in the widget", "Live countdown to every bell and break", "Liquid Glass · 10 palettes · your own photo"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8A9A"), ("10 palettes", False, "#FFD36E")],
                    [("Liquid Glass", False, "#7CF0D0"), ("Winter break", False, "#FF8A9A"), ("GPL-3.0", False, "#C4B5FD")],
                ],
                "strip": "GlassSchool · schedule widget · Android 16",
                "widget": {
                    "chip": "WINTER BREAK · 9 DAYS", "hero": "Winter break", "details": "9 days left · until Jan 11",
                    "count_label": "UNTIL SCHOOL", "count": "9 DAYS", "next_label": "BACK TO SCHOOL", "next": "Mon · 08:30 · Math",
                },
            },
            "ru": {
                "alt": "GlassSchool — с Новым годом! Виджет расписания с зимними каникулами",
                "eyebrow": "31 ДЕКАБРЯ · НОВЫЙ ГОД",
                "title": "С Новым годом!",
                "subtitle": ["Зимние каникулы — уже в виджете", "Живой отсчёт до звонка и каникул", "Liquid Glass · 10 палитр · свой фон"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8A9A"), ("10 палитр", False, "#FFD36E")],
                    [("Liquid Glass", False, "#7CF0D0"), ("Зимние каникулы", False, "#FF8A9A"), ("GPL-3.0", False, "#C4B5FD")],
                ],
                "strip": "GlassSchool · виджет расписания · Android 16",
                "widget": {
                    "chip": "КАНИКУЛЫ · 9 ДН.", "hero": "Зимние каникулы", "details": "осталось 9 дней · до 11 января",
                    "count_label": "ДО НАЧАЛА УЧЁБЫ", "count": "9 ДН.", "next_label": "В ШКОЛУ", "next": "Пн · 08:30 · Математика",
                },
            },
        },
    },
    # ------------------------------------------------------------------ #
    "september": {
        "light": False,
        "bg": ("#2B1508", "#1D1008", "#090604"),
        "orbs": [
            (1160, 20, 245, "#FF8A3D", 0.40, "7s"),
            (1080, 615, 225, "#10B981", 0.24, "9s"),
            (30, 625, 210, "#7A2E12", 0.55, None),
            (640, 320, 250, "#FFC857", 0.08, None),
        ],
        "sheet_op": ".028",
        "specks": ("#FFE9C4", 0.05, 13),
        "frame_fill": ("#fff", ".055"),
        "frame_stroke": "url(#gglassStroke)",
        "spec_line": ("#fff", ".34"),
        "title_grad": [("0", "#FFFFFF"), (".58", "#FFEAC8"), ("1", "#FFB35C")],
        "eyebrow_color": "#FFB35C",
        "underline": ("solid", "#FFB35C"),
        "sub_color": "#EADCCF",
        "strip_color": "#B7A594",
        "plain_text": "#F1E7DC",
        "accent_badge": "#FFB35C",
        "dots_stroke": ("#fff", ".28"),
        "widget": {
            "card_fill": "#fff", "card_fill_op": ".10",
            "stroke": "#fff", "stroke_op": ".30", "gloss_op": ".14", "spec_op": ".55",
            "text_primary": "#FFF8F0", "text_secondary": "#E2CDB9", "text_tertiary": "#B79E86",
            "chip_fill": "#fff", "chip_op": ".10", "chip_stroke": "#fff", "chip_stroke_op": ".22",
            "track": "#fff", "track_op": ".14",
            "accent": "#FFB35C", "bar": ("#FFB35C", "#6EE7A8"), "progress": 0.34,
            "inner_orbs": w_inner([(306, 44, 96, "#FF8A3D", 0.46), (24, 314, 108, "#10B981", 0.50), (286, 330, 66, "#FFC857", 0.26)]),
        },
        "defs": SEPTEMBER_DEFS,
        "decor_back": september_decor,
        "decor_front": september_front,
        "copy": {
            "en": {
                "alt": "GlassSchool — back to school! Schedule widget with the first bell",
                "eyebrow": "SEPTEMBER 1 · BACK TO SCHOOL",
                "title": "Back to school!",
                "subtitle": ["The first bell is already in your schedule", "Live countdown to the lesson and the break", "AI import from photos, reminders, own photo"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8A3D"), ("10 palettes", False, "#FFC857")],
                    [("AI photo import", False, "#6EE7A8"), ("Reminders", False, "#FFB35C"), ("GPL-3.0", False, "#FF8A9A")],
                ],
                "strip": "GlassSchool · schedule widget · Android 16",
                "widget": {
                    "time": "08:30", "chip": "TODAY · TUESDAY", "hero": "First bell", "details": "September 1 · room 204",
                    "count_label": "TO FIRST LESSON", "count": "00:42:17", "next_label": "NEXT", "next": "09:25 · Math",
                },
            },
            "ru": {
                "alt": "GlassSchool — с 1 сентября! Виджет расписания с первым звонком",
                "eyebrow": "1 СЕНТЯБРЯ · ДЕНЬ ЗНАНИЙ",
                "title": "С 1 сентября!",
                "subtitle": ["Первый звонок уже в расписании", "Живой отсчёт до урока и перемены", "AI-импорт по фото, напоминания, свой фон"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8A3D"), ("10 палитр", False, "#FFC857")],
                    [("AI-импорт фото", False, "#6EE7A8"), ("Напоминания", False, "#FFB35C"), ("GPL-3.0", False, "#FF8A9A")],
                ],
                "strip": "GlassSchool · виджет расписания · Android 16",
                "widget": {
                    "time": "08:30", "chip": "СЕГОДНЯ · ВТОРНИК", "hero": "Первый звонок", "details": "1 сентября · каб. 204",
                    "count_label": "ДО ПЕРВОГО УРОКА", "count": "00:42:17", "next_label": "ДАЛЕЕ", "next": "09:25 · Математика",
                },
            },
        },
    },
    # ------------------------------------------------------------------ #
    "summer": {
        "light": True,
        "bg": ("#F4FCFF", "#E1F5FC", "#C7EBF4"),
        "orbs": [
            (1140, 168, 190, "#FFE066", 0.55, "8s"),
            (760, 590, 220, "#5EEAD4", 0.32, "10s"),
            (600, 80, 220, "#BAE6FD", 0.55, None),
            (1260, 420, 180, "#FFFFFF", 0.6, None),
        ],
        "sheet_op": ".22",
        "specks": ("#0E7490", 0.045, 5),
        "frame_fill": ("#fff", ".30"),
        "frame_stroke": "url(#gglassStroke)",
        "spec_line": ("#fff", ".95"),
        "title_grad": [("0", "#082F49"), (".55", "#0E7490"), ("1", "#C2710C")],
        "eyebrow_color": "#0E7490",
        "underline": ("grad", "#0E7490", "#D97706"),
        "sub_color": "#3B5266",
        "strip_color": "#64798E",
        "plain_text": "#1E293B",
        "accent_badge": "#0B5E73",
        "dots_stroke": ("#0F172A", ".18"),
        "widget": {
            "card_fill": "#fff", "card_fill_op": ".70",
            "stroke": "#fff", "stroke_op": ".98", "gloss_op": ".55", "spec_op": ".95",
            "text_primary": "#0F1320", "text_secondary": "#4B556B", "text_tertiary": "#8792A8",
            "chip_fill": "#0F1320", "chip_op": ".06", "chip_stroke": "#0F1320", "chip_stroke_op": ".12",
            "track": "#0F1320", "track_op": ".10",
            "accent": "#0E7490", "bar": ("#0E7490", "#38BDF8"), "progress": 0.70,
            "inner_orbs": w_inner([(292, 36, 92, "#FFE066", 0.55), (20, 318, 100, "#5EEAD4", 0.42), (290, 334, 60, "#BAE6FD", 0.50)]),
        },
        "defs": SUMMER_DEFS,
        "decor_back": summer_decor,
        "decor_front": summer_front,
        "copy": {
            "en": {
                "alt": "GlassSchool — summer break! Schedule widget with summer holidays",
                "eyebrow": "SUMMER · HOLIDAYS",
                "title": "Summer break!",
                "subtitle": ["Every holiday day is counted in the widget", "Countdown to September 1", "Warm Frosted Glass and 10 colour palettes"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#F59E0B"), ("10 palettes", False, "#14B8A6")],
                    [("Frosted Glass", False, "#14B8A6"), ("Summer holidays", False, "#F59E0B"), ("GPL-3.0", False, "#FB7185")],
                ],
                "strip": "GlassSchool · schedule widget · Android 16",
                "widget": {
                    "chip": "SUMMER BREAK · 82 DAYS", "hero": "Summer holidays", "details": "82 days left · until Sep 1",
                    "count_label": "UNTIL SCHOOL", "count": "82 DAYS", "next_label": "BACK TO SCHOOL", "next": "Sep 1 · Tue · 08:30",
                },
            },
            "ru": {
                "alt": "GlassSchool — ура, каникулы! Виджет расписания с летними каникулами",
                "eyebrow": "ЛЕТО · КАНИКУЛЫ",
                "title": "Ура, каникулы!",
                "subtitle": ["Каждый день каникул — на виджете", "Обратный отсчёт до 1 сентября", "Тёплый Frosted Glass и 10 палитр"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#F59E0B"), ("10 палитр", False, "#14B8A6")],
                    [("Frosted Glass", False, "#14B8A6"), ("Летние каникулы", False, "#F59E0B"), ("GPL-3.0", False, "#FB7185")],
                ],
                "strip": "GlassSchool · виджет расписания · Android 16",
                "widget": {
                    "chip": "КАНИКУЛЫ · 82 ДН.", "hero": "Летние каникулы", "details": "осталось 82 дня · до 1 сентября",
                    "count_label": "ДО НАЧАЛА УЧЁБЫ", "count": "82 ДН.", "next_label": "В ШКОЛУ", "next": "1 сентября · Вт · 08:30",
                },
            },
        },
    },
    # ------------------------------------------------------------------ #
    "lastbell": {
        "light": False,
        "bg": ("#1A0F3A", "#2A1132", "#0A0714"),
        "orbs": [
            (1150, 30, 245, "#8B5CF6", 0.42, "8s"),
            (860, 615, 230, "#FF3B6B", 0.24, "10s"),
            (30, 625, 210, "#4C1D95", 0.55, None),
            (640, 320, 250, "#C4B5FD", 0.08, None),
        ],
        "sheet_op": ".028",
        "specks": ("#FFFFFF", 0.05, 19),
        "frame_fill": ("#fff", ".055"),
        "frame_stroke": "url(#gglassStroke)",
        "spec_line": ("#fff", ".34"),
        "title_grad": [("0", "#FFFFFF"), (".58", "#F3E8FF"), ("1", "#C49BFF")],
        "eyebrow_color": "#C4B5FD",
        "underline": ("solid", "#C4B5FD"),
        "sub_color": "#D9D2F0",
        "strip_color": "#9C94BB",
        "plain_text": "#ECE7FA",
        "accent_badge": "#C4B5FD",
        "dots_stroke": ("#fff", ".28"),
        "widget": {
            "card_fill": "#fff", "card_fill_op": ".10",
            "stroke": "#fff", "stroke_op": ".30", "gloss_op": ".14", "spec_op": ".55",
            "text_primary": "#F8F6FF", "text_secondary": "#CEC6E8", "text_tertiary": "#9E95BE",
            "chip_fill": "#fff", "chip_op": ".10", "chip_stroke": "#fff", "chip_stroke_op": ".22",
            "track": "#fff", "track_op": ".14",
            "accent": "#C4B5FD", "bar": ("#C4B5FD", "#FF8FD0"), "progress": 0.86,
            "inner_orbs": w_inner([(306, 44, 96, "#A855F7", 0.50), (22, 314, 108, "#FF3B6B", 0.40), (288, 328, 66, "#FFD166", 0.22)]),
        },
        "defs": LASTBELL_DEFS,
        "decor_back": lastbell_decor,
        "decor_front": lastbell_front,
        "copy": {
            "en": {
                "alt": "GlassSchool — last bell! Schedule widget counting down to summer",
                "eyebrow": "MAY · THE LAST BELL",
                "title": "Last bell!",
                "subtitle": ["A year of lessons is done — summer ahead", "Countdown to holidays and the new school year", "Your schedule stays until September"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8FD0"), ("10 palettes", False, "#FFD166")],
                    [("Liquid Glass", False, "#C4B5FD"), ("Holidays", False, "#FF8FD0"), ("GPL-3.0", False, "#FFD166")],
                ],
                "strip": "GlassSchool · schedule widget · Android 16",
                "widget": {
                    "chip": "THE LAST BELL", "hero": "Summer!", "details": "holidays · until Sep 1",
                    "count_label": "UNTIL THE NEW SCHOOL YEAR", "count": "98 DAYS", "next_label": "BACK TO SCHOOL", "next": "Sep 1 · Tue · 08:30",
                },
            },
            "ru": {
                "alt": "GlassSchool — последний звонок! Виджет расписания и отсчёт до лета",
                "eyebrow": "МАЙ · ПОСЛЕДНИЙ ЗВОНОК",
                "title": "Последний звонок",
                "subtitle": ["Год уроков позади — впереди лето", "Отсчёт до каникул и нового учебного года", "Расписание останется до сентября"],
                "badges": [
                    [(f"v{VERSION}", True, None), ("Android 16", False, "#FF8FD0"), ("10 палитр", False, "#FFD166")],
                    [("Liquid Glass", False, "#C4B5FD"), ("Каникулы", False, "#FF8FD0"), ("GPL-3.0", False, "#FFD166")],
                ],
                "strip": "GlassSchool · виджет расписания · Android 16",
                "widget": {
                    "chip": "ПОСЛЕДНИЙ ЗВОНОК", "hero": "Лето!", "details": "каникулы · до 1 сентября",
                    "count_label": "ДО НОВОГО УЧЕБНОГО ГОДА", "count": "98 ДН.", "next_label": "В ШКОЛУ", "next": "1 сентября · Вт · 08:30",
                },
            },
        },
    },
}

ORDER = ["newyear", "september", "summer", "lastbell"]


# --------------------------------------------------------------------------- #
# banner renderer
# --------------------------------------------------------------------------- #
def render(theme_id: str, lang: str) -> str:
    th = THEMES[theme_id]
    t = th["copy"][lang]
    light = th["light"]
    left = 62.0
    wv = th["widget"]

    off = "." if not light else ".."

    defs: list[str] = []
    # backdrop, title, widget bar, underline
    defs.append(
        '<linearGradient id="tbg" x1="0" y1="0" x2="1" y2="1">'
        f'<stop offset="0" stop-color="{th["bg"][0]}"/><stop offset=".5" stop-color="{th["bg"][1]}"/>'
        f'<stop offset="1" stop-color="{th["bg"][2]}"/></linearGradient>'
    )
    defs.append(
        '<linearGradient id="htitle" gradientUnits="userSpaceOnUse" x1="60" y1="96" x2="620" y2="190">'
        + "".join(f'<stop offset="{o_}" stop-color="{c}"/>' for o_, c in th["title_grad"])
        + "</linearGradient>"
    )
    defs.append(
        '<linearGradient id="wbar" x1="0" y1="0" x2="1" y2="0">'
        f'<stop offset="0" stop-color="{wv["bar"][0]}"/><stop offset="1" stop-color="{wv["bar"][1]}"/></linearGradient>'
    )
    underline = th["underline"]
    if underline[0] == "grad":
        defs.append(
            '<linearGradient id="uline" x1="0" y1="0" x2="1" y2="0">'
            f'<stop offset="0" stop-color="{underline[1]}"/><stop offset="1" stop-color="{underline[2]}"/></linearGradient>'
        )
    defs.append('<linearGradient id="ggloss" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity="1"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></linearGradient>')
    if light:
        defs.append('<linearGradient id="gglassStroke" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity="1"/><stop offset=".32" stop-color="#fff" stop-opacity=".55"/><stop offset="1" stop-color="#fff" stop-opacity=".85"/></linearGradient>')
    else:
        defs.append('<linearGradient id="gglassStroke" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".55"/><stop offset=".32" stop-color="#fff" stop-opacity=".10"/><stop offset="1" stop-color="#fff" stop-opacity=".22"/></linearGradient>')
    defs.append('<filter id="hblur" x="-60%" y="-60%" width="220%" height="220%"><feGaussianBlur stdDeviation="78"/></filter>')
    defs.append('<filter id="hblur2" x="-80%" y="-80%" width="260%" height="260%"><feGaussianBlur stdDeviation="30"/></filter>')
    defs.append(
        '<filter id="hdrop" x="-25%" y="-25%" width="150%" height="165%">'
        '<feGaussianBlur in="SourceAlpha" stdDeviation="9" result="b"/><feOffset in="b" dx="0" dy="10" result="o"/>'
        '<feFlood flood-color="#05030A" flood-opacity=".5" result="c"/><feComposite in="c" in2="o" operator="in" result="s"/>'
        '<feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge></filter>'
    )
    defs.append(
        '<filter id="hdropl" x="-25%" y="-25%" width="150%" height="170%">'
        '<feGaussianBlur in="SourceAlpha" stdDeviation="12" result="b"/><feOffset in="b" dx="0" dy="12" result="o"/>'
        '<feFlood flood-color="#1E5A78" flood-opacity=".22" result="c"/><feComposite in="c" in2="o" operator="in" result="s"/>'
        '<feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge></filter>'
    )
    defs.append(
        '<filter id="tshadow" x="-20%" y="-30%" width="140%" height="180%">'
        '<feGaussianBlur in="SourceAlpha" stdDeviation="7" result="b"/><feOffset in="b" dx="0" dy="6" result="o"/>'
        f'<feFlood flood-color="{"#0B2A3A" if light else "#05030A"}" flood-opacity="{".20" if light else ".5"}" result="c"/>'
        '<feComposite in="c" in2="o" operator="in" result="s"/>'
        '<feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge></filter>'
    )
    defs.append(f'<clipPath id="hround"><rect x="0" y="0" width="{WIDTH}" height="{HEIGHT}" rx="28"/></clipPath>')
    defs.append(th["defs"])

    # ---- backdrop
    orbs_svg = []
    for cx_, cy_, r_, color, op, dur in th["orbs"]:
        anim = ""
        if dur:
            hi = min(1.0, op * 1.28)
            anim = (
                f'<animate attributeName="opacity" values="{op:g};{hi:g};{op:g}" dur="{dur}" '
                f'begin="{0.9 if "10s" == dur else 0}s" repeatCount="indefinite"/>'
            )
        orbs_svg.append(f'<circle cx="{cx_}" cy="{cy_}" r="{r_}" fill="{color}" opacity="{op:g}" filter="url(#hblur)">{anim}</circle>')

    speck_color, speck_op, speck_seed = th["specks"]

    # ---- left column
    eyebrow_size = fit_size(t["eyebrow"], 19, 600, FONT_MONO, 12.5)
    title_size = fit_size(t["title"], 86, 612, FONT_BOLD, 52)
    sub_sizes = [fit_size(line, 26, 590, FONT_REGULAR, 17) for line in t["subtitle"]]

    eyebrow = (
        f'<text x="{left}" y="72" font-family="{MONO}" font-size="{eyebrow_size:.1f}" font-weight="600" '
        f'letter-spacing="2" fill="{th["eyebrow_color"]}">{esc(t["eyebrow"])}</text>'
    )
    title = (
        f'<text x="{left - 4}" y="182" font-family="{SANS}" font-size="{title_size:.1f}" font-weight="600" '
        f'letter-spacing="-2.6" fill="url(#htitle)">{esc(t["title"])}</text>'
    )
    subtitle = "".join(
        f'<text x="{left}" y="{244 + index * 40}" font-family="{SANS}" font-size="{size:.1f}" '
        f'fill="{th["sub_color"]}" fill-opacity=".88">{esc(line)}</text>'
        for index, (line, size) in enumerate(zip(t["subtitle"], sub_sizes))
    )
    underline_svg = (
        f'<rect x="{left}" y="200" width="92" height="4" rx="2" fill="{underline[1]}" opacity=".9"/>'
        if underline[0] == "solid"
        else f'<rect x="{left}" y="200" width="92" height="4" rx="2" fill="url(#uline)"/>'
    )

    badges_svg: list[str] = []
    badge_edges: list[float] = []
    for row_y, row in ((366, t["badges"][0]), (418, t["badges"][1])):
        bx = left
        for label, accent, dot in row:
            frag, bw = badge(bx, row_y, label, accent, dot, light, th["accent_badge"], th["plain_text"])
            badges_svg.append(frag)
            bx += bw + 9
        badge_edges.append(bx - 9)

    dots = palette_dots(left, 518, th["dots_stroke"][0], th["dots_stroke"][1])
    strip_size = fit_size(t["strip"], 15, 560, FONT_REGULAR, 11)
    strip = (
        f'<text x="{left}" y="558" font-family="{SANS}" font-size="{strip_size:.1f}" font-weight="500" '
        f'fill="{th["strip_color"]}">{esc(t["strip"])}</text>'
    )

    body = (
        f'<rect width="{WIDTH}" height="{HEIGHT}" rx="28" fill="url(#tbg)"/>\n'
        '<g clip-path="url(#hround)">\n'
        + "\n".join(orbs_svg)
        + f'\n<path d="M0 0 L1280 0 L1280 240 L0 420 Z" fill="#fff" opacity="{th["sheet_op"]}"/>\n'
        + specks(speck_color, speck_op, speck_seed)
        + "\n"
        + th["decor_back"]()
        + "\n"
        + widget_card(wv, t["widget"], light)
        + "\n"
        + th["decor_front"]()
        + "\n</g>\n"
        f'<rect x="16" y="16" width="{WIDTH - 32}" height="{HEIGHT - 32}" rx="22" fill="{th["frame_fill"][0]}" '
        f'fill-opacity="{th["frame_fill"][1]}" stroke="{th["frame_stroke"]}" stroke-width="1.3"/>\n'
        f'<line x1="56" y1="17.5" x2="560" y2="17.5" stroke="#fff" stroke-opacity="{th["spec_line"][1]}" stroke-width="1.4" stroke-linecap="round"/>\n'
        + eyebrow
        + '\n<g filter="url(#tshadow)">\n'
        + title
        + "\n</g>\n"
        + underline_svg
        + "\n"
        + subtitle
        + "\n"
        + "".join(badges_svg)
        + "\n"
        + dots
        + "\n"
        + strip
        + "\n"
    )

    svg = (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}" '
        f'fill="none" role="img" aria-label="{esc(t["alt"])}">\n'
        "<defs>\n" + "\n".join(defs) + "\n</defs>\n" + body + "</svg>\n"
    )
    render.stats = {
        "title": (title_size, text_width(t["title"], title_size, FONT_BOLD)),
        "eyebrow": (eyebrow_size, text_width(t["eyebrow"], eyebrow_size, FONT_MONO)),
        "subs": [text_width(line, size, FONT_REGULAR) for line, size in zip(t["subtitle"], sub_sizes)],
        "badges": badge_edges,
    }
    return svg


# --------------------------------------------------------------------------- #
# index
# --------------------------------------------------------------------------- #
INDEX = """# Тематические баннеры GlassSchool

Сезонные баннеры для документации (1280×600, SVG): продолжение фирменного
стиля `assets/hero-*.svg`, но по одному сюжету на каждый сезон учебного года.
Лежат отдельно от `assets/`, чтобы не засорять основные асеты README, и
никогда не попадают в APK или в ассеты GitHub Release.

| Файл | Тема | Стиль |
| --- | --- | --- |
| `newyear-en.svg` · `newyear-ru.svg` | Новый год и зимние каникулы | Liquid Glass, полночь + золото |
| `september-en.svg` · `september-ru.svg` | 1 сентября, первый звонок | Liquid Glass, янтарь + изумруд |
| `summer-en.svg` · `summer-ru.svg` | Летние каникулы | Frosted Glass, аква + солнце |
| `lastbell-en.svg` · `lastbell-ru.svg` | Последний звонок | Liquid Glass, фиолетовый + золото |

Генератор (без ручной правки SVG):

```bash
python3 tools/generate_thematic_banners.py
```

Чтобы поставить сезонный баннер в README или в тело релиза, достаточно
подставить его относительный путь `docs/banners/<имя>.svg` (в README) или
абсолютный raw-URL (в релизе).
"""


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    for theme_id in ORDER:
        for lang in ("en", "ru"):
            svg = render(theme_id, lang)
            path = OUT / f"{theme_id}-{lang}.svg"
            path.write_text(svg, encoding="utf-8")
            st = render.stats
            print(
                f"{path.relative_to(ROOT)}: {len(svg)} bytes | title {st['title'][0]:.1f}px/{st['title'][1]:.0f}w | "
                f"eyebrow {st['eyebrow'][0]:.1f}px/{st['eyebrow'][1]:.0f}w | subs {[round(w) for w in st['subs']]} | "
                f"badges end {[round(w) for w in st['badges']]}"
            )
            assert st["title"][1] <= 660, f"title too wide in {path.name}"
            assert max(st["badges"]) <= 672, f"badges collide with the right column in {path.name}"
    (OUT / "README.md").write_text(INDEX, encoding="utf-8")
    print("docs/banners/README.md written")


if __name__ == "__main__":
    main()
