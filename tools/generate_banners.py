#!/usr/bin/env python3
"""Generates Crimson Glass hero banners (EN/RU) and divider for GlassSchool READMEs.

Requires Pillow for text-width measurements. Run from the repository root:
    python3 tools/generate_banners.py
"""
from __future__ import annotations

import html
from pathlib import Path

from PIL import ImageFont

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_REGULAR = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"

VERSION = "2.0.0"
WIDTH, HEIGHT = 1280, 600

TEXTS = {
    "en": {
        "alt": "GlassSchool — Android 16 schedule widget with Default, Liquid Glass and Frosted Glass styles",
        "eyebrow": "ANDROID 16 · SCHEDULE WIDGET · AI PHOTO IMPORT",
        "subtitle": [
            "Liquid Glass · Frosted Glass · Default",
            "Next lesson, day and live countdown",
            "AI import · reminders · own background",
        ],
        "badges1": [
            (f"v{VERSION}", True, None),
            ("Android 16", False, "#e0233f"),
            ("10 palettes", False, "#ffb3c1"),
        ],
        "badges2": [
            ("Kotlin · Compose", False, "#e0233f"),
            ("GlassAlarm UI", False, "#ffb3c1"),
            ("GPL-3.0", False, "#f5c2e7"),
        ],
        "ai_pill": "AI · 7 PHOTOS",
        "strip": "Photo → schedule · Gemini · OpenAI",
    },
    "ru": {
        "alt": "GlassSchool — виджет расписания для Android 16 в стилях Default, Liquid Glass и Frosted Glass",
        "eyebrow": "ANDROID 16 · ВИДЖЕТ РАСПИСАНИЯ · AI-ИМПОРТ ПО ФОТО",
        "subtitle": [
            "Liquid Glass · Frosted Glass · Обычный",
            "Следующий урок, день и живой отсчёт",
            "AI-импорт · напоминания · свой фон",
        ],
        "badges1": [
            (f"v{VERSION}", True, None),
            ("Android 16", False, "#e0233f"),
            ("10 палитр", False, "#ffb3c1"),
        ],
        "badges2": [
            ("Kotlin · Compose", False, "#e0233f"),
            ("Стиль GlassAlarm", False, "#ffb3c1"),
            ("GPL-3.0", False, "#f5c2e7"),
        ],
        "ai_pill": "AI · 7 ФОТО",
        "strip": "Фото → расписание · Gemini · OpenAI",
    },
}


def esc(text: str) -> str:
    return html.escape(text, quote=False)


def text_width(text: str, size: float, font_path: str = FONT_BOLD) -> float:
    return ImageFont.truetype(font_path, max(1, int(round(size)))).getlength(text)


def badge(x: float, y: float, label: str, accent: bool, dot: str | None, size: float = 30, pad: int = 18, height: int = 48) -> tuple[str, float]:
    # Measure with the bold face so the capsule never clips even with wider fallback fonts.
    width = text_width(label, size, FONT_BOLD) + pad * 2
    fill, stroke, text_fill = "#fff", "#fff", "#f5eef0"
    fill_opacity, stroke_opacity = ".055", ".14"
    weight = "600"
    text_x = x + pad
    if accent:
        fill, stroke, text_fill = "#ff8fa3", "#ff8fa3", "#ff8fa3"
        fill_opacity, stroke_opacity = ".15", ".55"
        weight = "700"
    parts = [
        f'<rect x="{x:.1f}" y="{y:.1f}" width="{width:.1f}" height="{height}" rx="{height/2:.1f}" fill="{fill}" fill-opacity="{fill_opacity}" stroke="{stroke}" stroke-opacity="{stroke_opacity}" stroke-width="1.3"/>'
    ]
    if dot:
        dot_x = x + pad + 6
        parts.append(f'<circle cx="{dot_x:.1f}" cy="{y + height/2:.1f}" r="5.2" fill="{dot}"/>')
        text_x += 18
    baseline = y + height / 2 + size * 0.34
    parts.append(
        f'<text x="{text_x:.1f}" y="{baseline:.1f}" font-family="\'Segoe UI\', -apple-system, BlinkMacSystemFont, \'Helvetica Neue\', Arial, sans-serif" font-size="{size}" font-weight="{weight}" fill="{text_fill}">{esc(label)}</text>'
    )
    return "".join(parts), width


def make_hero(lang: str) -> str:
    t = TEXTS[lang]
    badge_size = 30
    row_gap = 10

    badges_svg: list[str] = []
    for row_y, row in ((430, t["badges1"]), (488, t["badges2"])):
        x = 60.0
        for label, accent, dot in row:
            fragment, width = badge(x, row_y, label, accent, dot, size=badge_size)
            badges_svg.append(fragment)
            x += width + row_gap

    # AI pill top-right
    ai_text = t["ai_pill"]
    ai_w = text_width(ai_text, 20, FONT_BOLD) + 16 + 46
    ai_x = WIDTH - 60 - ai_w
    ai_pill = (
        f'<rect x="{ai_x:.1f}" y="50" width="{ai_w:.1f}" height="44" rx="22" fill="#ff8fa3" fill-opacity=".16" stroke="#ff8fa3" stroke-opacity=".55" stroke-width="1.4"/>'
        f'<circle cx="{ai_x + 24:.1f}" cy="72" r="5" fill="#ff8fa3"/>'
        f'<text x="{ai_x + 40:.1f}" y="79" font-family="\'Segoe UI\', -apple-system, BlinkMacSystemFont, \'Helvetica Neue\', Arial, sans-serif" font-size="20" font-weight="700" fill="#ff8fa3">{esc(ai_text)}</text>'
    )

    # Bottom strip under the widget mock
    strip = t["strip"]
    strip_size = 19.0
    while text_width(strip, strip_size, FONT_REGULAR) > 335 and strip_size > 15:
        strip_size -= 0.5
    strip_text = (
        f'<text x="858" y="{528 + 44 / 2 + strip_size * 0.34:.1f}" font-family="\'Segoe UI\', -apple-system, BlinkMacSystemFont, \'Helvetica Neue\', Arial, sans-serif" font-size="{strip_size}" font-weight="600" fill="#f5eef0">{esc(strip)}</text>'
    )

    subtitle = "".join(
        f'<text x="62" y="{294 + index * 50}" font-family="\'Segoe UI\', -apple-system, BlinkMacSystemFont, \'Helvetica Neue\', Arial, sans-serif" font-size="36" fill="#bba9ad">{esc(line)}</text>'
        for index, line in enumerate(t["subtitle"])
    )

    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}" fill="none" role="img" aria-label="{esc(t["alt"])}">
<defs>
<linearGradient id="hbg" x1="0" y1="0" x2="1" y2="1">
  <stop offset="0" stop-color="#2a1a21"/><stop offset=".55" stop-color="#151013"/><stop offset="1" stop-color="#100c0e"/>
</linearGradient>
<linearGradient id="gglass" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff" stop-opacity=".07"/><stop offset="1" stop-color="#fff" stop-opacity=".02"/>
</linearGradient>
<linearGradient id="gglassStroke" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff" stop-opacity=".5"/><stop offset=".32" stop-color="#fff" stop-opacity=".09"/><stop offset="1" stop-color="#fff" stop-opacity=".2"/>
</linearGradient>
<linearGradient id="htitle" gradientUnits="userSpaceOnUse" x1="60" y1="100" x2="1000" y2="230">
  <stop offset="0" stop-color="#fff"/><stop offset=".55" stop-color="#f3e6e9"/><stop offset="1" stop-color="#ff8fa3"/>
</linearGradient>
<filter id="hblur" x="-80%" y="-80%" width="260%" height="260%"><feGaussianBlur stdDeviation="82"/></filter>
<filter id="hdrop" x="-25%" y="-25%" width="150%" height="165%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="9" result="b"/>
  <feOffset in="b" dx="0" dy="12" result="o"/>
  <feFlood flood-color="#0a0607" flood-opacity=".58" result="c"/>
  <feComposite in="c" in2="o" operator="in" result="s"/>
  <feMerge><feMergeNode in="s"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<clipPath id="hround"><rect x="0" y="0" width="{WIDTH}" height="{HEIGHT}" rx="28"/></clipPath>
</defs>
<rect width="{WIDTH}" height="{HEIGHT}" rx="28" fill="url(#hbg)"/>
<circle cx="1120" cy="20" r="220" fill="#ff8fa3" opacity=".30" filter="url(#hblur)" clip-path="url(#hround)"><animate attributeName="opacity" values=".30;.44;.30" dur="7s" repeatCount="indefinite"/></circle>
<circle cx="980" cy="590" r="180" fill="#ffb3c1" opacity=".26" filter="url(#hblur)" clip-path="url(#hround)"><animate attributeName="opacity" values=".26;.40;.26" dur="9s" begin="1.2s" repeatCount="indefinite"/></circle>
<circle cx="60" cy="590" r="170" fill="#ffb3c1" opacity=".10" filter="url(#hblur)" clip-path="url(#hround)"/>
<rect x="16" y="16" width="1248" height="{HEIGHT - 32}" rx="22" fill="url(#gglass)" stroke="url(#gglassStroke)" stroke-width="1.4"/>
<rect x="56" y="17.5" width="480" height="1.4" rx=".7" fill="#fff" opacity=".32"/>
<text x="62" y="98" font-family="ui-monospace, 'JetBrains Mono', 'SF Mono', Consolas, monospace" font-size="28" letter-spacing="2.7" fill="#ff8fa3">{esc(t["eyebrow"])}</text>
<g filter="url(#hdrop)">
<text x="58" y="210" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="140" font-weight="800" letter-spacing="-2.5" fill="url(#htitle)">GlassSchool</text>
</g>
<rect x="62" y="238" width="104" height="5" rx="2.5" fill="#ff8fa3" opacity=".75"/>
{subtitle}
{"".join(badges_svg)}
{ai_pill}
<g filter="url(#hdrop)">
<rect x="806" y="278" width="414" height="238" rx="28" fill="#140c0f" fill-opacity=".72" stroke="url(#gglassStroke)" stroke-width="1.4"/>
<rect x="806" y="278" width="414" height="238" rx="28" fill="url(#gglass)"/>
<circle cx="1180" cy="292" r="64" fill="#ff3b5c" opacity=".16" filter="url(#hblur)" clip-path="url(#hround)"/>
</g>
<rect x="830" y="296" width="278" height="30" rx="15" fill="#fff" fill-opacity=".08" stroke="#fff" stroke-opacity=".13" stroke-width="1"/>
<text x="844" y="316" font-family="ui-monospace, 'JetBrains Mono', 'SF Mono', Consolas, monospace" font-size="12.5" font-weight="600" letter-spacing="1.1" fill="#fff" fill-opacity=".8">СЕГОДНЯ · ПОНЕДЕЛЬНИК</text>
<circle cx="1186" cy="311" r="15" fill="#fff" fill-opacity=".08" stroke="#fff" stroke-opacity=".18" stroke-width="1"/>
<path d="M1190 304 A 8.5 8.5 0 1 1 1181.5 308.5" stroke="#fff" stroke-opacity=".82" stroke-width="2.2" stroke-linecap="round"/>
<path d="M1189.5 300.5 L1191.5 309 L1183 307 Z" fill="#fff" fill-opacity=".82"/>
<text x="830" y="368" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="40" font-weight="800" fill="#fff">Математика</text>
<text x="830" y="394" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="17" fill="#fff" fill-opacity=".6">08:30–09:15 · каб. 204 · Иванова</text>
<text x="830" y="432" font-family="ui-monospace, 'JetBrains Mono', 'SF Mono', Consolas, monospace" font-size="12.5" font-weight="600" letter-spacing="1.1" fill="#ff8fa3">ДО ПЕРЕМЕНЫ</text>
<text x="828" y="474" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="42" font-weight="800" fill="#ff8fa3">12:48</text>
<text x="1196" y="432" text-anchor="end" font-family="ui-monospace, 'JetBrains Mono', 'SF Mono', Consolas, monospace" font-size="12.5" font-weight="600" letter-spacing="1.1" fill="#fff" fill-opacity=".5">ДАЛЕЕ</text>
<text x="1196" y="460" text-anchor="end" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="20" font-weight="700" fill="#fff" fill-opacity=".92">10:15 · Физика</text>
<text x="1196" y="483" text-anchor="end" font-family="'Segoe UI', -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Arial, sans-serif" font-size="16" fill="#fff" fill-opacity=".65">каб. 305</text>
<rect x="806" y="528" width="414" height="44" rx="22" fill="#fff" fill-opacity=".055" stroke="url(#gglassStroke)" stroke-width="1.3"/>
<circle cx="836" cy="550" r="15" fill="#ff8fa3" fill-opacity=".16" stroke="#ff8fa3" stroke-opacity=".5" stroke-width="1.2"/>
<path d="M836 541 L838.2 547.8 L845 550 L838.2 552.2 L836 559 L833.8 552.2 L827 550 L833.8 547.8 Z" fill="#ff8fa3"/>
{strip_text}
</svg>
'''


DIVIDER = '''<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="28" viewBox="0 0 1280 28" fill="none" role="img">
<defs>
<linearGradient id="dl" x1="120" y1="14" x2="596" y2="14" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#ff4d6d" stop-opacity="0"/>
  <stop offset="0.7" stop-color="#ff4d6d" stop-opacity="0.5"/>
  <stop offset="1" stop-color="#ff4d6d" stop-opacity="0.95"/>
</linearGradient>
<linearGradient id="dr" x1="1160" y1="14" x2="684" y2="14" gradientUnits="userSpaceOnUse">
  <stop offset="0" stop-color="#ff4d6d" stop-opacity="0"/>
  <stop offset="0.7" stop-color="#ff4d6d" stop-opacity="0.5"/>
  <stop offset="1" stop-color="#ff4d6d" stop-opacity="0.95"/>
</linearGradient>
<filter id="dglow" x="-200%" y="-200%" width="500%" height="500%"><feGaussianBlur stdDeviation="4"/></filter>
</defs>
<rect x="120" y="13" width="470" height="2" rx="1" fill="url(#dl)"/>
<rect x="690" y="13" width="470" height="2" rx="1" fill="url(#dr)"/>
<circle cx="640" cy="14" r="11" fill="#ff4d6d" opacity="0.5" filter="url(#dglow)"/>
<path d="M640 3.5l9.5 10.5-9.5 10.5-9.5-10.5z" fill="#ff4d6d"/>
<path d="M640 8.2l4.8 5.8-4.8 5.8-4.8-5.8z" fill="#f9e9e9"/>
<circle cx="606" cy="14" r="2.6" fill="#ff4d6d" opacity="0.85"/>
<circle cx="674" cy="14" r="2.6" fill="#ff4d6d" opacity="0.85"/>
<path d="M594 10.4l3.6 3.6-3.6 3.6-3.6-3.6z" fill="#ff8fa3" opacity="0.85"/>
<path d="M686 10.4l3.6 3.6-3.6 3.6-3.6-3.6z" fill="#ff8fa3" opacity="0.85"/>
</svg>
'''


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    for lang in ("en", "ru"):
        svg = make_hero(lang)
        (ASSETS / f"hero-{lang}.svg").write_text(svg, encoding="utf-8")
        # Print layout diagnostics (font widths in DejaVu fallback).
        print(f"hero-{lang}.svg: {len(svg)} bytes")
        for line in TEXTS[lang]["subtitle"]:
            print(f"   subtitle width {text_width(line, 36, FONT_REGULAR):.0f}px: {line}")
        print(f"   strip font width {text_width(TEXTS[lang]['strip'], 19, FONT_REGULAR):.0f}px")
    (ASSETS / "divider.svg").write_text(DIVIDER, encoding="utf-8")
    print("assets/divider.svg written")


if __name__ == "__main__":
    main()
