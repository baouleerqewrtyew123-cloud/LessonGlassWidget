<div align="center">

**English** · [Русский](README.ru.md)

</div>

<div align="center">
  <img src="assets/hero-en.svg" width="100%" alt="GlassSchool — Android 16 schedule widget with Default, Liquid Glass and Frosted Glass styles">
</div>

<p align="center">
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/releases/latest"><img src="https://img.shields.io/badge/DOWNLOAD-APK%202.0.0-171013?style=for-the-badge&logo=android&logoColor=ff4d6d" alt="Download APK 2.0.0"></a>
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/actions/workflows/build.yml"><img src="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/actions/workflows/build.yml/badge.svg" alt="Build APK"></a>
  <br>
  <img src="https://img.shields.io/badge/KOTLIN-2.1.21-171013?style=for-the-badge&logo=kotlin&logoColor=f5e6e9" alt="Kotlin 2.1.21">
  <img src="https://img.shields.io/badge/COMPOSE-171013?style=for-the-badge&logo=jetpackcompose&logoColor=f5e6e9" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-171013?style=for-the-badge&logo=android&logoColor=f5e6e9" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/VERSION-2.0.0-171013?style=for-the-badge&logo=git&logoColor=f5e6e9" alt="Version 2.0.0">
  <img src="https://img.shields.io/badge/LICENSE-GPL--3.0--or--later-171013?style=for-the-badge&logo=opensourceinitiative&logoColor=f5e6e9" alt="License GPL-3.0-or-later">
</p>

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

**GlassSchool** is a home-screen schedule widget for Android in **Kotlin + Jetpack Compose**: it shows the current or next lesson, the day and a live countdown to the bell, break or end of school, imports a schedule from photos with your own AI key, and now ships in the **GlassAlarm 2.4 design language** — three full styles (**Default**, **Liquid Glass**, **Frosted Glass**) over 10 colour palettes. Reminders, day-offs with your own text, vacations, a custom photo background, custom font import, 80–140% text scaling and a 12/24-hour clock are all included. No accounts, no ads, no analytics, no cloud — everything stays on the device.

- Russian UI, local-first storage; API keys are encrypted with Android Keystore.
- Built by GitHub Actions; APKs are attached to [Releases](https://github.com/baouleerqewrtyew123-cloud/GlassSchool/releases/latest).

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 📥 Download

Ready APK: [**Releases → `GlassSchool-2.0.0.apk`**](https://github.com/baouleerqewrtyew123-cloud/GlassSchool/releases/latest) (version 2.0.0, versionCode 7, ~12 MB, Android 8.0+, targets Android 16 / API 36). Allow installation from unknown sources and open the file.

> The release APK is signed with the project key from GitHub Secrets and installs over previous GlassSchool builds; `GlassSchool-debug.apk` is attached next to it together with `SHA256SUMS.txt`.

On first launch GlassSchool shows a 5-step welcome tour where you can pick the style, the colour palette, add the widget, allow notifications and learn about backgrounds. To add the widget: touch and hold an empty spot on the home screen → **Widgets** → **GlassSchool** → drag «Расписание · GlassSchool».

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ✨ Features

<div align="center">
  <img src="assets/features-en.svg" width="100%" alt="GlassSchool features — 4×2 widget with live countdown, three glass styles and 10 palettes, AI import from photos, holidays and custom countdown, reminders, photo and font">
</div>

### GlassAlarm-style interface (new in 2.0.0)

- **Three complete styles** — **Default** (deep dark surfaces, classic), **Liquid Glass** (dark translucent glass, luminous colour orbs, hairline specular rims) and **Frosted Glass** (light milky panels over a soft pastel backdrop). Switch them in **Настройки → Стиль и стекло** or right on the welcome screen; the whole UI recolours with a 420 ms colour morph.
- **10 colour palettes** — Glass Dark, Crimson Glass (default), Blue Glass, Violet Glass, Emerald Glass, Orange Glass, Solar Glass, Teal Glass, Rose Glass and Minimal. A palette changes the app accents, the glass glow and the widget theme.
- **Thin glass components** — 0.8 dp hairline rims, soft top gloss and a specular edge on cards; capsule gradient buttons with press-scale; thin custom glass switches; spring segmented controls; selectable glass chips; floating dock with a sliding selection pill, icon spring and haptic click; animated tab crossfade/slide/scale; staggered card reveal.
- **Liquid glass background** — layered gradient, optional user photo with scrim, two GPU-translated canvases with drifting colour orbs, a diagonal light sheet and static micro specks (no per-frame redraw).
- **Glass depth** — the «Плотность стекла» slider (35–100%) makes cards almost transparent on any background or photo.
- **Thin 2026 typography** — light display weights, tighter tracking on big countdown numerals and a theme-aware Material colour scheme (light and dark) so dialogs and date pickers stay readable in every style.

### 4×2 widget (draggable and resizable)

<div align="center">
  <img src="assets/showcase-en.svg" width="100%" alt="GlassSchool 4×2 widget in Default, Liquid Glass and Frosted Glass styles">
</div>

- Shows the **current or next lesson**, the **day** (`СЕГОДНЯ · ПОНЕДЕЛЬНИК`, `ЗАВТРА · ВТОРНИК`, `СЛЕДУЮЩИЙ ДЕНЬ · ПОНЕДЕЛЬНИК`) and a **live countdown**: to the first lesson, to the break during a lesson, to the next bell during a break, to the end of the school day during the last lesson, and to the next school day after school, on a day off or during holidays.
- The right side always shows the next lesson: time, subject and room.
- The countdown ticks every second using the native `Chronometer` right inside the launcher, so no per-second widget updates are needed and battery use stays low.
- `AlarmManager` wakes the widget at the next bell (exact when the system allows exact alarms, otherwise idle-safe) plus a safety refresh every 6 hours. The widget recalculates after reboot, timezone changes and app updates.
- The `↻` button refreshes the widget manually; tapping the card opens the app.
- **Custom countdown chip** — set a title and a date in **Настройки → Свой отсчёт**; the widget shows a small chip in the top-right corner (`ДЕНЬ РОЖДЕНИЯ · 12 ДН.`, `… · СЕГОДНЯ` on the day) and hides it automatically once the date has passed.
- Widget background modes: **Тема** (10 glass themes), **Прозрачный** (wallpaper shows through) or **Своё фото** (blurred and dimmed on-device).
- **Text size 80–140%** and **24-hour / 12-hour (AM/PM) time** apply to the app, the schedule, the lesson editor and the widget.

### Schedule, vacations and day offs

- Edit lessons manually: add, edit or delete a lesson, or clear a day. The editor validates `HH:MM` or `H:MM AM/PM`, end later than start, and overlapping lessons.
- **Holidays:** add your own vacation dates in **Настройки → Каникулы**. The widget shows a «ДО КАНИКУЛ · N ДН.» chip and switches to holiday mode; the app shows the countdown under the Today card.
- **Day offs with custom text:** toggle weekdays and add any dates or ranges in **Настройки → Выходные**, then set your own widget text (default: «Сегодня выходной — отдыхай»). Active vacations have priority over days off.

### Reminders and notifications

- Enable **Настройки → Напоминания** and pick 15 / 30 / 45 / 60 / 90 / 120 minutes before the first lesson; write your own reminder text, e.g. «Пора выходить в школу и собрать портфель». The notification includes the lesson time and subject.
- Reminders skip weekends without lessons, vacations and marked days off, and are rescheduled after reboot, app updates and time zone changes.
- Uses exact alarms when the system allows them (`SCHEDULE_EXACT_ALARM`) and falls back to idle-safe alarms otherwise. On Android 13+ the app asks for notification permission.

### Custom background, frosted glass and transparent widget

- **Настройки → Фон и стекло**: choose «Тема» or «Своё фото», then adjust blur (0–40), dim (0–80%) and the **glass density** of cards.
- The photo is copied into app-private storage and never leaves the device.

### AI schedule import from photos

- Pick up to **7 photos** per import via the system Photo Picker (no gallery permissions required).
- Supported providers: **Google Gemini** (native `generateContent`, `x-goog-api-key`, JSON mode) and **OpenAI**, **OpenRouter** or any **OpenAI-compatible** `/chat/completions` endpoint (Groq, Mistral, Together, Ollama, LM Studio, vLLM, etc.).
- The model returns strict-schema JSON; the parser tolerates markdown fences, Russian/English day names, `time_range`, `start_time`, `class`, `cabinet`, etc. The recognised schedule is saved automatically by day, sorted, deduplicated and pushed to the widget. If a schedule already exists, the app asks for confirmation before replacing it.
- API keys are encrypted with AES-256-GCM using an **Android Keystore** key and never appear in logs, backups or the repository. Photos go only to the selected provider.

### Font and time customization

- **Custom font:** import a `.ttf` or `.otf`; the file is copied into app-private storage, validated by signature and via `Font.Builder` (API 29+), then applied to the whole Compose UI. Built-in presets: System, Serif, Monospace, Condensed.
- **Text size** 80–140% updates live while dragging the slider; **12/24-hour clock** shows `8:30 AM`, `8:30–9:15 AM` or `11:30 AM – 12:15 PM`. The lesson editor accepts both formats.
- The imported font applies to the app UI; on the home-screen widget `RemoteViews` supports text size and time format, so the widget keeps the system typeface.

### AI setup

Go to **Настройки → Нейросеть для фото**:

| Provider | Base URL | Example model | Key |
| --- | --- | --- | --- |
| Gemini | `https://generativelanguage.googleapis.com` | `gemini-2.5-flash` | from Google AI Studio (`AIza…`) |
| OpenAI | `https://api.openai.com/v1` | `gpt-4.1-mini` | `sk-…` |
| OpenRouter | `https://openrouter.ai/api/v1` | `google/gemini-2.5-flash` | `sk-or-v1-…` |
| Custom API | e.g. `http://10.0.2.2:11434/v1` (Ollama) | `qwen2.5vl:7b` | usually not needed |

A **vision model** that accepts images is required. Base URL may end with `/v1` or be a full `…/chat/completions` path; cleartext HTTP is allowed for local addresses. Models and URLs are editable.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ✅ Tests

**Tested on real hardware, not in a sandbox.** Every feature was verified on a real Android device (Android 16) in addition to the JVM unit tests that run in CI. The sandbox/CI only builds the APK — the behaviour itself was checked on the phone.

`app/src/test/...` — 59 JVM tests without an Android emulator:

- `ScheduleEngineTest` — every phase (before school, lesson, break, last lesson, after school, day off, empty schedule), exact bell boundaries, countdown targets, 12-hour output;
- `AiScheduleParserTest` — markdown fences, Russian day names, `Пн`/`ср`/numbers, `time_range`, seconds in timestamps, missing end time, nested wrappers, garbage in the model response;
- `ScheduleJsonTest` — serialization, sanitizing, parsing days/times/rooms, pluralization, `8:30 AM`, `12:30 PM`, `1:45 p.m.` formats;
- `VacationTest` — custom holiday dates, upcoming/active/ended phases, days-left and first-lesson-after-holidays countdowns, vacation JSON;
- `DayOffTest` — weekly days off, date ranges, JSON, custom widget message, vacation priority;
- `ReminderTest` — reminder time before the first lesson, skipping days off and vacations, empty schedule;
- `CountdownFormatTest` — days + hours formatting, short clock, reminder offsets;
- `EventCountdownTest` — custom countdown chip text (days left, today, hidden in the past), title sanitizing and JSON round-trip;
- `ThemeContrastTest` — WCAG ≥ 4.5:1 contrast of every palette (accent, secondary accent, text on background/surface);
- `GlassStyleTest` — token sets of the three styles: Liquid Glass is dark and uses the palette accent, Frosted Glass is light with readable text and accents, Default is opaque dark.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🔒 Privacy and limitations

- No ads, analytics or trackers; `allowBackup=false`; data stays local.
- API keys are encrypted by Android Keystore. If app data is cleared or the Keystore key is lost, the keys must be entered again.
- Schedule photos are sent directly to the selected AI provider (Google/OpenAI/OpenRouter/your server). Do not upload documents you cannot share with third parties.
- AI can misread a subject, time or day — verify the imported schedule.
- Exact alarms are optional: GlassSchool declares `SCHEDULE_EXACT_ALARM` and offers a shortcut in Settings; if the system does not allow exact alarms, reminders and widget phase switches may be slightly delayed in Doze, the `Chronometer` countdown keeps running, and the `↻` button refreshes the widget instantly.
- The custom background photo and the schedule with day-offs, vacations and reminder settings are stored locally on the device. Notifications are local only (no push server).
- The release build intentionally skips R8/resource shrinking so the CI artifact stays predictable without an emulator run.
- The custom font applies to the app UI only; the widget keeps the system typeface.

## 🛠 How it's built

- **Kotlin 2.1.21**, **Jetpack Compose** (BOM 2025.05.01, Material 3), **AGP 8.11.1**, **Gradle 8.13**.
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`; edge-to-edge via `enableEdgeToEdge()`, system bar icons switch with the light Frosted Glass style.
- Networking: `HttpURLConnection` + `org.json` (no extra dependencies). Images are decoded via `ImageDecoder` (API 28+) with a `BitmapFactory` + EXIF fallback.
- Widget: `AppWidgetProvider` + `RemoteViews`; backgrounds are vector shape/layer-list drawables with gradients, highlights and a translucent stroke.

### Project layout

```
app/src/main/java/com/glassschool/widget/
├── MainActivity.kt, MainViewModel.kt
├── ai/
│   ├── AiScheduleParser.kt      # tolerant LLM JSON parser
│   ├── ImagePreparer.kt         # photo → JPEG Base64 (1600 px, EXIF)
│   └── ScheduleAiClient.kt      # Gemini + OpenAI-compatible
├── core/
│   ├── ScheduleEngine.kt        # phases, countdown targets, next reminder
│   └── CountdownFormat.kt       # days + hours formatting
├── data/
│   ├── Models.kt, AppearanceSettings.kt, BackgroundSettings.kt
│   ├── DayOffModels.kt, ReminderSettings.kt, ScheduleJson.kt
│   ├── VacationModels.kt, VacationJson.kt
│   ├── AiSettings.kt, SecretStore.kt, ScheduleRepository.kt
├── reminders/
│   ├── ReminderScheduler.kt, ReminderReceiver.kt, ReminderNotifier.kt
├── ui/
│   ├── GlassSchoolApp.kt, OnboardingScreen.kt, ScheduleScreen.kt
│   ├── ImportScreen.kt, SettingsScreen.kt, SettingsExtras.kt
│   ├── Components.kt            # glass design system (GlassCard, buttons, switch, dock…)
│   └── theme/Theme.kt           # GlassColors tokens, 3 styles, 10 palettes
└── widget/
    ├── ScheduleWidgetProvider.kt, WidgetRenderer.kt
    ├── WidgetBackgrounds.kt, WidgetAlarmScheduler.kt, WidgetSystemReceiver.kt
```

### GitHub Actions: build without Android Studio

Android Studio is neither included nor required, and builds run **only in GitHub Actions** — not locally. Everything is done by [`.github/workflows/build.yml`](.github/workflows/build.yml):

1. JDK 17 (Temurin) + Android command-line tools + `platforms;android-36` + `build-tools;36.0.0`.
2. Restore the keystore from the `KEYSTORE_BASE64` secret. **If the secret is missing the build fails** (a warning is logged only for `pull_request` runs): the workflow never falls back to the runner's one-off debug key, because such an APK cannot be installed over a previous build.
3. Run `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease`.
4. Verify the release APK signature (`apksigner --print-certs`) — the build fails if the signer contains `CN=Android Debug`.
5. Publish `GlassSchool-<version>.apk` (version read from `app/build.gradle.kts`), `GlassSchool-debug.apk` and `SHA256SUMS.txt` as an artifact and (for `v*` tags) as a GitHub Release. Release notes are taken from `docs/release-notes-<tag>.md` when that file exists.
6. Banners are generated by `python3 tools/generate_banners.py` into `assets/` (documentation artwork only — never shipped in the APK or uploaded to release assets). Seasonal thematic banners live separately in `docs/banners/` and are generated by `python3 tools/generate_thematic_banners.py`, so `assets/` keeps only the three core README files.

Repository secrets for stable signing: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## License

Released under **GPL-3.0-or-later** — see [LICENSE](LICENSE). You may use, study, modify and distribute GlassSchool; any modified version you distribute must stay free under the same terms.
