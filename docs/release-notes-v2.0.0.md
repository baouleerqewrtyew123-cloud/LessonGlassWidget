<div align="center">

**English** · [Русский](#русский)

</div>

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/hero-en.svg" width="100%" alt="GlassSchool — Android 16 schedule widget with Default, Liquid Glass and Frosted Glass styles">
</div>

<a id="english"></a>

## English

**GlassSchool 2.0.0** — the schedule widget redesigned in the GlassAlarm 2.4 design language: three complete styles (Default, Liquid Glass, Frosted Glass), 10 colour palettes, thin glass components and spring animations everywhere. No accounts, no ads, no analytics, no cloud — everything stays on the device. Licensed under GNU GPL v3.0.

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/features-en.svg" width="100%" alt="GlassSchool features — 4×2 widget with live countdown, three glass styles and 10 palettes, AI import from photos, holidays and custom countdown, reminders, photo and font">
</div>

### What's new in 2.0.0

- **GlassAlarm 2.4 design system** — the whole app is rebuilt on the GlassAlarm token set (`GlassColors`): 0.8 dp hairline glass rims, soft top gloss and a specular edge on cards, capsule gradient buttons, a thin custom glass switch, a spring segmented control, selectable glass chips and a floating thin dock with a sliding pill and haptic click.
- **Three complete styles** — **Liquid Glass** (default: dark translucent glass over drifting colour orbs), **Frosted Glass** (light milky panels on a soft pastel backdrop) and **Default** (classic opaque dark). Switch them on the welcome screen or in **Настройки → Стиль и стекло**; the palette morphs smoothly over 420 ms and system bar icons follow the light style.
- **10 colour palettes** — Glass Dark, Crimson Glass (still the default), Blue Glass, Violet Glass, Emerald Glass, Orange Glass, Solar Glass, Teal Glass, Rose Glass and Minimal; each palette now also has deeper light-mode accents for Frosted Glass.
- **2026 typography & components** — thin display weights, tighter tracking on the big countdown numerals, a theme-aware Material colour scheme (dialogs and date pickers are readable in every style), glass text fields, real sliders and `MainHeader` titles on every tab.
- **Animations and performance** — animated tab crossfade/slide/scale, staggered card reveal, spring dock, press-scale on every glass surface; the background orbs are pre-recorded canvases translated only on the GPU (no per-frame redraw).
- **Redesigned screens** — welcome tour with style tiles and a theme swatch row, Today card with the big thin countdown, lesson cards with glass icon buttons, AI-import cards, settings with palette cells and a segmented style picker.
- **New tests** — `GlassStyleTest` guards the token sets of all three styles; the suite is now 52 JVM tests.
- **Version** — 2.0.0, versionCode 7. No changes to schedule logic, widget, reminders or AI import.

### Highlights

- 4×2 home-screen widget: current or next lesson, day and live `Chronometer` countdown to the bell, break or end of school.
- AI schedule import from up to 7 photos: Google Gemini or any OpenAI-compatible vision endpoint, key encrypted with Android Keystore.
- Reminders before the first lesson, day offs with your own text, vacations with countdowns, custom photo background, transparent or photo widget background.
- Custom font import (.ttf/.otf), text size 80–140%, 12/24-hour clock, 10 widget themes.
- Russian UI, local-first storage, builds and APK signing only in GitHub Actions.

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/showcase-en.svg" width="100%" alt="GlassSchool 4×2 widget in Default, Liquid Glass and Frosted Glass styles">
</div>


### Install

1. Download **`GlassSchool-2.0.0.apk`** below — the file without `-debug` is the release build.
2. Allow installing unknown apps for your file manager or browser.
3. Open the APK and install. On first launch choose the style and palette in the welcome tour.
4. Add the widget: hold an empty spot on the home screen → **Widgets** → **GlassSchool** → drag «Расписание · GlassSchool».

Allow notifications for reminders (and exact alarms for precise timing). Checksums: see `SHA256SUMS.txt` in the release assets.

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/divider.svg" width="100%" alt="">
</div>

<div align="center">

**Русский** · [English](#english)

</div>

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/hero-ru.svg" width="100%" alt="GlassSchool — виджет расписания для Android 16 в стилях Default, Liquid Glass и Frosted Glass">
</div>

<a id="русский"></a>

## Русский

**GlassSchool 2.0.0** — виджет расписания, переписанный в дизайн-языке GlassAlarm 2.4: три полных стиля (Обычный, Liquid Glass, Frosted Glass), 10 цветовых палитр, тонкие стеклянные компоненты и пружинные анимации везде. Без аккаунтов, рекламы, аналитики и облака — всё остаётся на устройстве. Лицензия GNU GPL v3.0.

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/features-ru.svg" width="100%" alt="Возможности GlassSchool — виджет 4×2 с живым отсчётом, три стеклянных стиля и 10 палитр, AI-импорт по фото, каникулы и свой отсчёт, напоминания, фон и шрифт">
</div>

### Что нового в 2.0.0

- **Дизайн-система GlassAlarm 2.4** — всё приложение переведено на набор токенов GlassAlarm (`GlassColors`): волосяная кромка 0.8 dp, мягкий верхний глянец и блик по краю карточек, капсульные кнопки с градиентом, тонкий кастомный стеклянный переключатель, сегментированный контрол с пружиной, стеклянные чипы и плавающий тонкий док со скользящей пилюлей и виброоткликом.
- **Три полных стиля** — **Liquid Glass** (по умолчанию: тёмное полупрозрачное стекло над дрейфующими цветными сферами), **Frosted Glass** (светлые молочные панели на мягком пастельном фоне) и **Обычный** (классический непрозрачный тёмный). Переключение — на экране приветствия или в **Настройки → Стиль и стекло**; палитра плавно перекрашивается за 420 мс, а иконки системных баров следуют за светлым стилем.
- **10 цветовых палитр** — Glass Dark, Crimson Glass (по-прежнему по умолчанию), Blue Glass, Violet Glass, Emerald Glass, Orange Glass, Solar Glass, Teal Glass, Rose Glass и Minimal; у каждой палитры теперь есть более глубокие светлые акценты для Frosted Glass.
- **Типографика и компоненты 2026** — лёгкие display-насыщенности, плотный трекинг крупных цифр отсчёта, тематическая Material-схема (диалоги и календари читаемы в любом стиле), стеклянные поля ввода, настоящие слайдеры и заголовки `MainHeader` на каждой вкладке.
- **Анимации и производительность** — анимированный переход вкладок (fade/slide/scale), каскадное появление карточек, пружинный док, сжатие при нажатии на каждой стеклянной поверхности; сферы фона — заранее записанные canvas-слои, которые двигаются только на GPU (без перерисовки каждый кадр).
- **Обновлённые экраны** — приветственный тур с плитками стилей и рядом свотчей тем, карточка «Сегодня» с крупным тонким отсчётом, карточки уроков со стеклянными кнопками, карточки AI-импорта, настройки с ячейками палитр и сегментированным выбором стиля.
- **Новые тесты** — `GlassStyleTest` проверяет наборы токенов всех трёх стилей; всего теперь 52 JVM-теста.
- **Версия** — 2.0.0, versionCode 7. Логика расписания, виджет, напоминания и AI-импорт не менялись.

### Возможности

- Виджет 4×2 на главный экран: текущий или следующий урок, день и живой отсчёт `Chronometer` до звонка, перемены или конца уроков.
- AI-импорт расписания по фото (до 7 снимков): Google Gemini или любой OpenAI-совместимый vision-endpoint, ключ шифруется Android Keystore.
- Напоминания перед первым уроком, выходные с собственным текстом, каникулы с отсчётом, своё фото на фоне, прозрачный фон виджета или фото.
- Импорт своего шрифта (.ttf/.otf), размер текста 80–140%, 12/24-часовой формат, 10 тем виджета.
- Русский интерфейс, локальное хранение, сборка и подпись APK только в GitHub Actions.

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/showcase-ru.svg" width="100%" alt="Виджет GlassSchool 4×2 в стилях Обычный, Liquid Glass и Frosted Glass">
</div>


### Установка

1. Скачайте **`GlassSchool-2.0.0.apk`** ниже — файл без `-debug` является релизной сборкой.
2. Разрешите установку из неизвестных источников для файлового менеджера или браузера.
3. Откройте APK и установите. При первом запуске выберите стиль и палитру в приветственном туре.
4. Добавьте виджет: удерживайте палец на свободном месте рабочего стола → **Виджеты** → **GlassSchool** → перетащите «Расписание · GlassSchool».

Разрешите уведомления для напоминаний (и точные будильники для точного времени). Контрольные суммы: см. `SHA256SUMS.txt` в ассетах релиза.
