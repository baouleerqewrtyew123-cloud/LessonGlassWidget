#!/usr/bin/env python3
"""Generates the README / release banners for GlassSchool (EN + RU).

Outputs into assets/ (documentation artwork only, never shipped in the APK):
    hero-en.svg, hero-ru.svg        — 1280x600 hero: GlassSchool + three widget styles
    features-en.svg, features-ru.svg — 1280x600 feature grid (6 glass cards)
    showcase-en.svg, showcase-ru.svg — 1280x600 the 4x2 widget in three styles
    divider.svg                     — 1280x28 accent divider

The visuals follow the GlassSchool 2.x design language (GlassAlarm 2.4 tokens):
dark Liquid Glass backdrop with luminous colour orbs, hairline glass cards,
milky Frosted Glass panels and real widget states (including the custom
countdown chip and the vacation chip).

Requires Pillow for text-width measurements. Run from the repository root:
    python3 tools/generate_banners.py
"""
from __future__ import annotations

import html
import math
from pathlib import Path

from PIL import ImageFont

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_REGULAR = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"

VERSION = "2.0.0"
WIDTH, HEIGHT = 1280, 600

SANS = "'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif"
MONO = "ui-monospace, 'JetBrains Mono', 'SF Mono', Consolas, monospace"

# accent / secondary for each of the 10 palettes in AppTheme (ui/theme/Theme.kt).
PALETTES = [
    ("#DCE8FF", "#8EA9DB"),  # Glass Dark
    ("#FF5C7A", "#FFA07E"),  # Crimson Glass (default)
    ("#66B8FF", "#8FD0FF"),  # Blue Glass
    ("#C49BFF", "#E0B8FF"),  # Violet Glass
    ("#6EF0AE", "#A7F3D0"),  # Emerald Glass
    ("#FFAE6B", "#FFC89A"),  # Orange Glass
    ("#FFE066", "#FFF0A8"),  # Solar Glass
    ("#5EEAD4", "#99F6E4"),  # Teal Glass
    ("#FF8FD0", "#FFB8DF"),  # Rose Glass
    ("#F2F2F2", "#A8A8A8"),  # Minimal
]


# --------------------------------------------------------------------------- #
# text helpers
# --------------------------------------------------------------------------- #
def esc(text: str) -> str:
    return html.escape(text, quote=False)


def text_width(text: str, size: float, font_path: str = FONT_BOLD) -> float:
    return ImageFont.truetype(font_path, max(1, int(round(size * 4)))).getlength(text) / 4.0


def fit_size(text: str, size: float, max_width: float, font_path: str = FONT_BOLD, min_size: float = 10) -> float:
    while text_width(text, size, font_path) > max_width and size > min_size:
        size -= 0.5
    return size


def wrap_lines(text: str, size: float, max_width: float, font_path: str = FONT_REGULAR, max_lines: int = 2) -> list[str]:
    words = text.split()
    lines: list[str] = []
    current = ""
    for word in words:
        trial = f"{current} {word}".strip()
        if not current or text_width(trial, size, font_path) <= max_width:
            current = trial
        else:
            lines.append(current)
            current = word
    if current:
        lines.append(current)
    if len(lines) > max_lines:
        lines = lines[:max_lines]
        last = lines[-1]
        while last and text_width(f"{last}…", size, font_path) > max_width:
            last = last[:-1].rstrip()
        lines[-1] = f"{last}…"
    return lines


# --------------------------------------------------------------------------- #
# copy
# --------------------------------------------------------------------------- #
HERO_TEXTS = {
    "en": {
        "alt": "GlassSchool — Android 16 schedule widget in Default, Liquid Glass and Frosted Glass styles",
        "eyebrow": "ANDROID 16 · SCHEDULE WIDGET · AI IMPORT",
        "subtitle": [
            "Three styles · 10 palettes · live countdown",
            "Lessons, bells, holidays and your own countdown",
            "AI schedule import straight from photos",
        ],
        "badges1": [(f"v{VERSION}", True, None), ("Android 16", False, "#FF5C7A"), ("10 palettes", False, "#FFA07E")],
        "badges2": [("3 styles", False, "#FF5C7A"), ("Custom countdown", False, "#FFA07E"), ("GPL-3.0", False, "#f5c2e7")],
        "strip": "No accounts · no ads · everything stays on your device",
        "segments": ["Default", "Liquid Glass", "Frosted Glass"],
        "caption": "WIDGET THEME: 10 PALETTES · CLEAR · YOUR OWN PHOTO",
        "cards": {
            "default": {
                "day": "TODAY · TUESDAY", "hero": "Physics", "details": "10:15–11:00 · room 305",
                "count_label": "TO THE BELL", "count": "00:42", "next_label": "NEXT",
                "next1": "11:15 · Chemistry", "next2": "room 210",
            },
            "frosted": {
                "day": "TOMORROW · WED", "hero": "History", "details": "09:25–10:10 · room 112",
                "chip": "TO HOLIDAYS · 5 DAYS",
                "count_label": "TO BREAK", "count": "18:05", "next_label": "NEXT",
                "next1": "10:25 · Geometry", "next2": "room 204",
            },
            "liquid": {
                "day": "TODAY · MONDAY", "hero": "Math", "details": "08:30–09:15 · room 204 · Ivanova",
                "chip": "B-DAY · 12 DAYS",
                "count_label": "TO BREAK", "count": "12:48", "next_label": "NEXT",
                "next1": "10:15 · Physics", "next2": "room 305",
            },
        },
    },
    "ru": {
        "alt": "GlassSchool — виджет расписания для Android 16 в стилях Default, Liquid Glass и Frosted Glass",
        "eyebrow": "ANDROID 16 · ВИДЖЕТ РАСПИСАНИЯ · AI-ИМПОРТ",
        "subtitle": [
            "Три стиля · 10 палитр · живой отсчёт",
            "Уроки, звонки, каникулы и свой отсчёт",
            "AI-импорт расписания по фото",
        ],
        "badges1": [(f"v{VERSION}", True, None), ("Android 16", False, "#FF5C7A"), ("10 палитр", False, "#FFA07E")],
        "badges2": [("3 стиля", False, "#FF5C7A"), ("Свой отсчёт", False, "#FFA07E"), ("GPL-3.0", False, "#f5c2e7")],
        "strip": "Без аккаунтов · без рекламы · всё остаётся на устройстве",
        "segments": ["Обычный", "Liquid Glass", "Frosted Glass"],
        "caption": "ТЕМА ВИДЖЕТА: 10 ПАЛИТР · «ПРОЗРАЧНЫЙ» · «СВОЁ ФОТО»",
        "cards": {
            "default": {
                "day": "СЕГОДНЯ · ВТОРНИК", "hero": "Физика", "details": "10:15–11:00 · каб. 305",
                "count_label": "ДО ЗВОНКА", "count": "00:42", "next_label": "ДАЛЕЕ",
                "next1": "11:15 · Химия", "next2": "каб. 210",
            },
            "frosted": {
                "day": "ЗАВТРА · СРЕДА", "hero": "История", "details": "09:25–10:10 · каб. 112",
                "chip": "ДО КАНИКУЛ · 5 ДН.",
                "count_label": "ДО ПЕРЕМЕНЫ", "count": "18:05", "next_label": "ДАЛЕЕ",
                "next1": "10:25 · Геометрия", "next2": "каб. 204",
            },
            "liquid": {
                "day": "СЕГОДНЯ · ПОНЕДЕЛЬНИК", "hero": "Математика", "details": "08:30–09:15 · каб. 204 · Иванова",
                "chip": "ДР · 12 ДН.",
                "count_label": "ДО ПЕРЕМЕНЫ", "count": "12:48", "next_label": "ДАЛЕЕ",
                "next1": "10:15 · Физика", "next2": "каб. 305",
            },
        },
    },
}

FEATURES_TEXTS = {
    "en": {
        "alt": "GlassSchool features — widget, three glass styles, AI photo import, holidays, reminders and custom countdown",
        "eyebrow": "FEATURES · GLASSSCHOOL",
        "heading": "Everything for school in one glass widget",
        "footer_left": "Kotlin 2.1.21 · Jetpack Compose · Android 8.0+ · GPL-3.0",
        "cards": [
            ("4×2 widget with live countdown", "The day, the next lesson and a live countdown to the bell or end of school.", "widget"),
            ("Three styles · 10 palettes", "Default, Liquid Glass and Frosted Glass, 10 palettes and adjustable glass depth.", "layers"),
            ("AI import from photos", "Up to 7 photos: Gemini, OpenAI, OpenRouter or your own server; key in Keystore.", "photo"),
            ("Holidays & custom countdown", "Holidays countdown, day offs with your own text, a custom countdown to any date in the widget corner.", "calendar"),
            ("Reminders & bell alarms", "A reminder before the first lesson, exact bell alarms and automatic widget refresh.", "bell"),
            ("Photo, font & clock", "Your photo or a clear widget, .ttf/.otf font import, 80–140% text and a 12/24-hour clock.", "text"),
        ],
    },
    "ru": {
        "alt": "Возможности GlassSchool — виджет, три стеклянных стиля, AI-импорт по фото, каникулы, напоминания и свой отсчёт",
        "eyebrow": "ВОЗМОЖНОСТИ · GLASSSCHOOL",
        "heading": "Всё для школы — в одном стекле",
        "footer_left": "Kotlin 2.1.21 · Jetpack Compose · Android 8.0+ · GPL-3.0",
        "cards": [
            ("Виджет 4×2 и живой отсчёт", "Текущий или следующий урок, день и живой отсчёт до звонка или конца уроков.", "widget"),
            ("Три стиля · 10 палитр", "Обычный, Liquid Glass и Frosted Glass, 10 палитр и регулируемая плотность стекла.", "layers"),
            ("AI-импорт по фото", "До 7 снимков: Gemini, OpenAI, OpenRouter или свой сервер; ключ в Keystore.", "photo"),
            ("Каникулы и свой отсчёт", "Отсчёт до каникул, выходные со своим текстом и свой отсчёт до любой даты на виджете.", "calendar"),
            ("Напоминания и будильники", "Уведомление до первого урока, точные будильники и автообновление виджета.", "bell"),
            ("Фон, шрифт и формат", "Своё фото или прозрачный виджет, импорт .ttf/.otf, текст 80–140% и 12/24 часа.", "text"),
        ],
    },
}

SHOWCASE_TEXTS = {
    "en": {
        "alt": "GlassSchool 4×2 widget in Default, Liquid Glass and Frosted Glass styles",
        "eyebrow": "THE 4×2 WIDGET · THREE STYLES",
        "heading": "One widget, three characters",
        "sub": "Switch in Настройки → Стиль и стекло; the palette recolours the widget too.",
        "footer": "10 palettes · background: Theme / Clear / Own photo · text 80–140% · 12/24-hour clock",
        "labels": [
            ("Default", "solid dark surface"),
            ("Liquid Glass", "translucent glass over colour orbs"),
            ("Frosted Glass", "milky glass over a soft pastel"),
        ],
        "cards": {
            "default": {
                "day": "TODAY · MONDAY", "hero": "Math", "details": "08:30–09:15 · room 204 · Ivanova",
                "chip": "TO HOLIDAYS · 5 DAYS", "btn_fill": "#fff", "btn_fill_op": ".07", "btn_stroke": "#fff", "btn_stroke_op": ".12",
                "count_label": "TO BREAK", "count": "12:48", "next_label": "NEXT",
                "next1": "10:15 · Physics", "next2": "room 305",
            },
            "liquid": {
                "day": "TODAY · TUESDAY", "hero": "Physics", "details": "10:15–11:00 · room 305",
                "chip": "B-DAY · 12 DAYS", "btn_fill": "#fff", "btn_fill_op": ".10", "btn_stroke": "#fff", "btn_stroke_op": ".22",
                "count_label": "TO THE BELL", "count": "00:42", "next_label": "NEXT",
                "next1": "11:15 · Chemistry", "next2": "room 210",
            },
            "frosted": {
                "day": "TODAY · WEDNESDAY", "hero": "History", "details": "09:25–10:10 · room 112",
                "chip": "EXAMS · 45 DAYS", "btn_fill": "#0F1320", "btn_fill_op": ".06", "btn_stroke": "#0F1320", "btn_stroke_op": ".12",
                "count_label": "TO BREAK", "count": "18:05", "next_label": "NEXT",
                "next1": "10:25 · Geometry", "next2": "room 204",
            },
        },
    },
    "ru": {
        "alt": "Виджет GlassSchool 4×2 в стилях Обычный, Liquid Glass и Frosted Glass",
        "eyebrow": "ВИДЖЕТ 4×2 · ТРИ СТИЛЯ",
        "heading": "Один виджет — три характера",
        "sub": "Переключается в Настройки → Стиль и стекло; палитра окрашивает и виджет.",
        "footer": "10 палитр · фон: Тема / Прозрачный / Своё фото · текст 80–140% · 12/24 часа",
        "labels": [
            ("Обычный", "плотная тёмная поверхность"),
            ("Liquid Glass", "стекло над цветными сферами"),
            ("Frosted Glass", "молочное стекло на пастели"),
        ],
        "cards": {
            "default": {
                "day": "СЕГОДНЯ · ПОНЕДЕЛЬНИК", "hero": "Математика", "details": "08:30–09:15 · каб. 204 · Иванова",
                "chip": "ДО КАНИКУЛ · 5 ДН.", "btn_fill": "#fff", "btn_fill_op": ".07", "btn_stroke": "#fff", "btn_stroke_op": ".12",
                "count_label": "ДО ПЕРЕМЕНЫ", "count": "12:48", "next_label": "ДАЛЕЕ",
                "next1": "10:15 · Физика", "next2": "каб. 305",
            },
            "liquid": {
                "day": "СЕГОДНЯ · ВТОРНИК", "hero": "Физика", "details": "10:15–11:00 · каб. 305",
                "chip": "ДР · 12 ДН.", "btn_fill": "#fff", "btn_fill_op": ".10", "btn_stroke": "#fff", "btn_stroke_op": ".22",
                "count_label": "ДО ЗВОНКА", "count": "00:42", "next_label": "ДАЛЕЕ",
                "next1": "11:15 · Химия", "next2": "каб. 210",
            },
            "frosted": {
                "day": "СЕГОДНЯ · СРЕДА", "hero": "История", "details": "09:25–10:10 · каб. 112",
                "chip": "ВЫПУСКНОЙ · 45 ДН.", "btn_fill": "#0F1320", "btn_fill_op": ".06", "btn_stroke": "#0F1320", "btn_stroke_op": ".12",
                "count_label": "ДО ПЕРЕМЕНЫ", "count": "18:05", "next_label": "ДАЛЕЕ",
                "next1": "10:25 · Геометрия", "next2": "каб. 204",
            },
        },
    },
}


# --------------------------------------------------------------------------- #
# primitives
# --------------------------------------------------------------------------- #
def badge(x: float, y: float, label: str, accent: bool, dot: str | None, size: float = 21,
          pad: int = 15, height: int = 42) -> tuple[str, float]:
    width = text_width(label, size, FONT_BOLD) + pad * 2
    fill, stroke, text_fill = "#fff", "#fff", "#E6ECFA"
    fill_op, stroke_op, weight = ".055", ".14", "600"
    text_x = x + pad
    if accent:
        fill, stroke, text_fill = "#FF8A9A", "#FF8A9A", "#FF8A9A"
        fill_op, stroke_op, weight = ".14", ".55", "700"
    parts = [
        f'<rect x="{x:.1f}" y="{y:.1f}" width="{width:.1f}" height="{height}" rx="{height / 2:.1f}" '
        f'fill="{fill}" fill-opacity="{fill_op}" stroke="{stroke}" stroke-opacity="{stroke_op}" stroke-width="1.2"/>'
    ]
    if dot:
        parts.append(f'<circle cx="{x + pad + 5:.1f}" cy="{y + height / 2:.1f}" r="4.4" fill="{dot}"/>')
        text_x += 16
    baseline = y + height / 2 + size * 0.34
    parts.append(
        f'<text x="{text_x:.1f}" y="{baseline:.1f}" font-family="{SANS}" font-size="{size}" '
        f'font-weight="{weight}" fill="{text_fill}">{esc(label)}</text>'
    )
    return "".join(parts), width


def palette_dots(x0: float, cy: float, r: float = 12.5, step: float = 34) -> str:
    parts: list[str] = []
    for index, (first, second) in enumerate(PALETTES):
        cx = x0 + r + index * step
        gradient_id = f"pal{index}"
        parts.append(
            f'<defs><linearGradient id="{gradient_id}" x1="0" y1="0" x2="1" y2="1">'
            f'<stop offset="0" stop-color="{first}"/><stop offset="1" stop-color="{second}"/></linearGradient></defs>'
        )
        parts.append(
            f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r}" fill="url(#{gradient_id})" stroke="#fff" stroke-opacity=".28" stroke-width="1.2"/>'
        )
    return "".join(parts)


def chip(x: float, y: float, label: str, size: float, height: float, fill: str, fill_op: str,
         stroke: str, stroke_op: str, text_fill: str, text_op: str = "1", mono: bool = False,
         weight: str = "600", tracking: str = ".4") -> tuple[str, float]:
    family = MONO if mono else SANS
    font_path = FONT_MONO if mono else FONT_BOLD
    pad = height * 0.44
    width = text_width(label, size, font_path) + pad * 2
    baseline = y + height / 2 + size * 0.35
    parts = [
        f'<rect x="{x:.1f}" y="{y:.1f}" width="{width:.1f}" height="{height:.1f}" rx="{height / 2:.1f}" '
        f'fill="{fill}" fill-opacity="{fill_op}" stroke="{stroke}" stroke-opacity="{stroke_op}" stroke-width=".9"/>',
        f'<text x="{x + pad:.1f}" y="{baseline:.1f}" font-family="{family}" font-size="{size:.1f}" '
        f'font-weight="{weight}" letter-spacing="{tracking}" fill="{text_fill}" fill-opacity="{text_op}">{esc(label)}</text>',
    ]
    return "".join(parts), width


def chip_width(label: str, size: float, height: float, mono: bool = False) -> float:
    font_path = FONT_MONO if mono else FONT_BOLD
    return text_width(label, size, font_path) + height * 0.44 * 2


def refresh_button(cx: float, cy: float, r: float, fill: str, fill_op: str, stroke: str, stroke_op: str,
                   icon_fill: str, icon_op: str) -> str:
    k = r / 10.0
    return (
        f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r:.1f}" fill="{fill}" fill-opacity="{fill_op}" '
        f'stroke="{stroke}" stroke-opacity="{stroke_op}" stroke-width=".9"/>'
        f'<path d="M{cx + 2.6 * k:.1f} {cy - 4.6 * k:.1f} A {5.6 * k:.1f} {5.6 * k:.1f} 0 1 1 {cx - 3.2 * k:.1f} {cy + 1.6 * k:.1f}" '
        f'fill="none" stroke="{icon_fill}" stroke-opacity="{icon_op}" stroke-width="{1.7 * k:.1f}" stroke-linecap="round"/>'
    )


def snowflake(cx: float, cy: float, r: float, color: str, opacity: float, width: float = 1.3) -> str:
    parts = [
        f'<g transform="translate({cx:.1f} {cy:.1f})" stroke="{color}" stroke-opacity="{opacity}" '
        f'stroke-width="{width}" stroke-linecap="round" fill="none">'
    ]
    for i in range(6):
        parts.append(f'<g transform="rotate({i * 60})">')
        parts.append(f'<line x1="0" y1="0" x2="0" y2="{-r:.1f}"/>')
        dl = r * 0.24
        parts.append(f'<path d="M0 {-r * 0.55:.1f} l{dl:.1f} {-dl:.1f} M0 {-r * 0.55:.1f} l{-dl:.1f} {-dl:.1f}"/>')
        parts.append("</g>")
    parts.append("</g>")
    return "".join(parts)


# --------------------------------------------------------------------------- #
# widget renderer (looks like the real 4x2 RemoteViews layout)
# --------------------------------------------------------------------------- #
WIDGET_VARIANTS = {
    "default": {
        "fill": "url(#wdef)", "fill_op": "1",
        "stroke": "#FF7A8F", "stroke_op": ".30", "gloss_op": ".07", "spec_op": ".22",
        "tp": "#FFFFFF", "ts": "#D9C7CC", "tt": "#B49EA4", "accent": "#FF7A8F",
        "track_op": ".14", "orbs": [],
    },
    "liquid": {
        "fill": "#fff", "fill_op": ".10",
        "stroke": "#fff", "stroke_op": ".32", "gloss_op": ".16", "spec_op": ".55",
        "tp": "#F8FAFF", "ts": "#C6D0E8", "tt": "#9AA6C4", "accent": "#FF90A2",
        "track_op": ".14",
        "orbs": [(0.88, 0.10, 0.34, "#FF3B6B", ".48"), (0.06, 0.96, 0.36, "#FF8A5C", ".30"), (0.56, 1.02, 0.30, "#7C3AED", ".34")],
    },
    "frosted": {
        "fill": "#fff", "fill_op": ".80",
        "stroke": "#fff", "stroke_op": ".98", "gloss_op": ".55", "spec_op": ".95",
        "tp": "#0F1320", "ts": "#4B556B", "tt": "#8792A8", "accent": "#E11D48",
        "track_op": ".10",
        "orbs": [(0.86, 0.12, 0.34, "#BFD3FF", ".70"), (0.08, 1.00, 0.32, "#FFD1DC", ".65"), (0.55, -0.05, 0.26, "#E9D5FF", ".40")],
    },
}


def widget(x: float, y: float, w: float, h: float, variant: str, d: dict, uid: str,
           rotate: float = 0.0) -> str:
    v = WIDGET_VARIANTS[variant]
    clip = f"wclip_{uid}"
    rx = 0.125 * h
    shadow = "fshadow" if variant == "frosted" else "dshadow"
    k = h / 202.0

    parts = [f'<clipPath id="{clip}"><rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="{rx:.1f}"/></clipPath>']
    parts.append(
        f'<g filter="url(#{shadow})"><rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="{rx:.1f}" '
        f'fill="{v["fill"]}" fill-opacity="{v["fill_op"]}" stroke="{v["stroke"]}" stroke-opacity="{v["stroke_op"]}" stroke-width="{1.3 * k:.2f}"/></g>'
    )
    parts.append(f'<g clip-path="url(#{clip})">')
    if variant == "frosted":
        parts.append(
            f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" fill="url(#frograd)" fill-opacity=".55"/>'
        )
    for fx, fy, fr, color, op in v["orbs"]:
        parts.append(
            f'<circle cx="{x + fx * w:.0f}" cy="{y + fy * h:.0f}" r="{fr * w:.0f}" fill="{color}" opacity="{op}" filter="url(#wblur)"/>'
        )
    parts.append(f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h * 0.5:.1f}" fill="url(#ggloss)" opacity="{v["gloss_op"]}"/>')
    parts.append("</g>")
    spec_w = 1.2 * k
    parts.append(
        f'<line x1="{x + rx * 1.15:.1f}" y1="{y + 1.5 * k:.1f}" x2="{x + w - rx * 1.15:.1f}" y2="{y + 1.5 * k:.1f}" '
        f'stroke="#fff" stroke-opacity="{v["spec_op"]}" stroke-width="{spec_w:.2f}" stroke-linecap="round"/>'
    )

    pad = w * 0.052
    chip_h = 0.118 * h
    chip_text = 0.049 * h
    chip_y = y + 0.075 * h
    refresh_r = 0.056 * h
    refresh_cx = x + w - pad - refresh_r
    refresh_cy = chip_y + chip_h / 2
    available = refresh_cx - refresh_r - 10 * k - (x + pad)

    # chip row: day chip + optional event/vacation chip, auto-shrunk to fit
    chips = [(d["day"], True)]
    if d.get("chip"):
        chips.append((d["chip"], False))
    scale = 1.0
    day_w = chip_width(chips[0][0], chip_text * scale, chip_h, mono=True)
    extra_w = sum(chip_width(c[0], chip_text * 0.94 * scale, chip_h * 0.92) + 6 * k for c in chips[1:])
    total = day_w + extra_w
    if total > available:
        scale = max(0.8, available / total)
    cx_chip = x + pad
    chip_svg, cw = chip(
        cx_chip, chip_y, chips[0][0], chip_text * scale, chip_h,
        v["tp"], ".10" if variant != "default" else ".07",
        v["tp"], ".22" if variant != "default" else ".12", v["tp"], ".84",
        mono=True, tracking=".5",
    )
    parts.append(chip_svg)
    cx_chip += cw + 6 * k
    for label, _ in chips[1:]:
        is_event = label.startswith("ДР") or label.startswith("B-DAY") or label.startswith("ВЫПУСКНОЙ") or label.startswith("EXAMS")
        fill = v["accent"] if is_event else v["tp"]
        stroke = v["accent"] if is_event else v["tp"]
        frag, cw = chip(
            cx_chip, chip_y + chip_h * 0.04, label, chip_text * 0.94 * scale, chip_h * 0.92,
            fill, ".16" if is_event else (".10" if variant != "default" else ".07"),
            stroke, ".55" if is_event else (".22" if variant != "default" else ".12"),
            v["accent"] if is_event else v["tp"], ".95" if is_event else ".84",
            weight="700" if is_event else "600", tracking=".3",
        )
        parts.append(frag)
        cx_chip += cw + 6 * k
    parts.append(
        refresh_button(
            refresh_cx, refresh_cy, refresh_r,
            v["tp"], ".10" if variant != "default" else ".07",
            v["tp"], ".22" if variant != "default" else ".12",
            v["tp"], ".78",
        )
    )

    # hero
    left = x + pad
    hero_size = fit_size(d["hero"], 0.158 * h, w - pad * 2, FONT_BOLD, 0.11 * h)
    parts.append(
        f'<text x="{left - 0.4:.1f}" y="{y + 0.345 * h:.1f}" font-family="{SANS}" font-size="{hero_size:.1f}" '
        f'font-weight="600" letter-spacing="-.3" fill="{v["tp"]}">{esc(d["hero"])}</text>'
    )
    det_size = fit_size(d["details"], 0.060 * h, w - pad * 2, FONT_REGULAR, 0.048 * h)
    parts.append(
        f'<text x="{left:.1f}" y="{y + 0.455 * h:.1f}" font-family="{SANS}" font-size="{det_size:.1f}" '
        f'fill="{v["ts"]}">{esc(d["details"])}</text>'
    )
    # bottom-left: countdown
    lab_size = 0.046 * h
    lab_y = y + 0.735 * h
    parts.append(
        f'<text x="{left:.1f}" y="{lab_y:.1f}" font-family="{SANS}" font-size="{lab_size:.1f}" font-weight="700" '
        f'letter-spacing="1.25" fill="{v["accent"]}">{esc(d["count_label"])}</text>'
    )
    count_size = fit_size(d["count"], 0.152 * h, w * 0.46, FONT_BOLD, 0.10 * h)
    parts.append(
        f'<text x="{left - 0.5:.1f}" y="{y + 0.928 * h:.1f}" font-family="{SANS}" font-size="{count_size:.1f}" '
        f'font-weight="500" letter-spacing="-1.2" fill="{v["tp"]}">{esc(d["count"])}</text>'
    )
    # bottom-right: next lesson
    right = x + w - pad
    parts.append(
        f'<text x="{right:.1f}" y="{lab_y:.1f}" text-anchor="end" font-family="{SANS}" font-size="{lab_size:.1f}" '
        f'font-weight="700" letter-spacing="1.25" fill="{v["tt"]}">{esc(d["next_label"])}</text>'
    )
    next_size = 0.060 * h
    n1 = fit_size(d["next1"], next_size, w * 0.52, FONT_BOLD, 0.046 * h)
    n2 = fit_size(d["next2"], next_size * 0.96, w * 0.52, FONT_BOLD, 0.044 * h)
    parts.append(
        f'<text x="{right:.1f}" y="{y + 0.838 * h:.1f}" text-anchor="end" font-family="{SANS}" font-size="{n1:.1f}" '
        f'font-weight="600" fill="{v["tp"]}" fill-opacity=".95">{esc(d["next1"])}</text>'
    )
    parts.append(
        f'<text x="{right:.1f}" y="{y + 0.943 * h:.1f}" text-anchor="end" font-family="{SANS}" font-size="{n2:.1f}" '
        f'font-weight="600" fill="{v["tp"]}" fill-opacity=".86">{esc(d["next2"])}</text>'
    )

    inner = "".join(parts)
    if rotate:
        cx, cy = x + w / 2, y + h / 2
        return f'<g transform="rotate({rotate} {cx:.1f} {cy:.1f})">{inner}</g>'
    return inner


# --------------------------------------------------------------------------- #
# shared svg scaffold
# --------------------------------------------------------------------------- #
BASE_DEFS = """
<linearGradient id="hbg" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#25101B"/><stop offset=".48" stop-color="#120A11"/><stop offset="1" stop-color="#06060C"/>
</linearGradient>
<linearGradient id="htitle" gradientUnits="userSpaceOnUse" x1="60" y1="96" x2="620" y2="196">
  <stop offset="0" stop-color="#FFFFFF"/><stop offset=".56" stop-color="#FFE9EC"/><stop offset="1" stop-color="#FF8A9A"/>
</linearGradient>
<linearGradient id="gthumb" x1="0" y1="0" x2="1" y2="0">
  <stop offset="0" stop-color="#FF5C7A"/><stop offset="1" stop-color="#FFA07E"/>
</linearGradient>
<linearGradient id="uline" x1="0" y1="0" x2="1" y2="0">
  <stop offset="0" stop-color="#FF5C7A"/><stop offset="1" stop-color="#FFA07E"/>
</linearGradient>
<linearGradient id="ggloss" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff" stop-opacity="1"/><stop offset="1" stop-color="#fff" stop-opacity="0"/>
</linearGradient>
<linearGradient id="gglassStroke" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff" stop-opacity=".55"/><stop offset=".32" stop-color="#fff" stop-opacity=".10"/><stop offset="1" stop-color="#fff" stop-opacity=".22"/>
</linearGradient>
<linearGradient id="wdef" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#2E131C"/><stop offset=".6" stop-color="#190A10"/><stop offset="1" stop-color="#0B0508"/>
</linearGradient>
<linearGradient id="frograd" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#F7F9FF"/><stop offset="1" stop-color="#D9E3F6"/>
</linearGradient>
<linearGradient id="hframe" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff" stop-opacity=".07"/><stop offset="1" stop-color="#fff" stop-opacity=".02"/>
</linearGradient>
<filter id="hblur" x="-60%" y="-60%" width="220%" height="220%"><feGaussianBlur stdDeviation="82"/></filter>
<filter id="hblur2" x="-80%" y="-80%" width="260%" height="260%"><feGaussianBlur stdDeviation="26"/></filter>
<filter id="wblur" x="-80%" y="-80%" width="260%" height="260%"><feGaussianBlur stdDeviation="22"/></filter>
<filter id="hdrop" x="-25%" y="-25%" width="150%" height="165%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="9" result="b"/>
  <feOffset in="b" dx="0" dy="10" result="o"/>
  <feFlood flood-color="#05030A" flood-opacity=".5" result="c"/>
  <feComposite in="c" in2="o" operator="in" result="s"/>
  <feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<filter id="dshadow" x="-40%" y="-40%" width="180%" height="200%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="13" result="b"/>
  <feOffset in="b" dx="0" dy="16" result="o"/>
  <feFlood flood-color="#040208" flood-opacity=".60" result="c"/>
  <feComposite in="c" in2="o" operator="in" result="s"/>
  <feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<filter id="fshadow" x="-40%" y="-40%" width="180%" height="200%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="14" result="b"/>
  <feOffset in="b" dx="-4" dy="16" result="o"/>
  <feFlood flood-color="#040208" flood-opacity=".42" result="c"/>
  <feComposite in="c" in2="o" operator="in" result="s"/>
  <feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<filter id="cshadow" x="-25%" y="-25%" width="150%" height="170%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="10" result="b"/>
  <feOffset in="b" dx="0" dy="12" result="o"/>
  <feFlood flood-color="#040208" flood-opacity=".38" result="c"/>
  <feComposite in="c" in2="o" operator="in" result="s"/>
  <feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<clipPath id="hround"><rect x="0" y="0" width="1280" height="600" rx="28"/></clipPath>
"""

ORBS_DARK = [
    # cx, cy, r, color, opacity, dur, begin
    (1160, -10, 270, "#FF2D55", 0.42, "8s", "0s"),
    (880, 630, 250, "#FF5C7A", 0.24, "11s", "1.2s"),
    (20, 640, 230, "#7A1E3A", 0.52, None, None),
    (620, 290, 280, "#FFA07E", 0.10, None, None),
    (1260, 520, 220, "#7C3AED", 0.22, "13s", "2.0s"),
    (330, -40, 200, "#B0446A", 0.20, None, None),
]


def backdrop(extra_specks_seed: int = 5) -> str:
    parts: list[str] = [f'<rect width="{WIDTH}" height="{HEIGHT}" rx="28" fill="url(#hbg)"/>', '<g clip-path="url(#hround)">']
    for cx, cy, r, color, op, dur, begin in ORBS_DARK:
        anim = ""
        if dur:
            hi = min(1.0, op * 1.28)
            anim = (
                f'<animate attributeName="opacity" values="{op:g};{hi:g};{op:g}" dur="{dur}" '
                f'begin="{begin}" repeatCount="indefinite"/>'
            )
        parts.append(f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{color}" opacity="{op:g}" filter="url(#hblur)">{anim}</circle>')
    parts.append('<path d="M0 0 L1280 0 L1280 250 L0 430 Z" fill="#fff" opacity=".026"/>')
    parts.append('<path d="M0 250 L1280 30 L1280 120 L0 360 Z" fill="#fff" opacity=".018"/>')
    for i in range(28):
        x = ((i * 73 + extra_specks_seed * 17) % 101) / 101.0 * WIDTH
        y = ((i * 37 + extra_specks_seed * 29) % 97) / 97.0 * HEIGHT
        op = 0.035 + 0.06 * (((i * 13) % 7) / 6.0)
        parts.append(f'<circle cx="{x:.0f}" cy="{y:.0f}" r="1.3" fill="#fff" opacity="{op:.2f}"/>')
    return "".join(parts)


def frame_with_spec() -> str:
    return (
        f'<rect x="16" y="16" width="{WIDTH - 32}" height="{HEIGHT - 32}" rx="22" fill="url(#hframe)" '
        f'stroke="url(#gglassStroke)" stroke-width="1.3"/>\n'
        '<line x1="56" y1="17.5" x2="560" y2="17.5" stroke="#fff" stroke-opacity=".32" stroke-width="1.4" stroke-linecap="round"/>'
    )


def segmented_control(x: float, y: float, width: float, height: float, labels: list[str]) -> str:
    pad = 4.0
    seg_w = (width - pad * 2) / len(labels)
    thumb_x = x + pad + seg_w
    cy = y + height / 2
    parts = [
        f'<rect x="{x}" y="{y}" width="{width}" height="{height}" rx="{height / 2}" fill="#fff" fill-opacity=".06" stroke="#fff" stroke-opacity=".14" stroke-width="1.1"/>',
        f'<rect x="{thumb_x:.1f}" y="{y + pad}" width="{seg_w:.1f}" height="{height - pad * 2}" rx="{(height - pad * 2) / 2}" fill="url(#gthumb)" stroke="#fff" stroke-opacity=".42" stroke-width="1.1"/>',
    ]
    for index, label in enumerate(labels):
        center = x + pad + seg_w * index + seg_w / 2
        active = index == 1
        size = 16.0
        parts.append(
            f'<text x="{center:.1f}" y="{cy + size * 0.35:.1f}" text-anchor="middle" font-family="{SANS}" '
            f'font-size="{size}" font-weight="{700 if active else 600}" fill="{"#1B0710" if active else "#C6D0E8"}">{esc(label)}</text>'
        )
    return "".join(parts)


def sparkle(cx: float, cy: float, r: float, color: str, opacity: float = 0.9) -> str:
    k = r * 0.26
    return (
        f'<path d="M{cx:.1f} {cy - r:.1f} Q{cx + k:.1f} {cy - k:.1f} {cx + r:.1f} {cy:.1f} '
        f'Q{cx + k:.1f} {cy + k:.1f} {cx:.1f} {cy + r:.1f} Q{cx - k:.1f} {cy + k:.1f} {cx - r:.1f} {cy:.1f} '
        f'Q{cx - k:.1f} {cy - k:.1f} {cx:.1f} {cy - r:.1f} Z" fill="{color}" opacity="{opacity}"/>'
    )


# --------------------------------------------------------------------------- #
# 1. hero
# --------------------------------------------------------------------------- #
def make_hero(lang: str) -> str:
    t = HERO_TEXTS[lang]
    left = 64.0

    eyebrow_size = fit_size(t["eyebrow"], 18.5, 580, FONT_MONO, 12.5)
    title_size = fit_size("GlassSchool", 100, 574, FONT_BOLD, 72)
    sub_sizes = [fit_size(line, 25, 572, FONT_REGULAR, 16.5) for line in t["subtitle"]]

    eyebrow = (
        f'<text x="{left}" y="78" font-family="{MONO}" font-size="{eyebrow_size:.1f}" font-weight="600" '
        f'letter-spacing="2" fill="#FFA07E">{esc(t["eyebrow"])}</text>'
    )
    title = (
        f'<text x="{left - 4}" y="190" font-family="{SANS}" font-size="{title_size:.1f}" font-weight="600" '
        f'letter-spacing="-3.2" fill="url(#htitle)">GlassSchool</text>'
    )
    subtitle = "".join(
        f'<text x="{left}" y="{254 + index * 41}" font-family="{SANS}" font-size="{size:.1f}" '
        f'fill="#C6D0E8" fill-opacity=".88">{esc(line)}</text>'
        for index, (line, size) in enumerate(zip(t["subtitle"], sub_sizes))
    )

    badges_svg: list[str] = []
    badge_edges: list[float] = []
    for row_y, row in ((378, t["badges1"]), (430, t["badges2"])):
        x = left
        for label, accent, dot in row:
            frag, width = badge(x, row_y, label, accent, dot, size=21, height=42)
            badges_svg.append(frag)
            x += width + 9
        badge_edges.append(x - 9)

    dots = palette_dots(left, 522)
    strip_size = fit_size(t["strip"], 15, 560, FONT_REGULAR, 11)
    strip = (
        f'<text x="{left}" y="562" font-family="{SANS}" font-size="{strip_size:.1f}" font-weight="500" '
        f'fill="#8D99B8">{esc(t["strip"])}</text>'
    )

    # --- right column: segmented style switch + fanned widget cards
    rx0, rw = 692.0, 528.0
    segmented = segmented_control(rx0, 60, rw, 46, t["segments"])

    cards = t["cards"]
    deck = (
        # soft glow + rings behind the deck
        '<circle cx="944" cy="300" r="238" fill="none" stroke="#FFB3BF" stroke-opacity=".10" stroke-width="1.2"/>'
        '<circle cx="944" cy="300" r="322" fill="none" stroke="#FFB3BF" stroke-opacity=".06" stroke-width="1.2"/>'
        + widget(662, 146, 292, 158, "default", cards["default"], "hero_def", rotate=-5.0)
        + widget(960, 132, 292, 158, "frosted", cards["frosted"], "hero_fro", rotate=4.5)
        + widget(752, 300, 372, 200, "liquid", cards["liquid"], "hero_liq")
        + sparkle(684, 116, 9, "#FFE9EC", 0.9)
        + sparkle(1232, 376, 8, "#FFB3BF", 0.8)
        + sparkle(1176, 514, 6, "#FFFFFF", 0.55)
        + snowflake(706, 522, 11, "#FFD9DF", 0.35)
    )
    caption = (
        f'<text x="938" y="536" text-anchor="middle" font-family="{MONO}" font-size="11.5" font-weight="600" '
        f'letter-spacing="1.6" fill="#98A3C4">{esc(t["caption"])}</text>'
    )

    body = (
        backdrop(5)
        + deck
        + "\n</g>\n"
        + frame_with_spec()
        + "\n"
        + eyebrow
        + '\n<g filter="url(#hdrop)">\n'
        + title
        + "\n</g>\n"
        + f'<rect x="{left}" y="208" width="92" height="4" rx="2" fill="url(#uline)" opacity=".95"/>'
        + "\n"
        + subtitle
        + "\n"
        + "".join(badges_svg)
        + "\n"
        + dots
        + "\n"
        + strip
        + "\n"
        + segmented
        + "\n"
        + caption
        + "\n"
    )
    svg = (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}" '
        f'fill="none" role="img" aria-label="{esc(t["alt"])}">\n'
        "<defs>\n" + BASE_DEFS + "\n</defs>\n" + body + "</svg>\n"
    )
    make_hero.stats = {
        "title": (title_size, text_width("GlassSchool", title_size, FONT_BOLD)),
        "subs": [text_width(line, size, FONT_REGULAR) for line, size in zip(t["subtitle"], sub_sizes)],
        "badges": badge_edges,
    }
    return svg


# --------------------------------------------------------------------------- #
# 2. features
# --------------------------------------------------------------------------- #
ICONS = {
    "widget": (
        '<rect x="3.2" y="5" width="17.6" height="14" rx="3.2"/>'
        '<path d="M6.6 9.4h6.2"/><path d="M6.6 13.2h4.2"/>'
        '<path d="M17.4 9v6"/><path d="M15.2 12h4.4"/>'
    ),
    "layers": (
        '<path d="M12 3.4 3.4 8 12 12.6 20.6 8 12 3.4Z"/>'
        '<path d="m3.4 12.2 8.6 4.6 8.6-4.6"/>'
        '<path d="m3.4 16.2 8.6 4.6 8.6-4.6" opacity=".55"/>'
    ),
    "photo": (
        '<rect x="3.2" y="5" width="17.6" height="14" rx="3.2"/>'
        '<circle cx="8.4" cy="10" r="1.6"/>'
        '<path d="m4.6 17 4.8-4.2 3.8 3.2 2.8-2.2 4 3.2"/>'
    ),
    "calendar": (
        '<rect x="3.2" y="5.4" width="17.6" height="15" rx="3.2"/>'
        '<path d="M3.2 10.2h17.6"/><path d="M8 3.2v4"/><path d="M16 3.2v4"/>'
        '<path d="M12 19.4c-1.6-1-5.2-3.5-5.2-6.4 0-2.1 2.7-3.1 4.1-1.4l1.1 1.3 1.1-1.3c1.4-1.7 4.1-.7 4.1 1.4 0 2.9-3.6 5.4-5.2 6.4Z"/>'
    ),
    "bell": (
        '<path d="M6 16.4v-5.2a6 6 0 1 1 12 0v5.2l1.6 2.2H4.4L6 16.4Z"/>'
        '<path d="M10 21a2.1 2.1 0 0 0 4 0"/>'
    ),
}


def make_features(lang: str) -> str:
    t = FEATURES_TEXTS[lang]
    left, right = 64.0, WIDTH - 64.0
    content_w = right - left

    eyebrow_size = fit_size(t["eyebrow"], 18.5, 700, FONT_MONO, 12.5)
    heading_size = fit_size(t["heading"], 44, content_w, FONT_BOLD, 30)

    eyebrow = (
        f'<text x="{left}" y="64" font-family="{MONO}" font-size="{eyebrow_size:.1f}" font-weight="600" '
        f'letter-spacing="2" fill="#FFA07E">{esc(t["eyebrow"])}</text>'
    )
    heading = (
        f'<text x="{left - 1.5}" y="120" font-family="{SANS}" font-size="{heading_size:.1f}" font-weight="600" '
        f'letter-spacing="-1.6" fill="url(#htitle)">{esc(t["heading"])}</text>'
    )

    cols, gap = 3, 18.0
    card_w = (content_w - gap * (cols - 1)) / cols
    card_h = 172.0
    grid_top = 152.0
    cards_svg: list[str] = []
    for index, (title, desc, icon) in enumerate(t["cards"]):
        col, row = index % cols, index // cols
        x = left + col * (card_w + gap)
        y = grid_top + row * (card_h + gap)
        shape = f"M{x + 0:.1f} {y + 24:.1f} Q{x:.1f} {y:.1f} {x + 24:.1f} {y:.1f} L{x + card_w - 24:.1f} {y:.1f} Q{x + card_w:.1f} {y:.1f} {x + card_w:.1f} {y + 24:.1f} L{x + card_w:.1f} {y + card_h - 24:.1f} Q{x + card_w:.1f} {y + card_h:.1f} {x + card_w - 24:.1f} {y + card_h:.1f} L{x + 24:.1f} {y + card_h:.1f} Q{x:.1f} {y + card_h:.1f} {x:.1f} {y + card_h - 24:.1f} Z"
        cards_svg.append(
            f'<g filter="url(#cshadow)"><path d="{shape}" fill="#fff" fill-opacity=".055"/></g>'
            f'<path d="{shape}" fill="none" stroke="#fff" stroke-opacity=".15" stroke-width="1.2"/>'
            f'<clipPath id="fclip{index}"><rect x="{x:.1f}" y="{y:.1f}" width="{card_w:.1f}" height="{card_h:.1f}" rx="24"/></clipPath>'
            f'<g clip-path="url(#fclip{index})"><rect x="{x:.1f}" y="{y:.1f}" width="{card_w:.1f}" height="86" fill="url(#ggloss)" opacity=".07"/></g>'
            f'<line x1="{x + 26:.1f}" y1="{y + 1.5:.1f}" x2="{x + card_w - 26:.1f}" y2="{y + 1.5:.1f}" stroke="#fff" stroke-opacity=".34" stroke-width="1.3" stroke-linecap="round"/>'
        )
        # icon tile
        ix, iy = x + 22, y + 20
        cards_svg.append(
            f'<rect x="{ix:.1f}" y="{iy:.1f}" width="46" height="46" rx="15" fill="#FF5C7A" fill-opacity=".14" '
            f'stroke="#FF8A9A" stroke-opacity=".38" stroke-width="1.1"/>'
        )
        if icon == "text":
            cards_svg.append(
                f'<text x="{ix + 23:.1f}" y="{iy + 30.5:.1f}" text-anchor="middle" font-family="{SANS}" '
                f'font-size="20" font-weight="700" fill="#FFB3BF">Aa</text>'
            )
        else:
            cards_svg.append(
                f'<g transform="translate({ix + 9:.1f} {iy + 9:.1f}) scale(1.17)" fill="none" stroke="#FFB3BF" '
                f'stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">{ICONS[icon]}</g>'
            )
        # index
        cards_svg.append(
            f'<text x="{x + card_w - 22:.1f}" y="{y + 36:.1f}" text-anchor="end" font-family="{MONO}" '
            f'font-size="13" font-weight="600" letter-spacing="1.2" fill="#fff" fill-opacity=".26">{index + 1:02d}</text>'
        )
        # title + description
        title_size = fit_size(title, 22, card_w - 44, FONT_BOLD, 16)
        cards_svg.append(
            f'<text x="{x + 22:.1f}" y="{y + 94:.1f}" font-family="{SANS}" font-size="{title_size:.1f}" '
            f'font-weight="600" letter-spacing="-.2" fill="#F5F7FF">{esc(title)}</text>'
        )
        desc_size = 13.5
        lines = wrap_lines(desc, desc_size, card_w - 44, FONT_REGULAR, max_lines=2)
        while desc_size > 11.0 and any(line.endswith("…") for line in lines):
            desc_size -= 0.5
            lines = wrap_lines(desc, desc_size, card_w - 44, FONT_REGULAR, max_lines=2)
        for line_index, line in enumerate(lines):
            cards_svg.append(
                f'<text x="{x + 22:.1f}" y="{y + 118 + line_index * 20:.1f}" font-family="{SANS}" '
                f'font-size="{desc_size}" fill="#B4BED6" fill-opacity=".92">{esc(line)}</text>'
            )

    # footer
    grid_bottom = grid_top + 2 * card_h + gap
    footer_y = min(HEIGHT - 40, grid_bottom + 46)
    footer_left = (
        f'<text x="{left}" y="{footer_y:.0f}" font-family="{SANS}" font-size="14.5" font-weight="500" '
        f'fill="#8D99B8">{esc(t["footer_left"])}</text>'
    )
    footer_right = (
        f'<text x="{right:.0f}" y="{footer_y:.0f}" text-anchor="end" font-family="{SANS}" font-size="20" '
        f'font-weight="600" letter-spacing="-.6" fill="url(#htitle)">GlassSchool</text>'
    )

    body = (
        backdrop(9)
        + "\n</g>\n"
        + frame_with_spec()
        + "\n"
        + eyebrow
        + "\n"
        + heading
        + f'\n<rect x="{left}" y="138" width="72" height="4" rx="2" fill="url(#uline)" opacity=".95"/>\n'
        + "".join(cards_svg)
        + "\n"
        + footer_left
        + "\n"
        + footer_right
        + "\n"
    )
    svg = (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}" '
        f'fill="none" role="img" aria-label="{esc(t["alt"])}">\n'
        "<defs>\n" + BASE_DEFS + "\n</defs>\n" + body + "</svg>\n"
    )
    make_features.stats = {"heading": (heading_size, text_width(t["heading"], heading_size, FONT_BOLD)), "footer_y": footer_y}
    return svg


# --------------------------------------------------------------------------- #
# 3. widget showcase
# --------------------------------------------------------------------------- #
def make_showcase(lang: str) -> str:
    t = SHOWCASE_TEXTS[lang]

    eyebrow_size = fit_size(t["eyebrow"], 18.5, 800, FONT_MONO, 12.5)
    heading_size = fit_size(t["heading"], 44, 1152, FONT_BOLD, 30)
    sub_size = fit_size(t["sub"], 17.5, 1152, FONT_REGULAR, 13.5)
    footer_size = fit_size(t["footer"], 15, 1152, FONT_REGULAR, 11.5)

    head = (
        f'<text x="64" y="62" font-family="{MONO}" font-size="{eyebrow_size:.1f}" font-weight="600" '
        f'letter-spacing="2" fill="#FFA07E">{esc(t["eyebrow"])}</text>\n'
        f'<text x="62.5" y="118" font-family="{SANS}" font-size="{heading_size:.1f}" font-weight="600" '
        f'letter-spacing="-1.6" fill="url(#htitle)">{esc(t["heading"])}</text>\n'
        f'<text x="64" y="150" font-family="{SANS}" font-size="{sub_size:.1f}" fill="#C6D0E8" fill-opacity=".85">{esc(t["sub"])}</text>\n'
        f'<rect x="64" y="132" width="72" height="4" rx="2" fill="url(#uline)" opacity=".0"/>'
    )

    gap = 24.0
    card_w, card_h = 380.0, 196.0
    total_w = card_w * 3 + gap * 2
    start_x = (WIDTH - total_w) / 2
    card_y = 182.0
    variants = ["default", "liquid", "frosted"]
    cards_svg: list[str] = []
    for index, variant in enumerate(variants):
        x = start_x + index * (card_w + gap)
        cards_svg.append(widget(x, card_y, card_w, card_h, variant, t["cards"][variant], f"sc_{variant}"))
        label, caption = t["labels"][index]
        center = x + card_w / 2
        cards_svg.append(
            f'<text x="{center:.1f}" y="{card_y + card_h + 36:.1f}" text-anchor="middle" font-family="{SANS}" '
            f'font-size="20" font-weight="600" fill="#F5F7FF">{esc(label)}</text>'
        )
        cards_svg.append(
            f'<text x="{center:.1f}" y="{card_y + card_h + 58:.1f}" text-anchor="middle" font-family="{SANS}" '
            f'font-size="13.5" fill="#9AA5C0">{esc(caption)}</text>'
        )

    footer = (
        f'<line x1="180" y1="536" x2="1100" y2="536" stroke="#fff" stroke-opacity=".12" stroke-width="1"/>\n'
        f'<text x="640" y="566" text-anchor="middle" font-family="{SANS}" font-size="{footer_size:.1f}" font-weight="500" '
        f'fill="#9AA5C0">{esc(t["footer"])}</text>\n'
    )

    body = (
        backdrop(13)
        + "\n</g>\n"
        + frame_with_spec()
        + "\n"
        + head
        + "\n"
        + "".join(cards_svg)
        + "\n"
        + footer
    )
    svg = (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}" '
        f'fill="none" role="img" aria-label="{esc(t["alt"])}">\n'
        "<defs>\n" + BASE_DEFS + "\n</defs>\n" + body + "</svg>\n"
    )
    make_showcase.stats = {"heading": (heading_size, text_width(t["heading"], heading_size, FONT_BOLD))}
    return svg


# --------------------------------------------------------------------------- #
# divider
# --------------------------------------------------------------------------- #
DIVIDER = '''<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="28" viewBox="0 0 1280 28" fill="none" role="img" aria-label="divider">
<defs>
<linearGradient id="dl" x1="120" y1="14" x2="596" y2="14" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#FF5C7A" stop-opacity="0"/>
  <stop offset="0.7" stop-color="#FF5C7A" stop-opacity="0.5"/>
  <stop offset="1" stop-color="#FF5C7A" stop-opacity="0.95"/>
</linearGradient>
<linearGradient id="dr" x1="1160" y1="14" x2="684" y2="14" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#FFA07E" stop-opacity="0"/>
  <stop offset="0.7" stop-color="#FFA07E" stop-opacity="0.5"/>
  <stop offset="1" stop-color="#FFA07E" stop-opacity="0.95"/>
</linearGradient>
<filter id="dglow" x="-200%" y="-200%" width="500%" height="500%"><feGaussianBlur stdDeviation="4"/></filter>
</defs>
<rect x="120" y="13" width="470" height="2" rx="1" fill="url(#dl)"/>
<rect x="690" y="13" width="470" height="2" rx="1" fill="url(#dr)"/>
<circle cx="640" cy="14" r="11" fill="#FF5C7A" opacity="0.5" filter="url(#dglow)"/>
<path d="M640 3.5l9.5 10.5-9.5 10.5-9.5-10.5z" fill="#FF5C7A"/>
<path d="M640 8.2l4.8 5.8-4.8 5.8-4.8-5.8z" fill="#FFE9EC"/>
<circle cx="606" cy="14" r="2.6" fill="#FF5C7A" opacity="0.85"/>
<circle cx="674" cy="14" r="2.6" fill="#FF5C7A" opacity="0.85"/>
<path d="M594 10.4l3.6 3.6-3.6 3.6-3.6-3.6z" fill="#FFA07E" opacity="0.85"/>
<path d="M686 10.4l3.6 3.6-3.6 3.6-3.6-3.6z" fill="#FFA07E" opacity="0.85"/>
</svg>
'''


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    summary: list[str] = []
    for lang in ("en", "ru"):
        for name, maker in (("hero", make_hero), ("features", make_features), ("showcase", make_showcase)):
            svg = maker(lang)
            path = ASSETS / f"{name}-{lang}.svg"
            path.write_text(svg, encoding="utf-8")
            summary.append(f"{path.relative_to(ROOT)}: {len(svg)} bytes | {maker.stats}")
    (ASSETS / "divider.svg").write_text(DIVIDER, encoding="utf-8")
    summary.append("assets/divider.svg written")
    print("\n".join(summary))


if __name__ == "__main__":
    main()
